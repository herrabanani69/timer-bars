package com.timerbars;

import com.google.inject.Provides;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.Prayer;
import net.runelite.api.Skill;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.Text;

/** Potion and thrall timers as big bars, each one its own overlay you can Alt+drag anywhere. */
@PluginDescriptor(
    name = "Timer Bars",
    description = "Potion and thrall timers as big bars you can drag anywhere.",
    tags = {"potion", "divine", "antifire", "thrall", "timer", "bar"})
public class TimerBarsPlugin extends Plugin {
  private static final int N = TimerBar.values().length;

  @Inject private Client client;
  @Inject private OverlayManager overlayManager;
  @Inject private TimerBarsConfig config;
  @Inject private ItemManager itemManager;
  @Inject private SpriteManager spriteManager;
  @Inject private SkillIconManager skillIconManager;

  private final List<TimerBarOverlay> overlays = new ArrayList<>();
  private final int[] left = new int[N]; // ticks left
  private final int[] full = new int[N]; // ticks when it was last topped up
  private final int[] lastDerived = new int[N];
  private final int[] boost = new int[N]; // current boost in levels, for stat bars
  /** A gust can be trimmed for this many ticks. */
  private static final int GUST_TICKS = 14;
  private int sailTicks = 30; // how long a sail boost lasts; measured again each time one runs out
  private int sailStart = -1; // tick the boost on now began, or -1
  private int gustTick = -1000;
  private int crewTick = -1000; // the crew's last trim, and when the boost before it began
  private int beforeCrew = -1;
  private int lastMotes = -1;
  private int lastDropTick = -1; // tick a boosted stat last dropped by one (the game's shared restore timer)

  @Provides
  TimerBarsConfig provideConfig(ConfigManager configManager) {
    return configManager.getConfig(TimerBarsConfig.class);
  }

  @Override
  protected void startUp() {
    // one box with every bar side by side, plus one box per bar for "Separate bars"
    var group = new TimerBarOverlay(this, config, itemManager, spriteManager, skillIconManager, null);
    overlays.add(group);
    overlayManager.add(group);
    for (var bar : TimerBar.values()) {
      var o = new TimerBarOverlay(this, config, itemManager, spriteManager, skillIconManager, bar);
      overlays.add(o);
      overlayManager.add(o);
    }
  }

  @Override
  protected void shutDown() {
    overlays.forEach(overlayManager::remove);
    overlays.clear();
    for (int i = 0; i < N; i++) {
      left[i] = 0;
      full[i] = 0;
      lastDerived[i] = 0;
      boost[i] = 0;
    }
    lastDropTick = -1;
    sailTicks = 30;
    sailStart = -1;
    gustTick = -1000;
    crewTick = -1000;
    lastMotes = -1;
  }

  @Subscribe
  public void onGameTick(GameTick event) {
    updateStatBoosts();
    for (var bar : TimerBar.values()) {
      int i = bar.ordinal();
      if (bar.getSkill() != null) {
        continue;
      }
      if (bar == TimerBar.CANNON) {
        updateCannon(i);
        continue;
      }
      if (bar == TimerBar.SAIL_BOOST) {
        checkStored();
        left[i] = sailStart < 0 ? 0 : Math.max(0, sailStart + sailTicks - client.getTickCount());
        full[i] = sailTicks;
        continue;
      }
      if (bar == TimerBar.THRALL) {
        if (left[i] > 0) {
          left[i]--;
        }
        continue;
      }
      int v = client.getVarbitValue(bar.getVarbit());
      if (bar == TimerBar.STAMINA && client.getVarbitValue(VarbitID.STAMINA_ACTIVE) != 1) {
        v = 0;
      }
      int derived = v * bar.getTicksPerUnit();
      if (derived <= 0) {
        left[i] = 0;
        full[i] = 0;
      } else if (derived > lastDerived[i]) {
        // drank a dose (or first sight): restart the bar from full
        left[i] = derived;
        full[i] = derived;
      } else if (derived < lastDerived[i]) {
        left[i] = derived; // the game's counter stepped down: resync
      } else {
        // between the game's steps, count down ourselves (never below the current step)
        left[i] = Math.max(left[i] - 1, derived - bar.getTicksPerUnit() + 1);
      }
      lastDerived[i] = Math.max(derived, 0);
      if (full[i] < left[i]) {
        full[i] = left[i];
      }
    }
  }

  /**
   * Boosted stats go back down by 1 level on a shared timer: every 100 ticks (1 minute), or 150 with
   * Preserve on. A drop by exactly one level marks that timer; the time until a boost is gone is
   * (levels left - 1) full intervals plus the wait until the next drop.
   */
  private void updateStatBoosts() {
    int now = client.getTickCount();
    int interval = client.isPrayerActive(Prayer.PRESERVE) ? 150 : 100;
    int[] newBoost = new int[N];
    for (var bar : TimerBar.values()) {
      if (bar.getSkill() == null) {
        continue;
      }
      int i = bar.ordinal();
      newBoost[i] = Math.max(0, client.getBoostedSkillLevel(bar.getSkill()) - client.getRealSkillLevel(bar.getSkill()));
      if (boost[i] > 0 && newBoost[i] == boost[i] - 1) {
        lastDropTick = now;
      }
    }
    int untilNext = interval;
    if (lastDropTick >= 0) {
      untilNext = interval - ((now - lastDropTick) % interval);
    }
    for (var bar : TimerBar.values()) {
      if (bar.getSkill() == null) {
        continue;
      }
      int i = bar.ordinal();
      int b = newBoost[i];
      int ticks = b <= 0 ? 0 : (b - 1) * interval + untilNext;
      if (b > boost[i] || full[i] < ticks) {
        full[i] = ticks; // drank a potion: start from full
      }
      if (ticks == 0) {
        full[i] = 0;
      }
      left[i] = ticks;
      boost[i] = b;
    }
  }

  @Subscribe
  public void onChatMessage(ChatMessage event) {
    // the resurrect message can come as a filterable (spam) message, like in core Timers & Buffs
    if (event.getType() != ChatMessageType.GAMEMESSAGE && event.getType() != ChatMessageType.SPAM) {
      return;
    }
    var msg = Text.removeTags(event.getMessage());
    if (msg.contains("You resurrect a ") && msg.endsWith(" thrall.")) {
      startThrall();
    }
    updateSail(msg, client.getTickCount());
  }

  /**
   * A released wind mote or a trimmed gust boosts the boat until "The wind dies down": 30 ticks, or 22 on some boats.
   * Another one during a boost starts it again, it doesn't add up.
   */
  private void updateSail(String msg, int now) {
    if (msg.contains("You feel a gust of wind")) {
      gustTick = now;
    } else if (msg.contains("You release the wind mote")
        || msg.contains("You trim the sails") && msg.contains("burst of speed")
        || msg.contains("watching your crew work") && now - gustTick <= GUST_TICKS) {
      if (msg.contains("watching your crew work")) {
        crewTick = now;
        beforeCrew = sailStart;
      }
      sailStart = now;
      gustTick = -1000;
    } else if (msg.contains("The wind dies down")) {
      if (sailStart >= 0 && now - sailStart >= 15 && now - sailStart <= 45) {
        sailTicks = now - sailStart;
      }
      sailStart = -1;
      gustTick = -1000;
    }
  }

  /**
   * With room in the wind catcher your crew's trim is stored as a mote and gives no boost, though its message is the
   * same: one more mote right after it means no bar (or the one that was already running).
   */
  private void checkStored() {
    int motes = client.getVarbitValue(VarbitID.SAILING_SIDEPANEL_BOAT_WIND_CHARGES);
    if (lastMotes >= 0 && motes > lastMotes && client.getTickCount() - crewTick <= 2) {
      sailStart = beforeCrew;
      crewTick = -1000;
    }
    lastMotes = motes;
  }

  @Subscribe
  public void onVarbitChanged(VarbitChanged event) {
    if (event.getVarbitId() != VarbitID.ARCEUUS_RESURRECTION_ACTIVE) {
      return;
    }
    int i = TimerBar.THRALL.ordinal();
    if (event.getValue() == 0) {
      left[i] = 0;
    } else if (left[i] <= 0) {
      // the game marks a thrall as active: start the bar even if the chat message was missed
      startThrall();
    }
  }

  /**
   * Cannonballs in your cannon (the varp RuneLite's Cannon plugin reads). A full bar is your cannon's capacity:
   * 30, raised by Combat Achievement tiers to 35 (medium), 45 (hard) and 60 (elite) (wiki: Dwarf multicannon).
   * If the cannon ever holds more than that, the bar takes the bigger number.
   */
  private void updateCannon(int i) {
    int balls = Math.max(0, client.getVarpValue(VarPlayerID.ROCKTHROWER));
    int cap = 30;
    if (client.getVarbitValue(VarbitID.CA_TIER_STATUS_ELITE) == 2) {
      cap = 60;
    } else if (client.getVarbitValue(VarbitID.CA_TIER_STATUS_HARD) == 2) {
      cap = 45;
    } else if (client.getVarbitValue(VarbitID.CA_TIER_STATUS_MEDIUM) == 2) {
      cap = 35;
    }
    left[i] = balls;
    full[i] = Math.max(cap, balls);
  }

  /** 1 tick per Magic level, doubled with the Combat Achievements master tier. */
  private void startThrall() {
    int t = client.getBoostedSkillLevel(Skill.MAGIC);
    if (client.getVarbitValue(VarbitID.CA_TIER_STATUS_MASTER) == 2) {
      t *= 2;
    }
    int i = TimerBar.THRALL.ordinal();
    left[i] = t;
    full[i] = t;
  }

  // ---------- read by the overlays ----------

  int ticksLeft(TimerBar bar) {
    return left[bar.ordinal()];
  }

  int boostLevels(TimerBar bar) {
    return boost[bar.ordinal()];
  }

  int ticksFull(TimerBar bar) {
    return full[bar.ordinal()];
  }

  boolean visible(TimerBar bar) {
    if (!enabled(bar)) {
      return false;
    }
    if (config.arrange()) {
      return true;
    }
    return ticksLeft(bar) > 0 && !covered(bar);
  }

  private boolean enabled(TimerBar bar) {
    switch (bar.getGroup()) {
      case "divines":
        return config.divines();
      case "antifire":
        return config.antifire();
      case "stamina":
        return config.stamina();
      case "overload":
        return config.overload();
      case "other":
        return config.other();
      case "heart":
        return config.heart();
      case "thrall":
        return config.thrall();
      case "sail":
        return config.sail();
      case "cannon":
        return config.cannon();
      case "stats":
        return config.stats();
      case "skilling":
        return config.skilling();
      default:
        return false;
    }
  }

  /** A combined divine (or moonlight) potion also sets the single-stat timers; show only the combined bar. */
  private boolean covered(TimerBar bar) {
    int t = ticksLeft(bar);
    switch (bar) {
      case DIVINE_ATTACK:
      case DIVINE_STRENGTH:
        return ticksLeft(TimerBar.DIVINE_COMBAT) >= t;
      case DIVINE_RANGING:
        return ticksLeft(TimerBar.DIVINE_BASTION) >= t;
      case DIVINE_MAGIC:
        return ticksLeft(TimerBar.DIVINE_BATTLEMAGE) >= t;
      case DIVINE_DEFENCE:
        return ticksLeft(TimerBar.DIVINE_COMBAT) >= t || ticksLeft(TimerBar.DIVINE_BASTION) >= t
            || ticksLeft(TimerBar.DIVINE_BATTLEMAGE) >= t || ticksLeft(TimerBar.MOONLIGHT) >= t;
      // a divine potion holds the boost steady, and the overload re-boosts: those have their own bars
      case ATTACK_BOOST:
      case STRENGTH_BOOST:
        return ticksLeft(TimerBar.DIVINE_COMBAT) > 0 || ticksLeft(bar == TimerBar.ATTACK_BOOST
            ? TimerBar.DIVINE_ATTACK : TimerBar.DIVINE_STRENGTH) > 0 || ticksLeft(TimerBar.OVERLOAD) > 0;
      case DEFENCE_BOOST:
        return ticksLeft(TimerBar.DIVINE_DEFENCE) > 0 || ticksLeft(TimerBar.DIVINE_COMBAT) > 0
            || ticksLeft(TimerBar.DIVINE_BASTION) > 0 || ticksLeft(TimerBar.DIVINE_BATTLEMAGE) > 0
            || ticksLeft(TimerBar.MOONLIGHT) > 0 || ticksLeft(TimerBar.OVERLOAD) > 0;
      case RANGED_BOOST:
        return ticksLeft(TimerBar.DIVINE_RANGING) > 0 || ticksLeft(TimerBar.DIVINE_BASTION) > 0
            || ticksLeft(TimerBar.OVERLOAD) > 0;
      case MAGIC_BOOST:
        return ticksLeft(TimerBar.DIVINE_MAGIC) > 0 || ticksLeft(TimerBar.DIVINE_BATTLEMAGE) > 0
            || ticksLeft(TimerBar.OVERLOAD) > 0;
      default:
        return false;
    }
  }
}

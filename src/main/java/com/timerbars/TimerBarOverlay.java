package com.timerbars;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import net.runelite.api.gameval.SpriteID;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Timer bars. With bar == null this is the group box (all visible bars side by side); otherwise it is
 * one bar on its own, shown only when "Separate bars" is on. Each box can be Alt+dragged.
 */
class TimerBarOverlay extends Overlay {
  private static final Color BACKGROUND = new Color(0, 0, 0, 160);
  private static final Color FLASH = new Color(255, 60, 60);

  private final TimerBarsPlugin plugin;
  private final TimerBarsConfig config;
  private final ItemManager itemManager;
  private final SpriteManager spriteManager;
  private final SkillIconManager skillIconManager;
  private final TimerBar bar; // null = group of all bars

  TimerBarOverlay(TimerBarsPlugin plugin, TimerBarsConfig config, ItemManager itemManager,
      SpriteManager spriteManager, SkillIconManager skillIconManager, TimerBar bar) {
    this.plugin = plugin;
    this.config = config;
    this.itemManager = itemManager;
    this.spriteManager = spriteManager;
    this.skillIconManager = skillIconManager;
    this.bar = bar;
    setPosition(OverlayPosition.TOP_LEFT);
    setMovable(true);
  }

  @Override
  public String getName() {
    // unique per bar, so each bar remembers its own position
    return bar == null ? "TimerBarGroup" : "TimerBar" + bar.name();
  }

  @Override
  public Dimension render(Graphics2D g) {
    boolean vertical = config.orientation() == TimerBarsConfig.Orientation.VERTICAL;
    if (bar != null) {
      return config.separate() && plugin.visible(bar) ? drawBar(g, bar) : null;
    }
    if (config.separate()) {
      return null;
    }
    // group: vertical bars side by side, horizontal bars stacked
    int x = 0;
    int y = 0;
    int w = 0;
    int h = 0;
    for (var b : TimerBar.values()) {
      if (!plugin.visible(b)) {
        continue;
      }
      var t = g.getTransform();
      g.translate(x, y);
      var d = drawBar(g, b);
      g.setTransform(t);
      if (vertical) {
        x += d.width + config.gap();
        w = x - config.gap();
        h = Math.max(h, d.height);
      } else {
        y += d.height + config.gap();
        h = y - config.gap();
        w = Math.max(w, d.width);
      }
    }
    return w == 0 ? null : new Dimension(w, h);
  }

  private Dimension drawBar(Graphics2D g, TimerBar bar) {
    int len = config.length();
    int th = config.thickness();
    boolean vertical = config.orientation() == TimerBarsConfig.Orientation.VERTICAL;
    int left = plugin.ticksLeft(bar);
    int full = plugin.ticksFull(bar);
    boolean placeholder = left <= 0; // only when arranging
    double frac = placeholder ? 1 : Math.min(1, left / (double) Math.max(1, full));
    double seconds = left * 0.6;
    boolean cannon = bar == TimerBar.CANNON;
    boolean low = cannon ? config.cannonWarn() > 0 && left <= config.cannonWarn()
        : config.warnSeconds() > 0 && seconds < config.warnSeconds()
        && (bar != TimerBar.SAIL_BOOST || left * 4 <= full); // lasts 18 seconds or less: only its last quarter flashes
    boolean flash = !placeholder && low && (System.currentTimeMillis() / 400) % 2 == 0;

    // icon
    BufferedImage icon;
    if (bar.getSkill() != null) {
      icon = skillIconManager.getSkillImage(bar.getSkill());
    } else if (bar == TimerBar.THRALL) {
      icon = spriteManager.getSprite(SpriteID.MagicNecroOn.RESURRECT_SUPERIOR_SKELETON, 0);
    } else {
      icon = itemManager.getImage(bar.getItemId());
    }
    if (icon != null) {
      g.drawImage(icon, 0, 0, th, th, null);
    }
    if (bar.getSkill() != null && !placeholder) {
      // boost size in the icon's corner
      String b = "+" + plugin.boostLevels(bar);
      g.setFont(FontManager.getRunescapeSmallFont());
      var fm = g.getFontMetrics();
      int x = th - fm.stringWidth(b);
      g.setColor(Color.BLACK);
      g.drawString(b, x + 1, th);
      g.setColor(Color.YELLOW);
      g.drawString(b, x, th - 1);
    }

    // bar area
    int bx = vertical ? 0 : th + 2;
    int by = vertical ? th + 2 : 0;
    int bw = vertical ? th : len;
    int bh = vertical ? len : th;
    g.setColor(BACKGROUND);
    g.fillRect(bx, by, bw, bh);
    Color c = flash ? FLASH : bar.getColor();
    g.setColor(placeholder ? c.darker() : c);
    if (vertical) {
      int fh = (int) Math.round(bh * frac);
      g.fillRect(bx, by + bh - fh, bw, fh);
    } else {
      int fw = (int) Math.round(bw * frac);
      g.fillRect(bx, by, fw, bh);
    }
    g.setColor(Color.BLACK);
    g.setStroke(new BasicStroke(1));
    g.drawRect(bx, by, bw - 1, bh - 1);

    // time left
    if (config.showText()) {
      // the cannon bar counts balls, not time
      String text = placeholder ? "--" : cannon ? String.valueOf(left) : config.ticks() ? left + "t" : format(seconds);
      g.setFont(FontManager.getRunescapeSmallFont());
      var fm = g.getFontMetrics();
      int tx = bx + (bw - fm.stringWidth(text)) / 2;
      int ty = vertical ? by + bh - 4 : by + (bh + fm.getAscent()) / 2 - 1;
      g.setColor(Color.BLACK);
      g.drawString(text, tx + 1, ty + 1);
      g.setColor(Color.WHITE);
      g.drawString(text, tx, ty);
    }
    return vertical ? new Dimension(th, th + 2 + len) : new Dimension(th + 2 + len, th);
  }

  private static String format(double seconds) {
    int s = (int) Math.ceil(seconds);
    return s >= 60 ? (s / 60) + ":" + String.format("%02d", s % 60) : s + "s";
  }
}

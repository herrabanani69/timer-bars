package com.timerbars;

import java.awt.Color;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.Skill;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;

/**
 * The timers shown as bars. Remaining time comes from the same varbits RuneLite's Timers & Buffs
 * plugin uses: remaining ticks = varbit value x ticksPerUnit. The thrall and sail boosts are timed from their chat messages.
 */
@Getter
@RequiredArgsConstructor
enum TimerBar {
  THRALL("Thrall", "thrall", -1, -1, 0, new Color(110, 200, 110), null),
  // not a timer: cannonballs left in your dwarf multicannon, full = what your cannon holds
  CANNON("Cannonballs", "cannon", ItemID.MCANNONBALL, -1, 0, new Color(150, 150, 160), null),
  // a sailing speed boost: from a released wind mote or a trimmed gust, timed from their chat messages
  SAIL_BOOST("Sail boost", "sail", ItemID.CAPTURED_WIND_MOTE, -1, 0, new Color(120, 210, 235), null),
  DIVINE_COMBAT("Divine super combat", "divines", ItemID._4DOSEDIVINECOMBAT, VarbitID.DIVINECOMBAT_POTION_TIME, 1, new Color(200, 60, 60), null),
  DIVINE_ATTACK("Divine super attack", "divines", ItemID._4DOSEDIVINEATTACK, VarbitID.DIVINEATTACK_POTION_TIME, 1, new Color(70, 90, 220), null),
  DIVINE_STRENGTH("Divine super strength", "divines", ItemID._4DOSEDIVINESTRENGTH, VarbitID.DIVINESTRENGTH_POTION_TIME, 1, new Color(220, 220, 220), null),
  DIVINE_DEFENCE("Divine super defence", "divines", ItemID._4DOSEDIVINEDEFENCE, VarbitID.DIVINEDEFENCE_POTION_TIME, 1, new Color(220, 210, 90), null),
  DIVINE_RANGING("Divine ranging", "divines", ItemID._4DOSEDIVINERANGE, VarbitID.DIVINERANGE_POTION_TIME, 1, new Color(60, 170, 220), null),
  DIVINE_MAGIC("Divine magic", "divines", ItemID._4DOSEDIVINEMAGIC, VarbitID.DIVINEMAGIC_POTION_TIME, 1, new Color(230, 170, 70), null),
  DIVINE_BASTION("Divine bastion", "divines", ItemID._4DOSEDIVINEBASTION, VarbitID.DIVINEBASTION_POTION_TIME, 1, new Color(60, 170, 220), null),
  DIVINE_BATTLEMAGE("Divine battlemage", "divines", ItemID._4DOSEDIVINEBATTLEMAGE, VarbitID.DIVINEBATTLEMAGE_POTION_TIME, 1, new Color(230, 170, 70), null),
  ANTIFIRE("Antifire", "antifire", ItemID._4DOSE1ANTIDRAGON, VarbitID.ANTIFIRE_POTION, 30, new Color(150, 60, 200), null),
  SUPER_ANTIFIRE("Super antifire", "antifire", ItemID._4DOSE3ANTIDRAGON, VarbitID.SUPER_ANTIFIRE_POTION, 20, new Color(190, 80, 230), null),
  STAMINA("Stamina", "stamina", ItemID._4DOSESTAMINA, VarbitID.STAMINA_DURATION, 10, new Color(170, 110, 60), null),
  OVERLOAD("Overload", "overload", ItemID.NZONE4DOSEOVERLOADPOTION, VarbitID.NZONE_OVERLOAD_POTION_EFFECTS, 25, new Color(40, 40, 40), null),
  GOADING("Goading potion", "other", ItemID._4DOSEGOADING, VarbitID.GOADING_POTION_TIMER, 6, new Color(230, 120, 40), null),
  PRAYER_REGEN("Prayer regeneration", "other", ItemID._4DOSE1PRAYER_REGENERATION, VarbitID.PRAYER_REGENERATION_POTION_TIMER, 12, new Color(60, 200, 190), null),
  SURGE("Surge potion", "other", ItemID._4DOSESURGE, VarbitID.SURGE_POTION_TIMER, 10, new Color(240, 210, 60), null),
  MOONLIGHT("Moonlight potion", "other", ItemID._4DOSEMOONLIGHTPOTION, VarbitID.MOONLIGHT_POTION_TIME, 1, new Color(120, 160, 240), null),
  IMBUED_HEART("Imbued heart cooldown", "heart", ItemID.IMBUED_HEART, VarbitID.IMBUED_HEART_TIMER, 10, new Color(160, 30, 60), null),
  // stat boosts (super combat, ranging, magic potions etc.): no game timer, the boost drops 1 level per minute
  ATTACK_BOOST("Attack boost", "stats", -1, -1, 0, new Color(140, 40, 40), Skill.ATTACK),
  STRENGTH_BOOST("Strength boost", "stats", -1, -1, 0, new Color(40, 140, 60), Skill.STRENGTH),
  DEFENCE_BOOST("Defence boost", "stats", -1, -1, 0, new Color(70, 110, 200), Skill.DEFENCE),
  RANGED_BOOST("Ranged boost", "stats", -1, -1, 0, new Color(60, 160, 60), Skill.RANGED),
  MAGIC_BOOST("Magic boost", "stats", -1, -1, 0, new Color(60, 90, 220), Skill.MAGIC),
  // skilling boosts (stews, skill potions, tea, dwarven stout...)
  AGILITY_BOOST("Agility boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.AGILITY),
  HERBLORE_BOOST("Herblore boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.HERBLORE),
  THIEVING_BOOST("Thieving boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.THIEVING),
  CRAFTING_BOOST("Crafting boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.CRAFTING),
  FLETCHING_BOOST("Fletching boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.FLETCHING),
  SLAYER_BOOST("Slayer boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.SLAYER),
  HUNTER_BOOST("Hunter boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.HUNTER),
  MINING_BOOST("Mining boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.MINING),
  SMITHING_BOOST("Smithing boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.SMITHING),
  FISHING_BOOST("Fishing boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.FISHING),
  COOKING_BOOST("Cooking boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.COOKING),
  FIREMAKING_BOOST("Firemaking boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.FIREMAKING),
  WOODCUTTING_BOOST("Woodcutting boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.WOODCUTTING),
  FARMING_BOOST("Farming boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.FARMING),
  RUNECRAFT_BOOST("Runecraft boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.RUNECRAFT),
  CONSTRUCTION_BOOST("Construction boost", "skilling", -1, -1, 0, new Color(200, 170, 60), Skill.CONSTRUCTION);

  private final String label;
  private final String group;
  private final int itemId;
  private final int varbit;
  private final int ticksPerUnit;
  private final Color color;
  private final Skill skill; // set for stat boosts
}

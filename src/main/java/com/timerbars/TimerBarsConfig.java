package com.timerbars;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup("timerBars")
public interface TimerBarsConfig extends Config {
  enum Orientation { VERTICAL, HORIZONTAL }

  @ConfigSection(name = "Look", description = "Size and direction of the bars", position = 0)
  String look = "look";

  @ConfigSection(name = "Timers", description = "Which timers get a bar", position = 1)
  String timers = "timers";

  @ConfigItem(keyName = "arrange", name = "Show all bars (to arrange)",
      description = "Show every enabled bar full, so you can Alt+drag them into place. Turn off when done.",
      position = -1)
  default boolean arrange() {
    return false;
  }

  @ConfigItem(keyName = "separate", name = "Separate bars",
      description = "Off: all bars sit side by side in one box you drag as one. On: every bar is its own box you drag separately.",
      section = look, position = 0)
  default boolean separate() {
    return false;
  }

  @Range(min = 0, max = 40)
  @ConfigItem(keyName = "gap", name = "Gap between bars", description = "Space between bars when they sit together.",
      section = look, position = 6)
  default int gap() {
    return 4;
  }

  @ConfigItem(keyName = "orientation", name = "Direction", description = "Vertical bars drain downwards, horizontal ones leftwards.",
      section = look, position = 1)
  default Orientation orientation() {
    return Orientation.VERTICAL;
  }

  @Range(min = 30, max = 600)
  @ConfigItem(keyName = "length", name = "Bar length", description = "Length of each bar in pixels.", section = look, position = 2)
  default int length() {
    return 160;
  }

  @Range(min = 8, max = 80)
  @ConfigItem(keyName = "thickness", name = "Bar thickness", description = "Width of each bar in pixels.", section = look, position = 3)
  default int thickness() {
    return 24;
  }

  @ConfigItem(keyName = "showText", name = "Show time left", description = "Write the time left on the bar.", section = look, position = 4)
  default boolean showText() {
    return true;
  }

  @ConfigItem(keyName = "ticks", name = "Show time in ticks",
      description = "Write the time left in game ticks (0.6 seconds each), like 50t, instead of seconds.",
      section = look, position = 4)
  default boolean ticks() {
    return false;
  }

  @Range(min = 0, max = 120)
  @ConfigItem(keyName = "warnSeconds", name = "Flash below (seconds)",
      description = "The bar flashes when less than this much time is left. 0 = never.", section = look, position = 5)
  default int warnSeconds() {
    return 15;
  }

  @ConfigItem(keyName = "divines", name = "Divine potions", description = "Divine combat, attack, strength, defence, ranging, magic, bastion, battlemage.", section = timers, position = 10)
  default boolean divines() {
    return true;
  }

  @ConfigItem(keyName = "antifire", name = "Antifire", description = "Antifire and super antifire (incl. extended).", section = timers, position = 11)
  default boolean antifire() {
    return true;
  }

  @ConfigItem(keyName = "stamina", name = "Stamina", description = "Stamina potion.", section = timers, position = 12)
  default boolean stamina() {
    return true;
  }

  @ConfigItem(keyName = "overload", name = "Overload (NMZ)", description = "Nightmare Zone overload.", section = timers, position = 13)
  default boolean overload() {
    return true;
  }

  @ConfigItem(keyName = "other", name = "Other potions", description = "Goading, prayer regeneration, surge and moonlight potions.", section = timers, position = 14)
  default boolean other() {
    return true;
  }

  @ConfigItem(keyName = "heart", name = "Imbued heart cooldown", description = "Imbued / saturated heart cooldown.", section = timers, position = 15)
  default boolean heart() {
    return false;
  }

  @ConfigItem(keyName = "stats", name = "Stat boosts",
      description = "Attack, Strength, Defence, Ranged and Magic boosts from normal potions: time until the boost is gone.",
      section = timers, position = 9)
  default boolean stats() {
    return true;
  }

  @ConfigItem(keyName = "skilling", name = "Skilling boosts",
      description = "Boosts to non-combat skills (Agility, Herblore, Thieving, Mining, Fishing etc.): time until the boost is gone.",
      section = timers, position = 9)
  default boolean skilling() {
    return false;
  }

  @ConfigItem(keyName = "cannon", name = "Cannonballs",
      description = "Cannonballs left in your dwarf multicannon. A full bar is what your cannon holds (30, more with Combat Achievements).",
      section = timers, position = 17)
  default boolean cannon() {
    return true;
  }

  @Range(min = 0, max = 60)
  @ConfigItem(keyName = "cannonWarn", name = "Cannon flash below (balls)",
      description = "The cannonball bar flashes when this many balls or fewer are left. 0 = never.", section = timers, position = 18)
  default int cannonWarn() {
    return 5;
  }

  @ConfigItem(keyName = "sail", name = "Sail boosts (wind motes)",
      description = "The speed boost while sailing, from releasing a wind mote or trimming the sails (you or your crew).",
      section = timers, position = 19)
  default boolean sail() {
    return true;
  }

  @ConfigItem(keyName = "thrall", name = "Thrall", description = "How long your thrall has left.", section = timers, position = 16)
  default boolean thrall() {
    return true;
  }
}

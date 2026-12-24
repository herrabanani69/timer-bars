# Timer Bars

Shows your potion, stat boost and thrall timers as big bars that drain as time runs out.
The bars sit side by side in one box you can Alt+drag anywhere, or each bar can be its own box.

## Timers

- **Divine potions** (combat, attack, strength, defence, ranging, magic, bastion, battlemage)
- **Antifire** and **super antifire** (incl. extended)
- **Stamina**
- **Overload** (Nightmare Zone)
- **Goading, prayer regeneration, surge and moonlight potions**
- **Imbued / saturated heart cooldown** (off by default)
- **Cannonballs** left in your dwarf multicannon: a full bar is what your cannon holds (30, or 35/45/60 with the medium/hard/elite Combat Achievement tiers)
- **Thrall** (from the "You resurrect a ... thrall" message; 1 tick per Magic level, doubled with the Master combat achievement tier)
- **Sail boosts**: the speed boost while sailing, from a released wind mote or trimmed sails (yours or your crew's)
- **Stat boosts** from normal potions (Attack, Strength, Defence, Ranged, Magic): the boost size and the time until it has fully worn off
- **Skilling boosts** (off by default): the same for non-combat skills

Sail boosts are timed from the game's messages. How long one lasts depends on the boat, so the first one can be off;
after that the bar uses the length it measured.

Potion timers use the same game values as RuneLite's Timers & Buffs plugin.
Stat boosts have no game timer: boosted stats drop by one level every minute (every 1.5 minutes with Preserve),
so the time shown is worked out from the boost size and when the last drop happened. Right after drinking,
before the first drop, it can be up to a minute too long.

## Settings

- **Separate bars**: one shared box (default) or one box per bar
- **Direction**: vertical or horizontal bars
- **Bar length / thickness / gap**
- **Show time left** on the bar
- **Show time in ticks**: game ticks (like 50t) instead of seconds
- **Flash below (seconds)**: the bar flashes red near the end
- **Show all bars (to arrange)**: shows every enabled bar so you can drag them into place
- Each timer group can be turned on or off

## Feedback

Bug, idea or anything else? Use the [feedback form](https://docs.google.com/forms/d/e/1FAIpQLSfKCNmaKbTQx9atJaVHFowWM4Xoc5LQqnwhGkHMo4a9uv8v8w/viewform), no account needed.

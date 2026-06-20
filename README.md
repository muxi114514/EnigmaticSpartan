# EnigmaticSpartan

**Spartan Weaponry weapons forged from Enigmatic Legacy's Etherium.**

EnigmaticSpartan is a compatibility add-on that brings the full Spartan Weaponry
weapon line-up to **Etherium**, the end-game material from **Enigmatic Legacy** — so
you can wield greatswords, longbows, halberds, scythes and more forged from the
Ether.

## ⚔️ Content

Every Spartan Weaponry weapon type (24 in total) is available in **Etherium**:

> Dagger · Parrying Dagger · Longsword · Katana · Saber · Rapier · Greatsword ·
> Battle Hammer · Warhammer · Spear · Halberd · Pike · Lance · Longbow ·
> Heavy Crossbow · Throwing Knife · Tomahawk · Javelin · Boomerang · Battleaxe ·
> Flanged Mace · Glaive · Quarterstaff · Scythe

- **Blade:** Etherium Ingot · **Handle / pole:** Ender Rod (both from Enigmatic Legacy).
- **Textures:** animated etherium-blue weapons — a glowing Etherium blade on an Ender-Rod
  handle, recolored from Spartan Weaponry's iron set.
- **Material stats** (configurable, defaults): harvest level 5 · 8888 durability ·
  +8 attack damage · enchantability 35.

## 🛡️ Etherium Shield (signature trait)

Channel your own life into an Etherium shield — a high-risk, high-reward loop:

- **Drain:** attacking while above 40% health drains a slice of your own health each
  hit (toggleable), pushing you toward the danger zone.
- **Gradient shield (40–100% HP):** as your health drops, an Etherium shield grows
  stronger — reducing melee damage, deflecting projectiles, knocking attackers back,
  with Ether particles. It reaches near-full strength just above 40%.
- **Below 40% HP:** the weapon shield yields completely — that range belongs to the
  **Etherium Armor set shield** from Enigmatic Legacy, so the two never overlap and the
  armor keeps its purpose.
- **+1 attack reach** while wielding.

All shield values (threshold, reduction, drain amount, reach) are configurable in
`config/enigmaticspartan-common.toml` (defaults mirror Enigmatic Legacy's etherium
shield).

## 📦 Requirements

This is an **add-on** — all of the following are required:

- Minecraft **1.20.1** (Forge 47.x)
- **Spartan Weaponry**
- **Spartan Toolkit**
- **Enigmatic Legacy** 2.30.1+

## 🔨 Building

The dependency jars are **not** included in this repository. Place them in `libs/`
before building:

```
libs/SpartanWeaponry-3.2.1.jar
libs/spartantoolkit-1.6.1.jar
libs/EnigmaticLegacy-2.30.1.jar
```

Then run `gradlew build`; the jar is produced under `build/libs/`.

## ❤️ Credits

- **Spartan Weaponry** by *ObliviousSpartan* — the weapon framework this builds on;
  item textures are recolored from its assets.
- **Spartan Toolkit** by *krelox* — the add-on framework.
- **Enigmatic Legacy** by *Aizistral* — the Etherium material, Ender Rod and shield it
  integrates with.
- Add-on author: **max-z**.

## Languages

English · Simplified Chinese (简体中文)

<div align="center">

<img src="src/main/resources/assets/antidote/icon.png" alt="Antidote Mod Icon" width="128" />

# Antidote (Disabilities Addon)

**Craftable medicinal cures, alchemical splash & curse potions, a village medical economy, and a wandering spiritual healer for the Disabilities mod.**

[![CurseForge](https://img.shields.io/badge/CurseForge-Disabilities%3A%20Antidote-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/disabilities-antidote)
[![Minecraft](https://img.shields.io/badge/Minecraft-26.3-62B47A?style=for-the-badge&logo=minecraft&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/disabilities-antidote)
[![Fabric](https://img.shields.io/badge/Loader-Fabric-DBD0B4?style=for-the-badge)](https://fabricmc.net/)
[![License](https://img.shields.io/badge/License-GPL--3.0-blue?style=for-the-badge)](LICENSE)

[Features](#-features) • [Alchemistry](#-alchemistry--brewing-system) • [Vending Machine](#-medical-vending-machine--economy) • [Wandering Monk](#-the-wandering-monk) • [Recipes](#-antidote-reference--crafting-recipes) • [Installation](#-installation)

</div>

---

> [!IMPORTANT]
> **Required Dependency:** **Antidote** is a companion addon for the **[Disabilities](https://modrinth.com/mod/disabilities)** mod (`>= 0.5.0`) by **OddSense**. It will not cure or inflict any conditions without the base Disabilities mod installed.
>
> All credit for the Disabilities mod and its core mechanics goes to **OddSense**.

---

## ✨ Features

- **30 Condition-Specific Antidotes** — Individual drinkable cures for every disability, crafted with thematic vanilla ingredients.
- **God Antidote** — An endgame cure-all that cleanses every active disability at once and resets the disability timer.
- **93 Vanilla Brewing Recipes** — Brew **Splash Antidotes** (AoE cures), **Corrupt Potions** (drinkable curses), and **Splash Corrupt Potions** (offensive AoE PvP weapons) in a standard Brewing Stand.
- **Medical Vending Machine** — A 2-block tall appliance generating naturally in village churches with real-time smart search, inventory balance scanning, an in-game Recipe Library, an ingot-to-emerald ATM, and Hero of the Village discounts.
- **Wandering Monk** — A peaceful traveling hermit who roams the Overworld, Nether, and End offering **Blessed Bread of Relief** and **Fruit of Enlightenment** in exchange for humble food.
- **Dedicated Advancement Tree** — *"The Path to Healing"* tab featuring 12 progression advancements across curing, commerce, pilgrimage, and corrupt alchemistry.
- **Visual & Audio Polish** — Dynamic color tinting per condition (with dark-purple shifts for corrupt variants), custom particles, sound effects, action-bar feedback, and an organized **Antidotes** creative tab.

---

## 🧪 Alchemistry & Brewing System

Process any Antidote in a standard **Brewing Stand** (powered by Blaze Powder) to unlock 93 data-driven alchemical variants:

```mermaid
flowchart LR
    A["🧪 Standard Antidote<br/>(30 Conditions + God)"] -->|"+ Gunpowder"| B["💦 Splash Antidote<br/>(4-Block AoE Cure)"]
    A -->|"+ Poisonous Potato"| C["☠️ Corrupt Potion<br/>(Drinkable Curse)"]
    C -->|"+ Gunpowder"| D["💥 Splash Corrupt Potion<br/>(4-Block AoE Curse Weapon)"]
```

| Variant | Brewing Input | Radius / Target | Effect |
| :--- | :--- | :--- | :--- |
| **Splash Antidote** | Antidote + Gunpowder | 4-block AoE | Cures that specific condition for all players in range. **Splash God Antidote** cures all 30 and resets the timer. |
| **Corrupt Potion** | Antidote + Poisonous Potato | Drinker | Permanently inflicts the corresponding disability. **Corrupt God Potion** inflicts all 30 at once with soul flame & wither effects. |
| **Splash Corrupt Potion** | Corrupt Potion + Gunpowder | 4-block AoE | Throwable PvP weapon that permanently inflicts the condition on all players caught in the splash cloud. |

---

## 🏥 Medical Vending Machine & Economy

The **Medical Vending Machine** (`antidote:medical_vending_machine`) is an uncraftable 2-block tall medical station found naturally near brewing stands inside **Village Churches** across Plains, Desert, Savanna, Taiga, and Snowy biomes.

### Key Capabilities

- **Iron Pickaxe Harvesting** — Requires an Iron Pickaxe or higher to pick up; mining with bare hands or wood/stone tools safely prevents drops.
- **Real-Time Smart Search** — Top-right search bar filters the active tab (*Antidotes*, *Ingredients*, *God Tier*, or *Recipe Library*) by item name, condition, lore, or crafting ingredients (e.g., searching `"Carrot"` surfaces the Blindness Antidote). Input-isolated so typing `E` or `Q` won't close the screen or drop items; press `Esc` or right-click to clear.
- **Direct Inventory Checkout** — Scans your inventory for Emeralds and Diamonds with green (affordable) and red (insufficient funds) borders.
- **In-Game Recipe Library** — Displays all 31 antidote recipes, lore descriptions, visual 2×2 crafting grids, and direct one-click purchasing.
- **Built-In ATM Exchange** — Convert surplus ingots into Emeralds (**16 Copper → 1 Emerald**, **4 Iron → 1 Emerald**, **2 Gold → 1 Emerald**, configurable) with **x1** and **x64** quick-exchange buttons.
- **Hero of the Village Discounts** — Players with the Hero of the Village effect receive automatic percentage discounts across the entire catalog and Recipe Library.

### Default Pricing

| Category | Offerings | Default Price |
| :--- | :--- | :--- |
| **Raw Ingredients** | Ghast Tear, Glistering Melon, Spyglass, Honey, Slimeball, etc. | `30–36 Emeralds` |
| **Standard Antidotes** | Any of the 30 condition-specific antidotes | `48 Emeralds` |
| **God Tier** | Nether Star | `100 Emeralds + 10 Diamonds` |
| **God Tier** | Totem of Undying | `120 Emeralds + 20 Diamonds` |
| **God Tier** | God Antidote (Full Cure-All) | `200 Emeralds + 20 Diamonds` |

<details>
<summary><b>⚙️ Configuration & Admin Commands (<code>config/antidote.json</code>)</b></summary>

Pricing, ATM rates, and Monk spawning are stored in `.minecraft/config/antidote.json` and automatically synced to all connected clients in multiplayer.

All commands below require OP / permission level 2:

| Command | Description |
| :--- | :--- |
| `/antidote price antidotes <emeraldCost>` | Set base Emerald cost for standard antidotes |
| `/antidote price ingredients <emeraldCost>` | Set base Emerald cost for raw ingredients |
| `/antidote price god_antidote <emeralds> [diamonds]` | Set God Antidote base Emerald and Diamond price |
| `/antidote multiplier <category> <value>` | Adjust percentage multiplier live |
| `/antidote atm` | View current ATM ingot-to-emerald exchange rates |
| `/antidote atm <copper\|iron\|gold> <amount>` | Set ingots required (`1–64`) per Emerald |
| `/antidote reload` | Reload `config/antidote.json` and sync to all online players |
| `/antidote monk spawn` | Immediately spawn a Wandering Monk near you |
| `/antidote monk status` | View live Monk spawner stats across Overworld, Nether, and End |
| `/antidote monk dimension <overworld\|nether\|end> <true\|false>` | Toggle natural Monk spawning per dimension |
| `/antidote monk rate <multiplier>` | Scale global spawn rate (`1.0` = 50 min default, `0.0` = disabled) |
| `/antidote monk rate <nether\|end> <multiplier>` | Adjust Nether or End rate multiplier (default `0.25x`) |
| `/antidote monk reset` | Reset Wandering Monk spawn cycles to 0 minutes |

</details>

---

## 🧘 The Wandering Monk

The **Wandering Monk** (`antidote:wandering_monk`) is a peaceful, Franciscan-style hermit who rejects worldly coin and offers sacred cleanses in exchange for humble sustenance.

### Sacred Offerings

| Offering | Cost | Stock / Visit | Effect on Consumption |
| :--- | :--- | :--- | :--- |
| **Blessed Bread of Relief** | 5 Bread | **3 uses** | Edible even when full. Cures **1 random active disability** with green sparkle particles. |
| **Fruit of Enlightenment** | 20 Bread + 2 Honey Bottles | **1 use** | Edible even when full (enchanted glint apple). Cures **all active disabilities**, resets the timer, refunds 2 glass bottles, and plays a totem resonance. |

### Pilgrimage & Behavior

- **Multi-Dimension Spawning** — Up to **1 Monk** can be active per enabled dimension (`Overworld` at `1.0x`, `Nether` and `End` at `0.25x` by default, with safe terrain checks).
- **40-Minute Stay & Farewell** — Stays for up to 40 real-time minutes (`48,000` ticks). After completing trades, he tolls a church bell, swirls incense and golden sparkles, and departs 3 seconds later.
- **Pacifist Defense** — Never retaliates if attacked; deploys a holy smokescreen that briefly blinds and slows attackers for 5 seconds, then teleports up to 16 blocks to safety.

<details>
<summary><b>🕰️ Escalating Spawn Schedule (2.5 Minecraft Day Cycle)</b></summary>

Checks run once per minute (`1,200` ticks) for zero-lag overhead and scale with `/tick rate`:

| Real Time (20 TPS) | In-Game Time | Cumulative Spawn Chance |
| :--- | :--- | :--- |
| **0 – 2 min** | 0.0 – 0.1 MC days | **0%** (Grace period) |
| **4 min** | 0.2 MC days | **10%** |
| **6 min** | 0.3 MC days | **25%** |
| **10 min** | 0.5 MC days | **35%** |
| **20 min** | 1.0 MC day | **50%** |
| **30 min** | 1.5 MC days | **75%** |
| **40 min** | 2.0 MC days | **80%** |
| **50 min** | 2.5 MC days | **99%** |
| **> 50 min** | > 2.5 MC days | **100% (Guaranteed)** |

</details>

---

## 📖 Antidote Reference & Crafting Recipes

All 31 antidotes use **shapeless crafting recipes** compatible with any 2×2 or 3×3 crafting grid.

<details>
<summary><b>🧪 View all 31 Antidote Recipes & Item IDs</b></summary>

| Antidote | Item ID | Ingredients (Shapeless) | Effect |
| :--- | :--- | :--- | :--- |
| **God Antidote** | `antidote:god_antidote` | Water Bottle, Nether Star, Totem of Undying | Cures all active disabilities & resets timer |
| **Blindness Antidote** | `antidote:blind_antidote` | Water Bottle, Golden Carrot, Spider Eye | Cures permanent blindness |
| **Color Blindness Antidote** | `antidote:color_blind_antidote` | Water Bottle, Glowstone Dust, Ink Sac | Restores vibrant color vision |
| **Deafness Antidote** | `antidote:deaf_antidote` | Water Bottle, Note Block, White Wool | Restores hearing and sound perception |
| **Diabetes Antidote** | `antidote:diabetes_antidote` | Water Bottle, Honeycomb, Apple | Balances blood sugar and food tolerance |
| **Schizophrenia Antidote** | `antidote:schizophrenia_antidote` | Water Bottle, Gold Nugget, Fermented Spider Eye | Clears hallucinations and mental noise |
| **Muteness Antidote** | `antidote:mute_antidote` | Water Bottle, Note Block, Feather | Restores voice and speech in chat |
| **Seizures Antidote** | `antidote:seizures_antidote` | Water Bottle, Honey Bottle, Glow Berries | Stabilizes nervous reflexes and convulsions |
| **Cancer Antidote** | `antidote:cancer_antidote` | Water Bottle, Glistering Melon Slice, Ghast Tear | Halts maximum health deterioration |
| **OCD Antidote** | `antidote:ocd_antidote` | Water Bottle, Clock, Compass | Relieves compulsive urges |
| **Amputated Offhand Antidote** | `antidote:amputated_offhand_antidote` | Water Bottle, Shield, Slimeball | Regenerates the offhand limb |
| **Amputated Leg Antidote** | `antidote:amputated_leg_antidote` | Water Bottle, Leather Boots, Slimeball | Restores natural walking and movement |
| **Dyslexia Antidote** | `antidote:dyslexia_antidote` | Water Bottle, Book, Glow Ink Sac | Clarifies scrambled text and symbols |
| **Short Stature Antidote** | `antidote:short_antidote` | Water Bottle, Bone Meal, Red Mushroom | Restores standard player height and reach |
| **Dementia Antidote** | `antidote:dementia_antidote` | Water Bottle, Chest, Book | Prevents inventory scrambling and lost memories |
| **Asthma Antidote** | `antidote:asthma_antidote` | Water Bottle, Pufferfish, Feather | Restores lung capacity and running endurance |
| **Cerebral Palsy Antidote** | `antidote:cerebral_palsy_antidote` | Water Bottle, Honey Bottle, Slimeball | Smoothes voluntary muscle coordination |
| **Narcolepsy Antidote** | `antidote:narcolepsy_antidote` | Water Bottle, Redstone Dust, Cocoa Beans | Prevents sudden sleep episodes and fatigue |
| **Parkinson's Antidote** | `antidote:parkinsons_antidote` | Water Bottle, Sweet Berries, Iron Ingot | Steadies shaky crosshairs and motor control |
| **Pollen Allergy Antidote** | `antidote:pollen_allergy_antidote` | Water Bottle, Honeycomb, Dandelion | Removes fatal allergic reaction to pollen |
| **Insomnia Antidote** | `antidote:insomnia_antidote` | Water Bottle, White Wool, Sweet Berries | Restores the natural ability to sleep |
| **Arthritis Antidote** | `antidote:arthritis_antidote` | Water Bottle, Magma Cream, Blaze Powder | Eliminates mining and attack fatigue |
| **Brittle Bones Antidote** | `antidote:brittle_bones_antidote` | Water Bottle, Bone Block, Iron Ingot | Reinforces skeletal durability against fall damage |
| **ADHD Antidote** | `antidote:adhd_antidote` | Water Bottle, Copper Ingot, Redstone Dust | Prevents involuntary hotbar switching |
| **Tourette's Antidote** | `antidote:tourettes_antidote` | Water Bottle, Note Block, Sugar | Calms involuntary vocal tics and sudden jerks |
| **Vertigo Antidote** | `antidote:vertigo_antidote` | Water Bottle, Feather, Compass | Restores balance and stops world spinning |
| **Prosopagnosia Antidote** | `antidote:prosopagnosia_antidote` | Water Bottle, Carved Pumpkin, Glowstone Dust | Restores facial recognition of all mobs |
| **Scoliosis Antidote** | `antidote:scoliosis_antidote` | Water Bottle, Bamboo, Iron Chain | Straightens permanently tilted perspective |
| **Kleptomania Antidote** | `antidote:kleptomania_antidote` | Water Bottle, Chest, Gold Ingot | Restores the ability to discard and drop items |
| **Lactose Intolerance Antidote** | `antidote:lactose_intolerance_antidote` | Water Bottle, Milk Bucket, Apple | Prevents fatal reaction to dairy and milk |
| **Anosognosia Antidote** | `antidote:anosognosia_antidote` | Water Bottle, Spyglass, Glowstone Dust | Restores awareness of active conditions |

</details>

---

## 📦 Installation

### Requirements

- **Minecraft:** `26.3`
- **Fabric Loader:** `0.20.1` or higher
- **Fabric API**
- **Disabilities Mod:** `0.5.0+26.3` or higher
- **Java:** `25`

### Client & Dedicated Server

1. Download **Disabilities: Antidote** from **[CurseForge](https://www.curseforge.com/minecraft/mc-mods/disabilities-antidote)** (or [GitHub Releases](https://github.com/leanwell/antidote-mod/releases)).
2. Place **Fabric API**, **Disabilities**, and `antidote-1.3.4.jar` into your `mods/` folder.
3. For multiplayer, install Antidote on **both the server and all connecting clients** for full synchronization of models, configs, translations, and particles.

---

## 🛠️ Building from Source

Requires **Java 25 JDK**:

```bash
git clone https://github.com/leanwell/antidote-mod.git
cd antidote-mod
./gradlew build
```

The compiled JAR will be output to `build/libs/antidote-1.3.4.jar`.

---

## 📄 License

This project is licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see the [LICENSE](LICENSE) file for details.

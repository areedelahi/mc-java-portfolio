# Dregora Server Mega-Update: Implementation Plan

This document outlines the complete set of features, bug fixes, and mechanical changes requested from the video transcription. It is structured to ensure no described details are missed.

## Open Questions
- **Autocrafter Dimensions:** Is there a specific chunk-loading mod we should hook into to keep the autocrafter running, or should it just forcibly re-initialize on chunk load?
- **Shulker Box Starter Kit:** To prevent the client crash you mentioned when `/give`-ing complex Shulker boxes, we will likely generate the items via NBT internally rather than a raw command.
- **Corium Radiation:** If placing physical Corium blocks causes lag or chunk corruption, would applying a ticking radiation debuff/potion effect to players inside the arena coordinates be an acceptable alternative?

---

## 1. Bug Fixes & UI Polish

### A. Potion & NBT Order Linking
- [x] **Issue:** Custom potions (e.g., Luck V, Glitch potions) all group together in `/orders` as a generic "Minecraft Potion" regardless of NBT data.
- [x] **Fix:** Update the listing and buy order logic to strictly compare and separate items based on NBT data/tags, not just the base Item ID.

### B. Auction House Price Visibility
- [x] **Issue:** Items with maxed-out enchants or extremely long tooltips push the price tag off-screen or cause it to stop displaying entirely.
- [x] **Fix:** Refactor the lore generation in `AuctionGui` so the Price and Click-to-buy instructions are prioritized at the top of the tooltip, or ensure they render properly regardless of NBT length.

### C. Search Enchants on Books & Gear
- [x] **Issue:** Searching for "Supreme Sharpness" yields no results unless you search "Enchanted Book" and manually scroll.
- [x] **Fix:** Update the `hasSearch` filtering logic to scan through an item's NBT enchantments list (translating the enchantment ID to its localized name) so players can search for specific enchantments directly.

### D. Autocrafter Fixes
- [x] **XP Tomes:** Ensure the autocrafter recognizes and successfully crafts full/empty XP Tomes (currently failing).
- [x] **Chunk Unloading:** Fix the autocrafter abruptly breaking when swapping dimensions or leaving a base. It must instantly resume crafting upon chunk reload without hanging.

### E. Menu & Sign Cleanup
- [x] **Duration:** Remove auction and order durations completely. Everything is infinite (`99999` hours).
- [x] **Hide Data:** Remove the "Time" and "Buyer/Seller name" from the lore in `/orders` and `/ah`. Only show the item, enchants, and the Price.
- [x] **Admin Prefixes:** Verify and enforce `k`, `m`, and `b` suffix support for `/ahadmin` and `/pay`.

---

## 2. Command Enhancements

### A. `/sell` GUI overhaul(done)
- **Current:** Insta-sells all matching items without confirmation.
- **New Behavior:** Opens a confirmation GUI with three primary buttons:
  1. **Insta-Sell Everything:** Confirms and processes the sale.
  2. **Cancel:** Closes the GUI.
  3. **Blacklist Held Item:** Blacklists the item currently held in the player's main hand from being sold. Closes the GUI so the player can re-type `/sell` and repeat the process to blacklist multiple items.
  4. *(Optional)* **Info Button:** Unclickable pane explaining the buttons.

### B. `/relist` (Auto-Flipper)(done)
- **Function:** An automatic buy-order to auction-house pipeline.
- **Mechanics:** 
  - Holding an item, run `/relist <buy_price> <sell_price> <quantity>`.
  - Places a buy order. When a player fulfills that order, the items instantly bypass the buyer's inventory and are re-listed directly onto the Auction House at the specified `<sell_price>`.
  - **Math splitting:** If a player sells an uneven amount (e.g. 70 dirt), the mod mathematically splits it into stacks (64 listed at the 64x price, 6 listed at the 6x price).
  - Infinite duration, uncollectible (since it auto-lists).

### C. `/collections` Leaderboard (done)
- **Function:** Tracks who has sold the most of any specific item to `/sell` or `/orders` (e.g., Sugarcane).
- **Mechanics:** Opens a GUI showing a global top 10 leaderboard for the given item, alongside the viewer's personal rank and total sold. Pulls historical data directly from the Orders database.

### D. `/duel <username>` (PvP Arena)
- **Function:** Instigates a 1v1 PvP duel in an isolated arena/dimension (potentially hooking into Forge Essentials MWTP).
- **GUI:** Opens a menu with 6 options (5 Kits, 1 "No Kit").
- **Mechanics:**
  - Sends a clickable accept/deny request to the target.
  - Backs up both players' current inventories.
  - If a kit is chosen: equips the specific kit items (e.g., Melee, Gun, Bow, Wolf, Craft).
  - **Racial Buff Wipe:** Forces players to equip an Elf or Goblin ring to temporarily override permanent race transformations (e.g., Dragon race).
  - "No Kit" mode allows players to fight with their current gear with KeepInventory implicitly active.
  - Upon win/loss, players are teleported back, original inventories restored, and the arena floor is wiped of dropped items.

---

## 3. New Features & Content

### A. Target Dummy (DPS Mob)
- **Function:** An indestructible mob (Blaze, Pillager, Pig, etc.) with infinite health used for DPS testing.
- **Mechanics:** 
  - Calculates and spits out DPS numbers into the player's chat.
  - Spawned via a custom Spawn Egg purchasable in `/shop`.
  - Removable by crouch-right-clicking it. No refund on break.

### B. Starter Kit
- **Trigger:** Given to players on their very first join, or upon a naked natural/bed respawn (dying without Keep Inventory).
- **Contents:** Configurable Shulker Box containing:
  - 1x Compass (X/Z coordinates).
  - 1x Barometer (Y coordinate).
  - 1x Stone Axe.
  - 1x Basic Magic Spell Wand (see Magic System).

### C. Custom Magic System
- **Concept:** Repurpose existing unused "Varied Commodities" wands to cast server-sided particle spells consuming Money or XP instead of items.
- **Tier 1 (Basic / Starter Kit):** 
  - e.g., Wooden Staff. 
  - Costs $1,000 per cast. Deals 1 damage per $1,000 the player has (caps at 25 damage).
- **Tier 2 (Mid-Game / Fire Veil / Hyperion-style):** 
  - Consumes XP (e.g., 1 level per cast up to 250). 
  - OR a Wither Impact clone: Teleports the player 10 blocks forward, creates a massive explosion/particle effect (Firestorm/Lightning arrows), deals heavy AoE damage, and grants short absorption/healing. No cooldown, heavily drains resources.
- **Tier 3 (Late-Game / Mythril Staff):**
  - Activated by Crouch + Right Click.
  - Consumes $1,000,000 per cast.
  - Summons high-velocity arrows for insane visual particle effects around the player (10-block radius).
  - Deals 1 damage per 1 million dollars in the player's bank, capped at 250 flat damage (pierces armor/i-frames). Player is immune to their own cast.

### D. Endgame Mob Drops
- **Adapted Mobs (Lost Cities / Underneath):** Longarms, Summoner, Reeker, Magicator, Yellow Eye, Bolster, Arachnica.
  - **Drop:** 1x Gem to the killer.
- **Ancient Bosses:** Ancient Dreadnaught, Ancient Overlord.
  - **Drop:** 2x Gems to the killer.
- **Assimilated Ender Dragon (Natural & Brutal Towers variants):**
  - **Drop:** 2x Gems + 1x Magic Spell Item (Configurable).

---

## 4. The "Underneath" Boss Altar Event

### A. The Altar & Activation
- **Dimension Lock:** Can *only* be activated in the Underneath/Source dimension (Dim 33 / 111 / -3).
- **Structure:** Identical to the standard Lycanite boss altars (Red, Purple, Turquoise blocks + Demon, Aberrant, Undead blocks). 
- **Key:** Activated by clicking the center with ANY Soul Key (Base, Emerald, or Diamond).
- **Theatrics:** 
  - Server-wide Title: "Attempting the final PVE challenge..."
  - Spawns vertical lasers/pillars on the boss spawn locations.
  - Plays the Asmodeus boss theme music.

### B. The Arena Generation
- **Execution:** Clears the immediate area and builds a massive cuboid arena.
- **Triple-Layered Walls/Floor/Ceiling:** 
  - Layer 1 (Inner): Unbreakable blocks.
  - Layer 2 (Middle): Corium blocks (to irradiate the arena).
  - Layer 3 (Outer): Unbreakable blocks.
- **Scale:** Extremely tall roof to accommodate flying bosses and massive hitboxes.

### C. The Boss Fight
- **Spawns (Corners):**
  - Asmodeus
  - Rahovart
  - Amalgalich (Requires delayed spawning so his wipe mechanic doesn't instantly eat the other bosses).
  - Assimilated Ender Dragon
- **Minions:** 
  - At least one of *every* Adapted mob.
  - Several Ancient tier mobs (Dreadnaughts, Overlords).
  - Spawns should be delayed/staggered over time to maintain pressure.
- **Center:** An Unbreakable Chest.

### D. The Reward
- Upon the death of all major bosses:
  - The arena walls and roof become breakable so players can leave.
  - The center chest becomes unlockable.
- **Loot:**
  - "PVE Title Token" (Varied Commodities plans with custom lore to trade to Admins).
  - "Morgan" (Excalibur with Sharpness 100).
  - Overpowered Magic Weapons/Guns.

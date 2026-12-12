# Peacekeeper Plugin

**Lore:** Violence is a choice, not a given. But step into the arena, and the choice is made for you.

> [!WARNING]
> **GITHUB** is the only official platform for this plugin, all others are stolen uploads. Do not download them.

## Peacekeeper: Opt-In PvP and Dedicated Combat Zones for Spigot/Paper

**Peacekeeper** is a powerful PvP management plugin designed for Minecraft Java servers. If you've ever struggled with balancing a peaceful survival experience alongside players who want to fight, this plugin solves the problem perfectly. It replaces global PvP rules with an opt-in system, allowing players to decide if and when they want to engage in combat, while providing server admins the ability to enforce PvP in specific areas.

Compatible with **Minecraft Spigot/Paper**, it works seamlessly on Dedicated Servers. Whether you are running a casual SMP or a server with dedicated arenas, Peacekeeper provides the tools you need to manage combat without ruining the experience for builders.

This plugin features an intuitive 1v1 request system, personal PvP toggles, and admin-defined forced combat zones.

*by Areed Elahi*

---

This plugin gives players complete control over their PvP status, preventing random ganking and griefing, while still supporting intense combat through mutual agreements and dedicated zones.

### Features:

*   **Opt-In PvP:** By default, players cannot be attacked. They must explicitly enable PvP or accept a challenge.
*   **PvP Toggles:** Use `/pvptoggle` to turn your personal PvP status on or off at will.
*   **1v1 Challenges:** Use `/pvp <player>` to challenge someone to a fight. They can accept it with `/pvpaccept`.
*   **Forced PvP Zones:** Admins can define specific areas (e.g., arenas or boss rooms) using `/pvpzoneadd` where PvP is forced on for everyone inside.
*   **Combat Logging Prevention:** The built-in `CombatManager` ensures players cannot safely log out while actively in combat.
*   **Zone Management:** Complete suite of tools for admins to list, add, and remove PvP zones dynamically.

### Usage:

The plugin is very easy for both players and admins to use.
*   **To toggle PvP:** Type `/pvptoggle` to enable or disable your vulnerable status.
*   **To challenge someone:** Type `/pvp <playername>` to send a combat request.
*   **To accept a challenge:** Type `/pvpaccept` to begin the duel.
*   **Admin Zone Setup:** Use `/pvpzoneadd <name> <radius>` while standing in the center of your desired arena to create a forced PvP zone.
*   **Admin Zone Management:** Use `/pvpzonelist` and `/pvpzoneremove <name>` to manage existing arenas.

### Installation:

1.  Download the `.jar` file.
2.  Place it in your server's `plugins` folder.
3.  Restart your server. No client-side mods are required.

### Known Limitations:

*   **Zone Shapes:** PvP zones are currently radial (based on a center point and radius) rather than complex polygons.
*   **Environmental Damage:** The plugin primarily manages direct player-vs-player damage. Traps or environmental hazards might still bypass standard PvP protections if not configured properly.

This plugin doesn't require any complex setup and follows standard Spigot API protocols. It uses a clean implementation, ensuring stability on large servers.

---

If you want to support me and donate a small amount, please consider this one time patreon donation (no subscription or membership):
[**Join My Patreon**](https://www.patreon.com/areedelahi)

Join the discord for help and chat:
[**Areed's Discord Server**](https://discord.gg/yourlink)

*Part of the Survival Essentials collection by Areed.*

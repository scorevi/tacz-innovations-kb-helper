# TaCZ Innovations - KB Helper

A required companion mod for **TaCZ Innovations** on Minecraft 1.21.1 / NeoForge 21.1.x.

It provides fusion stat upgrades, capacity and handling bonuses, tiered loot, anvil hints, HUD readability options, settings screens, and stability fixes. The TaCZ Innovations script addon requires this mod and disables itself when the companion is missing or outdated. When this mod is installed without the script addon, script-only settings sections are hidden automatically and companion-only settings remain usable.

## What it adds

- **Magazine capacity and handling upgrades** from gun and attachment fusion, shown as `Capacity:` and `Handling:` lines in tooltips.
- **Hybrid magazines:** fused extended magazines can gain extra capacity or use a higher capacity tier.
- **Tiered loot:** Unfused (`UF-...`) and rare Pre-Fused (`PF-...`) guns, plus A-UF/A-PF attachments, with baked bonuses and clear anvil hints when a fusion is blocked.
- **Dynamic wildcard loot:** new containers receive wildcard loot immediately, without waiting for a restart.
- **Anvil hints:** blocked anvil combinations show a short reason above the anvil before you take the result.
- **HUD options:** optional readability tweaks for ammo display text, shadows, and backdrop colors.
- **Slot border options:** optional colored borders around inventory/container slots and the HUD hotbar for tiered loot guns and attachments (UF/PF and A-UF/A-PF), with per-tier colors.
- **In-game settings:** edit companion server and client settings from the mod menu, including server settings when hosting.

## Requirements

- Minecraft `1.21.1`
- NeoForge `21.1.x`
- Java `21`
- TaCZ `1.2.0` or newer (tested with `1.2.0-hotfix2`)
- TaCZ Innovations script addon (required; install the matching companion and addon versions)

## Installation

1. Close Minecraft.
2. Place the companion jar in your instance's `mods/` folder.
3. If you use the TaCZ Innovations script addon, install or update it in `kubejs/server_scripts/`.
4. Start the game and join your world.

Updating the companion while a world is open requires a game restart before changes take effect.

## Settings

- **Server settings** are available from the companion's settings screen. Options controlled by the TaCZ Innovations scripts are shown only while the script addon is installed.
- **Client settings** cover HUD readability and optional loot slot borders, and are saved to the client config file.
- Changes to settings take effect on the next reload or world restart where required.

## Compatibility

- Designed for single-player and LAN-style play; dedicated-server multiplayer is not supported by the current addon scope.
- The companion reads the addon's item data but does not overwrite your items; the script addon remains the only writer of its data.
- Gunsmith Lib is optional and only needed for the addon's fusion abilities.
- Apotheosis: Modern Ragnarok (AMR), Curios, Sophisticated Backpacks/Storage, Advanced Loot Info, Easy Anvils, and Apothic Enchanting are supported when installed.

## Distribution and license

- Available on CurseForge as a standalone companion project and included with the TaCZ Innovations addon archive.
- Licensed under the **GNU General Public License v3.0 (GPL-3.0)**. See <https://www.gnu.org/licenses/gpl-3.0.html> for the full license text.

# TaCZ Innovations - KB Helper

<p align="center"><img alt="th_b" src="https://i.ibb.co/5hjsN3R3/tacz-innovations-kb-helper-LOGO.png" /></p>

The **required** companion mod for **TaCZ Innovations** on Minecraft 1.21.1 / NeoForge 21.1.x.

It provides fusion stat upgrades, capacity and handling bonuses, tiered loot, anvil hints, HUD readability options, responsive settings screens, enchantment stability fixes, and the runtime hooks the TaCZ Innovations script addon depends on. The script addon performs a contract-version startup check (`CompanionContract` API v1, current release `0.2.33`) and disables itself with one clear error if this mod is missing or outdated.

When this mod is installed without the script addon (or with outdated scripts), script-only settings sections are hidden automatically, stored values remain preserved, companion-only settings remain usable (including the Slot Borders tab, which shows a note that new tiered items will not be generated), and a single info log reports the state.

## What it adds

- **Magazine capacity and handling upgrades** from gun and attachment fusion, shown as `Capacity:` and `Handling:` lines in tooltips.
- **Hybrid magazines:** fused extended magazines can gain extra capacity or use a higher capacity tier.
- **Tiered loot:** Unfused (`UF-...`) and rare Pre-Fused (`PF-...`) guns, plus A-UF/A-PF attachments, with baked bonuses and clear anvil hints when a fusion is blocked.
- **Dynamic wildcard loot:** new containers receive wildcard loot immediately, without waiting for a restart.
- **Anvil hints:** blocked anvil combinations show a short reason above the anvil before you take the result.
- **Enchantment stability:** stale enchantment references are canonicalized during network sync and accepted on save when the live registry has the same key, preventing `Failed to encode packet` / `Failed to save` disconnects after data reloads without rewriting your items.
- **HUD options:** optional readability tweaks for ammo display text, shadows, and backdrop colors.
- **Slot border options:** optional colored borders around inventory/container slots and the HUD hotbar for tiered loot guns and attachments (UF/PF and A-UF/A-PF), with per-tier colors and thickness. Slot borders render from existing item tier markers; when the script addon is missing or outdated, the Slot Borders tab shows a small note that new tiered items will not be generated while existing tiered items still show borders.
- **In-game settings:** responsive server and client settings screens with a fixed layout across tabs, including server settings when in-world.

## Requirements

**For the companion mod itself (standalone):**
- Minecraft `1.21.1`
- NeoForge `21.1.x`
- Java `21`
- TaCZ `1.2.0` or newer (1.2.x - tested with `1.2.0-hotfix2`)

The companion can run without the KubeJS script addon: companion-only client HUD settings and server cap settings remain available while script-only categories and the Debug tab are hidden automatically. Existing item bonuses from earlier script sessions still apply. KubeJS and the script addon are only needed for the full TaCZ Innovations addon experience (fusion/loot/tier systems).

**For the full TaCZ Innovations addon:**
- KubeJS `2101.7.x`
- **TaCZ Innovations script addon** - install matching versions of both the companion and the addon. The script addon requires this companion and disables itself if the companion is missing or outdated. Supported platform is Minecraft 1.21.1 NeoForge + TaCZ 1.2.x. No backports are planned.

## Installation

### GitHub bundled archive (recommended)

The bundled TaCZ Innovations archive includes everything:

```text
mods/
- tacz_innovations_kbhelper-0.2.33.jar
kubejs/
- server_scripts/
   - [TaCZ Innovations]/
      - tacz_core.js
      - tacz_mob_ammo_drops.js
      - tacz_ammo_fusion.js
      - tacz_compats/
         - tacz_ali_compat.js
INSTALL.txt
```

1. Close Minecraft.
2. Copy the `kubejs` folder contents into your instance's `kubejs` folder (merge folders).
3. Copy the jar from `mods/` into your instance's `mods/` folder.
4. If you also downloaded the companion separately, keep only **one** matching companion jar in `mods/`.
5. Start the game and join your world.

### CurseForge (separate downloads)

The addon script package and this companion mod are published as separate CurseForge downloads. Install the companion jar in `mods/` and the script package in `kubejs/server_scripts/` and keep both versions matched. The addon project declares this companion project as a **required dependency**, so the CurseForge App can resolve both together when both projects are available there. Installation steps are kept on the CurseForge project/file descriptions rather than as an instructions file inside the CF archives.

To use the companion **standalone**, install only this companion jar in `mods/`. KubeJS and the script addon are not required for its companion-only features, and script-only settings stay hidden.

### Upgrading from a TaCZ Innovations v1.0.0 install

- Delete the old `[TaCZ Innovations]/` folder entirely before copying the new one. Old v1 scripts (`tacz_kitbash_fusion.js`, `tacz_wildcard_loot.js`, old enchantment-repair compat scripts) must not remain.
- v1 did not use this companion mod. Install the matching companion before rejoining. Existing enchanted/AMR items are protected by the companion's save/sync fixes.
- Custom config values from old scripts are not migrated automatically. Copy them into the new config blocks.
- Existing items and worlds migrate automatically with no reset. New companion bonuses roll on the next fusion.

Updating the companion or addon while a world is open requires a full game restart before changes take effect. Avoid `/reload` with enchanted guns loaded.

## Settings

- **Responsive layout:** Home, Server Settings, HUD Appearance, color picker, and value editor scale to the window and GUI scale. Server/HUD tabs share a fixed panel size, row capacity, preview position, and footer layout. Long labels clip cleanly, notes wrap above the footer, and footer controls wrap onto extra rows when narrow instead of overlapping.
- **Server settings:** edit from the companion's settings screen while in-world (hosting/integrated server). Before a world is loaded, the screen shows the saved server-config values read-only. Options controlled by the TaCZ Innovations scripts (`unfusedGuns`, `prefusedGuns`, and the Debug tab) are shown only while the script addon is installed and contract-compatible.
- **Live vs. loot changes:** capacity, handling, and magazine caps are read live by gameplay/fusion hooks. Gun-tier loot settings apply on the next world load or immediately via **Debug > Rebuild Wildcard Loot**, which is single-player/integrated-server only, works even if startup readiness is still pending, and syncs the live tier config before rebuilding.
- **Fraction hints:** percent/reduction/chance options show fraction-to-percent hints in the value editor.
- **Client settings:** HUD readability and optional loot slot borders are saved to the client config file and update immediately for the preview and rendered HUD.
- **Fail-closed config reads:** if the server config file is unreadable, affected features return safe disabled defaults with a one-time warning and no `Ext` writes.

## Compatibility

- Single-player / LAN scope. Dedicated-server multiplayer is not supported by the current addon scope.
- The companion reads the addon's item data but does not overwrite your items. The script addon remains the only writer of its data.
- Gunsmith Lib is optional and only needed for the addon's fusion abilities.
- Apotheosis: Modern Ragnarok (AMR), Curios, Sophisticated Backpacks/Storage, Advanced Loot Info, Easy Anvils, and Apothic Enchanting are supported when installed.

## Distribution and license

- **GitHub:** distributed as part of the bundled TaCZ Innovations archive together with `INSTALL.txt`.
- **CurseForge:** distributed as a separate companion project alongside the separate TaCZ Innovations script package. The addon lists this project as a required dependency, and the CurseForge archives omit instruction files.
- Licensed under the **GNU General Public License v3.0 (GPL-3.0)**. See the `LICENSE` file in this repository or <https://www.gnu.org/licenses/gpl-3.0.html> for the full license text.


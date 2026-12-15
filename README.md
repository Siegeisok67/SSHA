# SSHA — Siege's SkyHanni Addons

An independent Fabric client addon with a Skyblocker-inspired teal HUD and SkyHanni integration. Created by Siege ([Siegeisok67](https://github.com/Siegeisok67)). No SkyHanni, Skyblocker or SkyOcean source/assets are bundled.

## Project ownership and AI assistance

The source is included so SSHA can be inspected, built, tested, maintained, and improved by its author and contributors. Siege is the project author and maintainer. AI coding tools have assisted with implementation as well as reviewing logic, double-checking changes, and spotting possible errors; the project is therefore not presented as AI-free or as entirely human-written. Siege decides which changes to keep and is responsible for reviewing and testing the project. Automated checks are documented below; some live Minecraft behavior still needs in-game verification.

## Install

Download **ssha_1.6.0.jar** from [GitHub Releases](https://github.com/Siegeisok67/SSHA/releases). Replace the old SSHA jar, do not install both.

Requires Minecraft **26.2**, Java **25**, Fabric Loader **0.19.3+**, Fabric API **0.155.2+26.2**, Fabric Language Kotlin **1.13.12+kotlin.2.4.0+**, and compatible SkyHanni **9.0.0+**. Skyblocker and SkyOcean are optional, not runtime requirements.

## Features

- Compact, more transparent teal HOTM summary and single-line commission rows (name and percentage, no progress bars). Finished commissions stay listed as a green **Completed!** row.
- Widgets appear only in SkyBlock's Dwarven Mines (including Glacite Tunnels), Crystal Hollows and Glacite Mineshafts, never the Hypixel lobby. The position editor can preview enabled widgets outside these areas.
- Skyblocker's commission widget rendering is suppressed while SSHA's HOTM HUD is enabled in a supported area. Disabling SSHA restores it automatically; Skyblocker's saved layout/config is not modified. Compatibility targets Skyblocker 6.10.4's TabHudWidget API; other versions need live verification.
- `/ssha gui` edits the HOTM widget and every enabled grinding/powder widget together. Drag to move, scroll to resize, close to save. A material's Move button also includes other enabled widgets.
- Commission timing starts or resumes only on positive progress or completion, not on first tab visibility. Commission and powder/material trackers pause after **20 seconds** without progress. HOTM XP/h uses elapsed eligible mining-session time (including claims, travel and idle time) and pauses with the commission timer, so delayed bulk rewards cannot inflate rates and paused time does not drag the average down. Suspended/offline gaps are excluded. Rates warm up after **60 seconds of active time**, with optional **90-second exponential smoothing**.
- Avg. Commissions/h counts observed partial commission work, not just finished commissions. The optional commission ETA uses percentage gained over active time; it holds its estimate until progress changes, then counts down. Travel, luck and coarse tab updates affect accuracy.
- **Session stats persist.** Commission totals, Avg. Commissions/h and Avg. HOTM XP/h are saved to `config/ssha-hotm-addon.json` and restored on restart or update. Saves run every 10 seconds, so up to 10 seconds of activity can be lost on quit. Reset actions in the menu clear them.
- Separate gold, diamond, mithril, titanium, umber, tungsten, Glacite Jewel and Mithril Powder widgets. Material widgets/popups start disabled.
- Sack gains use a **1-second** reconciliation window (rather than 10 seconds) to reject nearby withdrawals/compaction. Inventory pickups are also tracked outside container screens. Opening a sack updates holdings immediately; opening does not count existing holdings as session gain.
- Sack Limit reads each item's server lore, including stacked/upgraded capacity. Raw, enchanted and product limits are separate; SSHA never assumes the base 20.2k limit. Open each relevant sack on each profile/session to establish known totals and limits. Abbreviated lore capacities are only as precise as the server display.
- **Sack overflow!** warnings default on for enabled trackers, fire once at/above known item capacity, and rearm below it. Reaching the limit is treated as overflow risk because the server normally caps stored counts there.
- Optional **Compact to …** reminder at a configurable raw-equivalent threshold, naming the target (e.g. **Compact to Enchanted Mithril**, **Compact to Enchanted Gold Block**).
- **Est. Profit/h** uses product equivalents/hour and Bazaar instant-sell prices. Session details show product-equivalent value and observed Supercraft output/value. Refined materials/handles are estimates, not completed forge outputs; no forge costs/time, taxes or realized sales are included. Known stored totals can be partial until all relevant sacks are opened.
- Mithril Powder counts actual SkyHanni deltas without multiplying Double Powder twice. Only explicit Goblin Raid/Raffle/Mithril Gourmand end-reward amounts and powder during 2x Powder enter the event subtotal; passive Better Together/Gone with the Wind gains remain normal mining powder. Original reward chat is reconciled with total deltas with a one-second delay and five-second matching window, including merged mining/reward totals. **Include Commission Powder** is off by default (Grinding → Mithril Powder); identified commission powder is excluded unless enabled. Powder itself has no coin value.
- HOTM reward messages update XP left and commissions left immediately after an initial `/hotm` capture, even if another mod hides chat. Refreshed menu lore reconciles rewards once, and repeated or partially stale lore cannot overwrite newer live values. Manual progress deliberately stays fixed until `/ssha auto`.
- **Silent /hotm reads.** Commission claims (reward chat, or closing the Commissions menu) and `/ssha auto` read `/hotm` without showing the menu: the addon hides the screen, reads the slots, and closes it. A read never starts while another GUI is open. At tier 5+ the XP is on page 2 of `/hotm`, so a silent read turns the page once and reads it; your own `/hotm` menu is never paged. A HOTM menu you open during a pending read is also hidden and closed, so avoid opening `/hotm` in the moment right after a claim.
- **Pickaxe Ability Reminder** is off by default (Mining → HOTM Widget). It shows a small green **Pickaxe Ability Ready** banner once when Hypixel reports the ability is available again (for example `Pickobulus is now available!` or `Mining Speed Boost is now available!`), on a cooldown → Available tab transition, or on an explicit reset message. Repeats within 5 seconds are suppressed. Cooldown readiness comes from the Pickaxe Ability tab widget, so enable that server widget to observe it. No guessed countdown generates a banner.
- **Update downloads.** `/ssha` opens the settings menu. Its About category shows the stable-release check, install, release notes, source and issue links inline; your installed version is in the menu title. The checker excludes pre-releases and accepts only the exact versioned SSHA JAR hosted on the official GitHub release, with its SHA-256 digest verified before scheduling replacement. The jar swap runs after Minecraft exits; it does not restart the game or launcher. When a download finishes, chat shows a clickable **Click here to restart your game!** message that closes Minecraft. The first login in each game session runs one quiet update check; later logins do not check again and only re-announce a pending update. Invalid release metadata makes the check fail instead of reporting up to date. Use Releases for manual downloads if the in-game check or install fails.

## Commands

| Command | Purpose |
| --- | --- |
| `/ssha` | About and settings (Mining / Grinding categories) |
| `/ssha gui` | Move/resize enabled SSHA widgets together |
| `/ssha status` | Tier, XP left, commission estimate, event XP |
| `/ssha hud true\|false` | Toggle HOTM/commission HUD |
| `/ssha set hotmxp <xp>` | Estimated base XP per commission (default 750) |
| `/ssha set progress <tier> <earnedXp>` | Manual current unlocked tier and XP earned within it |
| `/ssha auto` | Resume automatic capture and read `/hotm` silently now |
| `/ssha menu` | Diagnose last `/hotm` menu capture, no hover needed |
| `/ssha tooltip` | Diagnose last hovered `/hotm` tooltip |
| `/ssha clear-events` | Clear accumulated attributed event XP |

Open `/hotm` once to capture current tier/XP. Arabic/Roman tiers and abbreviated progress fractions are supported. Manual mode blocks automatic/live changes until `/ssha auto`. For example `/ssha set progress 6 12000` gives 138,000 XP remaining to tier 7 and ~184 commissions at 750 XP. Automatic capture of a *locked* Tier 6 item showing 12,000/100k means current tier 5 with 88,000 XP remaining.

Settings and saved stats live at `config/ssha-hotm-addon.json` for compatibility. Saves are written atomically; an unreadable config is moved to a `.corrupt-<time>` backup instead of being overwritten. Missing or untrusted sack totals and unavailable prices are never invented.

## Build and verification

Java 25: `./gradlew build` (Windows: `gradlew.bat build`).

- Installable client jar: `build/libs/ssha_1.6.0.jar`
- Release versioning: every published change bumps the version. Each fix is +0.0.1 (two fixes ship as +0.0.2), a major update with more than 5 reworks is +0.1.0, and a genuine major addition is +1.0.0.
- GitHub automatically prepares the source archive when a release is published.

Automated tests cover parsing, command dispatch and settings persistence (including saved session stats), rates/pause/resume, completion deduplication, pickaxe readiness, the HUD and ETA countdown, sack lore/capacities, reconciliation, event reward classification and renderer bounds. A build cannot prove live Hypixel packet behavior, Skyblocker mixin compatibility, the silent-read hiding, editor mouse interactions or appearance; these still need in-game verification. Never include personal Minecraft config, credentials, logs or caches in releases.

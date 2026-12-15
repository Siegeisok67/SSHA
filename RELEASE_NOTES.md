# SSHA 1.6.0 — Tracker, persistence, settings, and update fixes

- **HOTM tracking.** Non-selector tier rows no longer affect tier reads. Stale menu lore with higher remaining XP no longer rewinds progress or double-counts XP. `HOTM Exp` reward chat is recognized, and only reward chat while tracking is enabled in a mining area changes session rates. Commissions that return as `DONE` after a gap count once. Leaving the mining area or disabling rates now always suspends tracking and clears the menu baseline. Claimed silent menus that disappear are released and reported. Pickaxe readiness ignores stale `Available` rows until a cooldown row is seen, and malformed or overflowing cooldown values are rejected.
- **Grinding and powder.** Pending material gains commit before a tracker suspends. Powder chest drops, mining drops, pending chest rewards, and crafted counts persist across restarts and profile switches. `GEMSTONE_POWDER` is excluded from Bazaar valuation so it is not reported as missing. Pending powder flushes once before pause or reset, and older timestamps cannot move activity backward. HOTM session stats reset only on an actual profile switch, not on the first join. Colored chat rewards parse correctly, and reset buttons save immediately.
- **Settings and persistence.** Config writes are atomic and leave no temporary file. Corrupt or unreadable configs are moved to a backup; if that backup fails, autosave is blocked to protect the file. Loaded settings sanitize null nested configs, invalid tier/XP ranges, negative counters, non-finite work, duplicate commissions, positions, and saved tracker values.
- **Updates and menu.** Release checks fail on missing or invalid assets, download URLs, or SHA-256 digests instead of reporting up to date. Stale pending update state is cleared when a check starts or fails. The About install button is clickable only when an update can be installed, shows **Restart to Finish** after a verified download, and its hit boxes match the rendered buttons. Reset Hourly Average saves, and manual earned XP tolerates invalid stored progress. Mixin failure is now marked required.

## Release artifact

`build/libs/ssha_1.6.0.jar`. GitHub automatically prepares the source archive when a release is published.

SHA256 `ssha_1.6.0.jar`: `7eb7c5c412c4dacc0897cc929e15ed2cd0d469d2bc8b9b351646a0bdafe3e8bf`

Requires Minecraft 26.2, Java 25, Fabric Loader/API/Language Kotlin and compatible SkyHanni 9.0.0+.

## Limits

Not yet verified in Minecraft. The new parsing, menu release, save recovery, and update validation paths are covered by unit tests, but live Hypixel messages, menu timing, and in-game button behavior still need confirmation.

---

# SSHA 1.5.19 — Cole Profit Tracker and safer HOTM reads

- **Cole Profit Tracker.** Enable the separate widget in Grinding to count Refined Mineral and Glossy Gemstone sack additions during mining and estimate their session coin value at current Bazaar instant-sell prices. Missing prices are marked partial. It starts disabled and resets on profile change or by its Reset Session button. Mixed sack removals are not treated as mining drops.
- **Safer HOTM reads.** Defer automatic `/hotm` until the player has been still for half a second. If movement starts while an owned menu is open, close it immediately without paging. Otherwise keep the menu for at least 0.25 seconds, and close at 1 second even if XP is still missing; turning pages no longer extends that deadline.
- **Powder session correction.** Chest rewards already observed when leaving a mining area are retained instead of being discarded during the reconciliation delay.

## Release artifact

`build/libs/ssha_1.5.19.jar`. GitHub automatically prepares the source archive when a release is published.

SHA256 `ssha_1.5.19.jar`: `94965aca4646492bdf128b6f8acc04962a27142816ce8274c2c5ea1be07d6012`

Requires Minecraft 26.2, Java 25, Fabric Loader/API/Language Kotlin and compatible SkyHanni 9.0.0+.

## Limits

Not yet verified in Minecraft. Sack item IDs and the menu timing need confirmation against live Hypixel data. A page-2 read that takes longer than one second will report `XP left not captured` instead of waiting. Pausing while the player is moving can leave HUD progress temporarily stale.

---

# SSHA 1.5.18 — Faster HOTM read close, accurate read messages

- **Close reads that can't reach XP.** At tier 5+ the XP is on page 2. If the menu has no Next Page arrow, the silent read now closes at once instead of holding the menu for the 5-second timeout.
- **Honest read messages.** A read without XP left says `XP left not captured` and no longer presents a page-1 tier 5 as the final tier; the summary says `tier 5 or higher`.

## Release artifact

`build/libs/ssha_1.5.18.jar`. GitHub automatically prepares the source archive when a release is published.

SHA256 `ssha_1.5.18.jar`: `6812d9944d24619f075f1f18f8b6afd4c7e573a33187b8ff15e11592beefe5ad`

Requires Minecraft 26.2, Java 25, Fabric Loader/API/Language Kotlin and compatible SkyHanni 9.0.0+.

## Limits

Not yet verified in Minecraft. The cause of XP not being captured at tier 5+ is not confirmed; this release only stops the menu from being held and makes the message truthful.

---

# SSHA 1.5.17 — Keep HOTM read ownership for late menus

- **Claim late /hotm menus.** The server can deliver `/hotm` after the 5-second read timer expires. Read ownership now lasts 10 seconds after sending, and a menu arriving in that window gets a fresh read timer before it is closed.

## Release artifact

`build/libs/ssha_1.5.17.jar`. GitHub automatically prepares the source archive when a release is published.

SHA256 `ssha_1.5.17.jar`: `835113cc8c3b328ed609068d73a23231dc307bea0d6573469ee62b876f3c5b8d`

Requires Minecraft 26.2, Java 25, Fabric Loader/API/Language Kotlin and compatible SkyHanni 9.0.0+.

## Limits

The late-menu claim has passed automated tests but has not yet been verified in Minecraft.

---

# SSHA 1.5.16 — Close timed-out HOTM reads

- **Close owned HOTM menus after timeout.** Process the read result or timeout before expiring the request, so the timeout cannot clear ownership before the menu closes. Close both the local GUI and the server-side container.

## Release artifact

`build/libs/ssha_1.5.16.jar`. GitHub automatically prepares the source archive when a release is published.

SHA256 `ssha_1.5.16.jar`: `b752f4890c9b9d2a44ef257884a5597b18c8aced2f6a0e026a290e459bf4960c`

Requires Minecraft 26.2, Java 25, Fabric Loader/API/Language Kotlin and compatible SkyHanni 9.0.0+.

## Limits

The close-after-timeout behavior has not yet been verified in Minecraft. The Next Page arrow match is also still unconfirmed in-game.

---

# SSHA 1.5.15 — Close completed HOTM reads and reset page state

- **Close the visible HOTM screen after reading.** A completed read now closes the GUI as well as sending the container close packet.
- **Reset page-turn state between reads.** Each new `/ssha auto` starts from page 1, so later reads can turn to page 2 again.

## Release artifact

`build/libs/ssha_1.5.15.jar`. GitHub automatically prepares the source archive when a release is published.

SHA256 `ssha_1.5.15.jar`: `5647839bfbd6bc1dcdcfba4c78985528ea821b0da4ebcab422de76d623d7545f`

Requires Minecraft 26.2, Java 25, Fabric Loader/API/Language Kotlin and compatible SkyHanni 9.0.0+.

## Limits

The fixes passed automated tests but have not yet been verified in Minecraft. The Next Page arrow match also remains unconfirmed in-game.

---

# SSHA 1.5.13 — Page-two XP reads, tier floor fix

- **Silent reads reach page 2.** At tier 5 to 9 the XP is on page 2, so a silent read right-clicks the Next Page arrow once.
- **Read window restarts after the turn.** Page 2 gets its full wait instead of sharing the first window.
- **Page 1 can't lower your tier.** Page 1 only lists tiers 1 to 5, so a tier 5 read at tier 6 is ignored. Only an XP-bearing read can lower the stored tier.
- **HOTM 10 needs no page turn.** At max tier there is no next level, so a read finishes without turning.

## Release artifact

`build/libs/ssha_1.5.13.jar`. GitHub automatically prepares the source archive when a release is published.

SHA256 `ssha_1.5.13.jar`: `6d1a17c7b6f8cb0055f2b8d9ffc4fa9e6e1863694d3f03ba485f8990263c8661`

Requires Minecraft 26.2, Java 25, Fabric Loader/API/Language Kotlin and compatible SkyHanni 9.0.0+.

## Limits

The Next Page arrow is matched by its name or as a vanilla arrow item. Neither has been confirmed in-game, so if the page does not turn, that match is the first suspect. The tier shown with the HOTM menu open versus closed is not fully fixed.

---

# SSHA 1.5.9 — In-game Install Update button

- **Install Update is back in the About menu.** When a newer stable release is known, the header shows Install Update, Manually download and Show Changelog beside the version. Install Update runs the same verified download as the chat prompt, and Check for Updates stays below the version text.

## Release artifact

`build/libs/ssha_1.5.9.jar`. GitHub automatically prepares the source archive when a release is published.

SHA256 `ssha_1.5.9.jar`: `24d8184d480fb2d9d782205a96cc9209ec9927e58da40e272ff388dfb2216213`

Requires Minecraft 26.2, Java 25, Fabric Loader/API/Language Kotlin and compatible SkyHanni 9.0.0+.

## Limits

The new About button layout and the install flow still need in-game verification. The tier can still read differently with the HOTM menu open versus closed; not fixed in this release.

---

# SSHA 1.4.9 — Commission XP refresh, /ssha auto feedback

- **XP left refreshes after the last commission.** The refresh used to fire only while the commissions widget was still on screen, so finishing the last commission left XP left stale. It now also fires when the widget disappears inside the mining area.
- **`/ssha auto` reports its result.** A request made outside SkyBlock now waits for SkyBlock instead of being dropped, and the chat reply shows the tier and XP left, or what went wrong.

## Release artifact

`build/libs/ssha_1.4.9.jar`. GitHub automatically prepares the source archive when a release is published.

Requires Minecraft 26.2, Java 25, Fabric Loader/API/Language Kotlin and compatible SkyHanni 9.0.0+.

## Limits

The tier can still read differently with the HOTM menu open versus closed: page 1 and page 2 of a silent read can disagree. Not fixed in this release. In-game verification of the commission refresh and `/ssha auto` is pending.

---

# SSHA 1.4.8 — Tier anchor, sack freshness, silent-read repairs, About/Extra menu

- **Tier no longer flip-flops while browsing /hotm.** The summary item's level line is anchored to the unlocked `Tier N` / `HOTM N` selector rows (its XP is kept), so a display buff reading one high can't outrank row truth; hovers with no menu scan yet are ignored.
- **Stored follows the live sack API again.** Opened sack lore is authoritative for 5 minutes, then yields to SkyHanni's live amounts, so an old open can never shadow current contents forever. `/ssha sacks` now shows raw, enchanted and product api+lore components per material.
- **Silent reads actually turn the page.** A read that misses its claim gets the same right-click Next Page turn and close on the visible menu (only within 10s of our own `/hotm`, never yours), expired claims are dropped instead of jamming future reads, and empty menus wait for contents.
- **About/Extra menu rework.** About holds the big version header, Release Notes and Feedback; Source Code moved to a new Extra section. Manually download and Changelog appear beside the new version only when an update exists, with Check for Updates below the text. Checks never auto-install; installs go through the chat prompt.

## Release artifact

`build/libs/ssha_1.4.8.jar`. GitHub automatically prepares the source archive when a release is published.

Requires Minecraft 26.2, Java 25, Fabric Loader/API/Language Kotlin and compatible SkyHanni 9.0.0+.

## Limits

In-game verification still pending: tier stability while browsing, the page-2 turn on a real Hypixel menu, header layout, and sack numbers against live packets. Skyblocker mixin compatibility is untested here.

---

# SSHA 1.4.7 — SkyHanni-style updates, login notices, SSHA chat sender

- **Update section like SkyHanni's About page.** The About category shows an Update Status row (red installed `➔` green latest once checked), plus Check & Install Update, Show Changelog and Manually download buttons.
- **Login update notices.** The first login per session quietly checks for a newer stable release and only speaks up when one is found, with a click-to-install prompt. Logins never install without being asked; later logins re-announce a known pending update without another network check.
- **SSHA chat sender.** All SSHA messages now arrive under a purple-gradient SSHA tag instead of SkyHanni's gold sender.

## Release artifact

`build/libs/ssha_1.4.7.jar`. GitHub automatically prepares the source archive when a release is published.

Requires Minecraft 26.2, Java 25, Fabric Loader/API/Language Kotlin and compatible SkyHanni 9.0.0+.

## Limits

The new About rows, the login check, click-to-install from chat, and the gradient tag still need in-game verification. While the Blue Goblin Egg buff is active the displayed tier can read one high, because menu text carries no color codes. Live Hypixel packets and Skyblocker mixin compatibility are untested here.

---

# SSHA 1.4.4 — Stored prefers opened sacks, XP left survives tier disagreements

- **Stored (known) follows opened sacks again.** Freshly opened sack lore is server ground truth and wins over SkyHanni's cached sack API value, which could hold a stale amount from login. The API still covers wiped or never-opened sacks. Opening a sack also pushes Stored immediately, even outside mining areas.
- **XP left no longer reverts to the capture prompt.** A tier-only page disagreeing with the known tier (display buffs, layout differences between page 1 and page 2) adopts the tier but keeps the captured XP; XP is only overwritten by reads that actually carry XP. The prompt now reads **Open /hotm or use '/ssha auto' to capture XP**.
- **New `/ssha sacks` diagnostics** print profile, sack storage status, area, and per-material API status, lore, stored and session values for copy-paste reports.

## Release artifact

`build/libs/ssha_1.4.4.jar`. GitHub automatically prepares the source archive when a release is published.

Requires Minecraft 26.2, Java 25, Fabric Loader/API/Language Kotlin and compatible SkyHanni 9.0.0+.

## Limits

The silent-read hiding, the right-click page turn, quit-time persistence, HUD appearance and sack numbers still need in-game verification. While the Blue Goblin Egg buff is active the displayed tier can read one high, because menu text carries no color codes. Live Hypixel packets and Skyblocker mixin compatibility are untested here.

---

# SSHA 1.4.2 — HOTM tier read from the core item, per-profile grinding totals

- **HOTM tier past 6 fixed.** The tier now comes from the Heart of the Mountain item's `Level N/10` lore line, the same source SkyHanni uses, instead of tier-row names. Silent `/hotm` reads finish on page 1 at tier 4 or below with no click; at tier 5+ they right-click Next Page only when the XP line is still missing. `/ssha auto` stays nearly invisible via the existing menu-hiding mixin.
- **One-step updates.** About → Check & Install Update downloads and verifies a newer stable release in one action; a small HUD banner shows checking / failed / up-to-date status.
- **Per-profile grinding totals.** Grinding and mithril powder trackers are saved per SkyBlock profile, restored on profile switch, and persisted before every settings save plus on game quit. A new Reset All Saved Tracker Data button clears every profile's saved totals.
- **Sack counts prefer live data.** SkyHanni's live sack amounts now take priority over menu-lore deltas, which drifted between sack opens.
- **Commission claims refresh faster.** Collecting a commission (tab list shrinks) triggers a silent `/hotm` re-read so commissions-left catches up.

## Release artifact

`build/libs/ssha_1.4.2.jar`. GitHub automatically prepares the source archive when a release is published.

Requires Minecraft 26.2, Java 25, Fabric Loader/API/Language Kotlin and compatible SkyHanni 9.0.0+.

## Limits

The silent-read hiding, the right-click page turn, quit-time persistence, HUD appearance and sack numbers still need in-game verification. While the Blue Goblin Egg buff is active the displayed tier can read one high, because menu text carries no color codes. Live Hypixel packets and Skyblocker mixin compatibility are untested here.

---

# SSHA 1.4.1 — About in settings, saved session stats, silent /hotm reads

- **About in settings.** The About category shows the stable-release check, install, release notes, source and issue links directly, with no extra page.
- **Silent /hotm reads.** Commission claims, reward chat and `/ssha auto` read `/hotm` without showing the menu, then close it. At tier 5+ the XP is on page 2, so a silent read now turns the page to get it; this restores XP and commissions-left updates after a claim. A HOTM menu you open during a pending read is also hidden.
- **Session stats persist.** Commission totals, Avg. Commissions/h and Avg. HOTM XP/h are saved and restored across restarts and updates. Saves run every 10 seconds, so up to 10 seconds of activity can be lost on quit.
- **Pickaxe Ability Reminder** fires on Hypixel readiness messages (for example `Pickobulus is now available!`), not only after you use an ability. Repeats within 5 seconds are suppressed.
- **Avg. HOTM XP/h** no longer drops while the commission timer is paused.
- **Finished commissions** stay listed as a green **Completed!** row instead of disappearing.
- **Compact, more transparent widgets.** The commission ETA holds its estimate until progress changes, then counts down.
- **Faster updates.** The `/hotm` refresh throttle is 3 seconds (was 10), and commission and reward refreshes fire within 0.5 seconds.
- A completed update download shows a clickable **Click here to restart your game!** message that closes Minecraft.

## Release artifact

`build/libs/ssha_1.4.1.jar`. GitHub automatically prepares the source archive when a release is published.

Requires Minecraft 26.2, Java 25, Fabric Loader/API/Language Kotlin and compatible SkyHanni 9.0.0+.

## Limits

Silent-read hiding, quit-time persistence, pickaxe readiness message matching, HUD appearance, the page-2 turn on a real Hypixel menu and the About buttons still need in-game verification. Live Hypixel packets and Skyblocker mixin compatibility are untested here.

---

# SSHA 1.3.2 — Auto /hotm refresh, pickaxe ready banner, named compact popups

- Default-off **Pickaxe Ability Ready Banner** shows a small green **Pickaxe Ability Ready** banner once when the ability becomes available, on an availability/ready message (e.g. `Mining Speed Boost is now available!`) or on an explicit reset message. Not a countdown; does not announce from an estimated timer alone.
- **Auto /hotm read**: after a commission reward chat line or when the Commissions menu closes, SSHA quietly opens and reads `/hotm` and closes its own menu, so HOTM XP and commissions left stay current without a manual `/hotm`. It never opens while another GUI is open and never sends while one is open.
- `/ssha auto` now resumes automatic capture and reads `/hotm` immediately.
- **Compact popups** now name the target for each material: **Enchanted Gold Block**, **Enchanted Diamond Block**, **Enchanted Mithril**, **Enchanted Titanium**, **Enchanted Umber**, **Enchanted Tungsten**. Jewels say **Forge Bejewled Handles**.
- Commission claims still trigger a silent `/hotm` read. Live reward chat still updates XP left and commissions left immediately after the initial `/hotm` capture, even if another mod hides chat. Refreshed menu lore is reconciled once; stale repeats cannot overwrite newer live values. Manual progress stays fixed until `/ssha auto`.
- About checks only stable GitHub releases on demand and offers a verified install action. The replacement is scheduled for game exit; the launcher/game must be started manually afterward.
- Do not label ordinary powder during Better Together/Gone with the Wind as event powder.
- Match explicit Goblin Raid, Raffle and Mithril Gourmand end rewards, and track mining powder during 2x Powder without doubling actual deltas.
- Default-off Include Commission Powder setting in Grinding → Mithril Powder. Identified commission reward amounts are excluded from session powder/rates unless enabled.
- HOTM XP/h measures actual received XP over eligible mining-session time including claims, travel and idle time. It no longer guesses XP from partial commissions or divides bulk claims by the shorter commission-progress timer. Time outside mining/disconnected is excluded; warmup is 60 seconds.
- Report only server-confirmed pickaxe readiness; watching an estimated timer do not generate the banner.
- Do not announce readiness automatically if the tab widget does not expose the ready state and no matching chat message is seen; the banner only triggers on the accepted chat or tab-row transitions.

## Release artifact

`build/libs/ssha_1.3.2.jar`. GitHub automatically prepares the source archive when a release is published.

Requires Minecraft 26.2, Java 25, Fabric Loader/API/Language Kotlin and compatible SkyHanni 9.0.0+.

## Limits

Live Hypixel packets, original reward formatting and notifications still require in-game verification. The Pickaxe Ability Ready banner relies on the real readiness/reset chat message (e.g. `Mining Speed Boost is now available!`) or the tab widget's ready transition when that state is exposed; if the actual ready message differs from what SSHA accepts, it will not trigger. The banner appears briefly over the HUD while the HUD is enabled. Compact popup text uses the current in-game enchant names. Initial /hotm capture is still needed; manual progress stays fixed until /ssha auto.

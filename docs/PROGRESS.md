# 0.1.0 rehearsal

Implemented a practice loop in absolute_lab, Axiom metadata and chat trigger, seven display orbit, simulated rising blocks, four Energy controls, one seal, multiplayer score tracking and repeatable cleanup. The early slice combines tasks from several roadmap milestones. No roadmap version is certified complete.

Java 21 compilation with Paper 1.21.11 build 133 libraries. Deterministic MechanicsTest covers gating, timing, guard, cooldown, seal multiplier, clear, geometry and fresh state. Run checkMechanics with Gradle. Reference docs https://docs.papermc.io/paper/dev/project-setup/ and https://docs.papermc.io/paper/dev/display-entities/

Pending client verification, particularly seal targeting, PvP interception, display smoothing, pack appearance, inventory handling, forced shutdown and reconnect. Verify the steps in REHEARSAL.md with two clients. No Claude review or automated review workflow has run.

Known limits include horizontal lanes through walls, flat ground assumptions, simulated damage only, generic vanilla sounds, no custom held blade, no forced ascension, no pack delivery, no persistent recovery or authenticated production binding. Remaining authorities, combinations, End progression, arena, curse, rewards, soundtrack and performance work remain open. Keep production disabled.

## 0.2.0 rehearsal

Added a Gravity practice toggle with independent cooldowns, ground-targeted pull, reverse launch, delayed singularity and directional arrow barrier. The awakening now lights seven glyphs in sequence and eases the blades outward. No permanent changes to the world. Both authorities are unlocked immediately for rehearsal. Production phase gating, gravity pillar and airborne debris mechanics remain pending.

JDK 21 / Gradle 8.14.3 offline clean build passed against Paper 1.21.11 build 133 libraries. Added tests of guard angle, force bounds, cooldown independence and expiry. Paper remapped and discovered Absolute 0.2.0 on localhost. Initial boot reached the Minecraft EULA gate before enablement. No client or multiplayer results yet.

### Local Paper smoke test • 26 December 2026

Commit 195e1bd, Paper 1.21.11 build 133, Java 21, localhost only, world absolute_lab. JAR SHA256 fb14f8cd676042cabf41acd17b843bd71c2bf3940b92fda90409c31486d2d3e0.

After EULA acceptance the server enabled Absolute twice and disabled it on stop. On each run the console returned "Practice idle. Production disabled.", "Practice stopped.", then idle again for status, rehearsal reset and status. This validates idle reset only. No connected clients.

Commands sent during the second startup failed inside Minecraft command dispatch with a null level, including vanilla list. Waiting for the world to be ready and then issuing the commands succeeded. Explicit flat generator layers resolved the initial generator warning. The environment could not resolve api.minecraftservices.com for the Yggdrasil key and Paper version checks failed. Online mode remained enabled. Next verify authenticated clients, cast and reset mid-combat, and inspect the pack and animation.

## 0.3.0 • Matter rehearsal

Press F to cycle three authorities. Disassemble raises a bounded nine-piece display formation, Arsenal fires it, Bastion absorbs eligible boss hits and Recall returns pieces. No terrain writes. Bastion approximates incoming arrows by shooter position at impact. Movement through the wall remains possible.

Gradle clean build passed including formation prerequisites, resource expiry, three-hit capacity, volley timing and recall. Paper 1.21.11 build 133 enabled the JAR, responded to status/reset/status and disabled cleanly. External Yggdrasil key and version checks still failed. Multiplayer, model rendering and active cast cleanup remain unverified. Independent review pending. Next verify formation behaviour through two clients and prototype Space.

## 0.4.0 • Space rehearsal

Four schools accessible with F. Spatial Step and Exchange use actual teleports restricted to supported level floors. Reality Severance reuses simulated lane scoring. Folded Horizon routes one Energy Lance via a pair of particle gates. Step can cross walls. Exchange attempts to restore the fighter if the boss teleport fails. Other plugins may veto a rollback. Use an isolated lab only.

Gradle clean build and deterministic tests passed for supported floor, invalid height, dangerous floor, feet and head clearance, off-axis gate misses and cooldowns. Paper 1.21.11 build 133 enabled, answered status/reset/status while idle and shut down normally. External Yggdrasil key and version checks failed. Live teleport cancellation, display timing, movement and two-player gameplay still need testing. No Claude review recorded.

## 0.5.0 • Time rehearsal

Temporal Suspension, Personal Rewind, Echoes of Time and Temporal Acceleration bring practice to five authorities. Up to 26 samples per rehearsal contain only location and simulated HP. An echo uses a recent lane or pulse. Projectiles keep vanilla collision rules. No production lock or world rewind.

Clean Gradle build passed with Paper 133 libraries. Tests cover the history window and capacity, rejection of unsafe frames, freeze timings, school cooldowns, capped healing, retained pillar progress and refusal to revive after a clear. Localhost Paper enabled the plugin, returned idle/reset/idle and disabled cleanly. Authentication key and version lookups failed. No player clients or Claude review verified. Pending two-client checks include active reset, arrow release, interrupted teleport and speed modifier removal.

## 0.6.0 • Null Realm rehearsal

Manual realm creation and entry, central island, four satellite islands and bridges. Rift offers one crossing per cast, Exile uses a timed goal on the eastern island, Fracture scores alternating lanes and Sanctuary absorbs three attacks. These are rehearsal variants. Sanctuary has hit charges instead of separately destructible objects. No automatic production transition, cinematic eclipse or transactional player recovery.

Gradle build and tests passed for connected island paths, gap, goal, lanes and cooldowns. On isolated Paper 1.21.11 build 133, /absolute realm create reported six valid landing points. After a clean stop and restart the plugin reported Realm restore true, then verified six landing points again. Status remained idle with production disabled. Both shutdowns completed. External authentication and version fetches failed. No connected client, live transfer, player reconnect, void rescue, visual or independent review results.

## 0.7.0 • Absolute Zero rehearsal

Added direct hotbar selection, one Energy and Gravity combination, Causality counters, a Step shortcut and a 60-second finale. The vessel needs nine empty slots. The wave deals simulated damage only. Slot 9 cues a warning while the wave follows a fixed schedule.

Gradle build passed, including timer boundaries, repeated lethal hits, damage storage and shelter geometry. Isolated Paper enabled 0.7.0, restored the realm, rejected the finale while idle and shut down cleanly after reset. Authentication key and version fetches failed. No connected client tests of input, item cleanup, multiplayer timing or visuals. Production disabled.

## 0.8.0 • Combination rehearsal

Added Reality Severance, Astral Rupture and Paradox alongside the fixed-spoke Event Horizon preview. Shared 25-second cooldown, three-second input window and no recursive combo recording. Awakening lights converge and the halo changes colour by slot. These previews use simulated scores and omit stability costs.

- Simulation — JDK 21, Gradle 8.14.3 offline clean build passed. Checked both orders, invalid pairs, cancellation, expiry, missing memory and shared cooldown.
- Server — Paper 1.21.11 build 133 loaded 0.8.0, reported production disabled, verified six realm landing points and accepted reset and stop. External auth key and version fetches failed.
- Client — no connected players. Input, particle readability, hit registration and cleanup still need in-game checks.
- Independent review — no new review verified.

## 0.9.0 • Stability rehearsal

Seven pairs now include Celestial Collapse, World Fracture and Temporal Displacement. Particle previews use a fixed landing point and simulated seam. Stability costs, recovery and warnings are provisional. No production activation.

- Simulation — clean JDK 21 Gradle build passed, including seven recipes in either order, recovery, floor, skill costs, strike timing and zone geometry.
- Server — isolated Paper 1.21.11 build 133 restored the realm, verified six landing points, reported production disabled, accepted reset and shut down cleanly. External authentication key and version fetches failed.
- Client — no connected player tests of targeting, visuals or score overlap.
- Independent review — none verified.

## 0.10.0 • Ten combination previews

Perfect Reconstruction reuses the most recent simulated seam or creates a practice path. Forgotten Monument shields fighters from simulated hits. Prison of Infinity uses local gravity and two breakable particle exits. Real terrain restoration and a separate pocket prison remain outside this preview.

- Simulation — JDK 21 clean Gradle build passed. Tested ten recipes in both orders, shelter geometry, active windows, independent exits, hit spacing, opened lanes, expiry and fresh state.
- Server — isolated Paper 1.21.11 build 133 enabled the plugin, restored the realm, verified six landing points, accepted idle reset and shut down cleanly. External authentication key and version fetches failed.
- Client — multiplayer targeting, movement, visuals and mid-cast reset remain unverified.
- Independent review — none verified.

## 0.11.0 • Axiom asset preview

Seven item states, eight original procedural texture tiles, two counter-rotating rings and an awakening title. The optional pack uses the existing shard-pack flag. The orbital displays retain their shared shard geometry. Rehearsal version numbers follow development iterations, separate from the 13 roadmap milestones in section 38.

- Simulation — clean Gradle build and seven state timing tests passed. Checked generated model references, geometry bounds and texture files. The preview is an orthographic illustration from the source cuboids.
- Server — Paper 1.21.11 build 133 restored the realm, reported production disabled, accepted idle reset and stopped cleanly. External auth key and version requests failed.
- Client — pack loading, both hands, display alignment and visual timing remain unverified.
- Independent review — none verified.

## 0.12.0 • Seven pillar circuit

Seven sequential display objectives replace the single seal in rehearsal. The Energy conduit retains the three-hit vulnerability rule. Each completed objective increases future skill cooldowns for its school by half. Causality adapts to solo or group play. No permanent terrain edits or production activation.

- Simulation — clean Java 21 Gradle build passed. Covered seven objectives, ranged and sneak requirements, timeouts, distinct participants, solo completion, cooldown changes, duplicate completion and new-run state.
- Server — Paper 1.21.11 build 133 enabled 0.12.0, restored the realm, verified six landing points, accepted idle reset and stopped cleanly. External authentication key and version fetches failed.
- Client — arrow paths, visibility, multiplayer timing and cleanup during active combat still need connected players.
- Independent review — none verified.

## 0.13.0 • Phased rehearsal

Optional health gates preserve prior unlocks after healing. Standard practice stays unrestricted. World Fracture and Celestial Collapse use bounded, nonpersistent rotating displays and client-only crack overlays. No server terrain edits, automatic realm migration or persistent recovery journal.

- Simulation — clean JDK 21 Gradle build passed. Tested six thresholds, healing, locked casts, fresh state, finale override and 24 fragment trajectories through return.
- Server — Paper 1.21.11 build 133 enabled the plugin, restored the realm, checked six landing points, showed usage for the player-only phases command from console, accepted idle reset and stopped cleanly. External authentication key and version fetches failed.
- Client — no connected players. Visual alignment, in-combat transitions and mid-effect cleanup remain unverified.
- Independent review — none verified.

## 0.14.0 • Journey rehearsal

Optional journey mode pauses at Phase VI, checks the party, writes return records and attempts a group transfer. Failure stops rehearsal and attempts rollback. Active attack state is cleared. Five island shelters, a particle eclipse and refusal title are included. No production activation.

- Simulation — clean Gradle JDK 21 build passed. Verified saved return record reopening and deletion, 49 distinct pads, capacity rejection and a path of at most 26 orthogonal steps to a shelter centre from every generated island tile.
- Server — Paper 1.21.11 build 133 restored the realm, verified six standard landing points, showed player-only usage from console and stopped cleanly. External authentication key and version checks failed.
- Client — no live party transfers, cancelled teleports, disconnects, reconnects, blocked returns or visuals verified. No full encounter crash recovery.
- Independent review — none verified.

## 0.15.0 • Outcome Rejected

Three seconds of refusal precede the 60-second survival timer. Added two heartbeat cues, a seven-shard return, convergence above the vessel, and four optional original Vorbis effects. Custom sounds are off by default. No music added.

- Simulation — clean JDK 21 Gradle build passed. Checked refusal cast lock, beat count, fragment return and full countdown boundaries. All four packed Ogg files decoded with peaks below full scale.
- Server — Paper 1.21.11 build 133 enabled 0.15.0, restored the realm, rejected idle finale, verified six landing points and stopped cleanly. External authentication key and version checks failed.
- Client — resource pack loading, in-game mix, shard alignment, reset during playback and live combat remain unverified.
- Independent review — none verified.

## 0.16.0 • Revised finale audio and aftermath

Six original effects synthesized at 44.1 kHz. Separate heartbeats, inharmonic impacts, filtered noise and early reflections replace the earlier repeated thumps. The eight-second aftermath previews the broken relic, title and cosmetic hearts. No real health penalty or persistent lock.

- Simulation — JDK 21 clean build passed. Seven pillar events, one relic landing, ending completion and fresh state checked. All six packed Vorbis cues decoded. The impact's measured energy below 100 Hz fell from 93.4% to 30.0%.
- Server — isolated Paper 1.21.11 build 133 enabled the plugin, restored the realm and accepted idle reset. External auth key and version fetches failed.
- Client — audio quality, spatial alignment, in-game playback and mid-scene reset remain unverified. Standalone previews use the decoded resource pack effects.
- Independent review — none verified.

## 0.17.0 • Profiling and release tracking

Added /absolute profile, profile clear and profile bench. See ROADMAP.md and PERFORMANCE.md for scope and results. Milestone 11 is in progress. All 13 milestones still require sign-off.

- Simulation — clean Gradle build passed on Java 21. Tested rolling window, percentile rank, rate calculation, peak expiry and reset.
- Server — Paper 1.21.11 build 133 completed all three stages. Confirmed no valid benchmark displays remained. Clearing samples and manually cancelling another run worked. Production remained disabled. External auth key and version requests failed.
- Client — no players connected. Multiplayer and client profiling remain open.
- Independent review — none verified.

## 0.18.0 • Group scaling and connected tests

Boss HP freezes at tick 400 using enrolled fighters. Thresholds and rewind caps scale with that maximum. Living non-spectators may join late before the finale, subject to journey registration and the 48-fighter cap. Production disabled.

- Simulation — clean Gradle build passed with roster sizes 0–48, frozen scaling, healing limits and each percentage boundary.
- Server — isolated Paper build 133, localhost only, disposable flat world and synthetic account names. First elevated fixture failed and players fell. Retested on flat ground. The server stopped cleanly. External auth key and version requests failed. See PERFORMANCE.md for spikes.
- Automated clients — eight Mineflayer connections. Unauthorised start rejected. Six initial fighters locked 920 HP, a seventh joined and disconnected, and a hit reduced health to 910 without changing the maximum. Reset restored an empty hotbar and original slot. A separate six-fighter journey reached Phase VI by melee, moved all seven participants, rejected a second finale trigger, and returned everyone after an accelerated finale. No pending return files remained. Boss disconnect during another awakening returned the lab to idle with no item or block displays detected in the lab.
- Human clients and independent review — none. Visuals, authenticated identity, full-duration combat and human balance remain open.

## 0.19.0 — Staged Null Realm crossing

At 25% health, the journey preloads destination chunks and saves immutable return records off the server thread. Once all saves succeed, one participant crosses per tick, with the boss last. The plugin checks arrivals and can undo a partial transfer.

- Clean Gradle build passed, including snapshot, save/delete/replacement ordering, I/O failure and cleanup checks.
- Isolated Paper 1.21.11 build 133 ran with eight automated Mineflayer clients. Six fighters and the boss crossed while a bystander stayed behind. The server averaged 20 TPS across 236 ticks. The maximum tick dropped from 177.403 to 20.836 ms across runs, while p95 rose from 2.920 to 5.377 ms. See PERFORMANCE.md for limitations.
- Reset after four of seven participants crossed returned all four. The boss regained slot 5 and an empty hotbar.
- All eight crossed in a separate run. One left with /absolute leave and the others reset. Everyone returned to their lab coordinates with no pending return files. Only awakening was accelerated for these tests. Profiling ran at normal speed.
- External authentication and version checks failed. The server was stopped after testing. Human play, visuals, independent review, activation spikes and full crash recovery remain open.

## 0.20.0 — Awakening and cover

- Staggered the seven pillar pairs over ticks 386 through 398. Combat still starts on tick 400. Added slow awakening logging and block collision checks for straight lanes, including a separate check to each target. A blocked incoming Lance cancels its gate follow-up. Radial Pulse is unchanged.
- Simulation — Java 21 Gradle clean build passed, including pillar scheduling and clipped lane boundaries.
- Server — isolated Paper 1.21.11 build 133 on loopback. Two normal-speed awakening windows averaged about 20 TPS. Server spikes remain above 50 ms. See PERFORMANCE.md. External authentication key and version requests failed.
- Automated clients — eight Mineflayer clients, including a synthetic vessel. Initial horizontal swings at a nearby fighter gave no confirmed damage. Looking up to click air triggered Lance. With the same horizontal facing, four shots tested side cover, an open lane, a full wall and an open lane again. Action bars showed +6 on all four for the near fighter and only the two open shots for the distant fighter. Awakening was accelerated in this collision test. Reset emptied the hotbar.
- Human play, visuals, gate interruption and independent review remain unverified. Production stays disabled.

## 0.21.0 — Direct attacks and Folded Horizon

- Input — Paper pre-attack and main-hand player interaction events handle direct clicks on enrolled fighters. Duplicate inputs of the same button in one combat tick are ignored. Damage callbacks no longer initiate a second cast.
- Geometry — intersect the beam with the visible ellipse in the gate plane. Keep fractional travel distance. Cancel the outgoing segment if the incoming shot is obstructed at impact or the exit beam origin becomes occupied during the warning.
- Simulation — clean Gradle build passed on Java 21. Tests cover both directions, oblique and parallel rays, range, height and the rim.
- Server — isolated loopback Paper 1.21.11 build 133, synthetic identities, external key and version fetch failures. Awakening and waits between gate tests were accelerated. Combat checks ran at normal speed.
- Automated clients — four Mineflayer connections. A direct attack two blocks away scored 6, then right-click scored 5, with the target still at 20 health. Clear redirection scored 6 on the offset fighter only. A block placed during wind-up before entry or at the exit prevented redirection in separate runs. A second rehearsal missed the ring by two blocks, scored straight ahead, then redirected through the same gate before expiry. Both resets left the hotbar empty.
- Human clients, independent review, protection plugin compatibility and client visuals remain open. No production activation.

## 0.22.0 — Recovery after interruption

- The vessel's selected slot is recorded with player data before issuing Axiom. Rejoining strips plugin-tagged blades and restores a valid recorded slot. Normal cleanup removes the marker. No inventory copies are restored.
- Manual realm entry and Phase VI now save the lab world ID and block with the player. Phase VI also retains its separate return files. The player checkpoint covers a saved realm position if the file has already been cleared.
- Simulation — Java 21 clean Gradle build passed, including hotbar bounds, return-file reopen and queued write tests.
- Server — isolated Paper 1.21.11 build 133 on loopback with synthetic identities. Forced process termination after save-all flush in manual realm practice, then restarted the same server. External authentication key and version checks failed.
- Automated client — the vessel started on slot 6 and switched to slot 3 with all nine controls present. After restart, login returned the vessel to lab (6.5, -59, 8.5) with slot 6 selected, empty hotbar, seven diamonds intact in the main inventory and idle practice. A disconnect during another awakening restored slot 8 with the same items intact.
- Multiplayer — three automated fighters reached Phase VI by melee. All four clients crossed. The vessel disconnected and all three fighters returned to their individual lab positions. The vessel rejoined at the original lab block with slot 5, empty hotbar and seven diamonds intact. No return files remained. Awakening was accelerated.
- Open checks — termination during a write, rejected return teleports, human clients, independent review and production recovery. The saved restart test covers a completed player save only.

## 0.23.0 — Interrupted saves and rejected teleports

- The return path verifies the destination within half a block. Failed returns retain the checkpoint, prevent re-entry and permit an explicit /absolute realm exit retry from the lab or realm. Shutdown waits up to two seconds for queued writes.
- Simulation — Java 21 clean Gradle build passed. Tests cover cleanup of incomplete files, preservation of a committed record and an unrelated file, repeated cleanup and writer shutdown.
- Interruption — a separate JVM repeatedly ran the compiled Journey.save method in a disposable folder. Stopped it after a temporary file appeared, then terminated it before publication. A new JVM removed one unfinished file and read the previous committed position successfully.
- Isolated Paper 1.21.11 build 133 — a separate test-only listener rejected the third arrival, cancelled one return and redirected the other into the lab. It is excluded from the release. External authentication key and version requests failed. See PERFORMANCE.md for the accelerated awakening spike.
- Automated clients — four synthetic loopback players. The boss returned to slot 5 with empty hotbar. Both failed returns retained files and refused enrolment until retry. Each fighter used /absolute realm exit. All four positions matched their starting blocks and the returns folder was empty.
- Remaining checks — authenticated multiplayer, a whole-server interruption during party transfer, human testing and independent review. Production disabled.

## 0.24.0 — Awakening timing and movement

- Prepare the crying obsidian state once during plugin enable. Create one rising display every four ticks from 113 through 137. Lift the stones in sequence after the tick 140 cue and settle them in reverse order. Shards accelerate from rest and decelerate into combat. Combat still starts on tick 400.
- Simulation — clean Java 21 Gradle build passed all 20 check groups. Added preparation order, height, displacement, landing and combat orbit checks.
- Server — three normal-speed runs with separate Paper 1.21.11 build 133 processes on loopback. Initial measurement reproduced a 206.139 ms update at tick 140. Staging alone moved it to tick 113. With the prepared state the maximum scheduled update was 23.757 ms across 455 ticks. See PERFORMANCE.md for startup cost and limits. External authentication and version checks failed.
- Automated clients — four synthetic clients. Combat began with three fighters at 800 HP. During a second awakening, a fighter and then the vessel disconnected with four stone displays and seven shard displays assembled. Server queries found neither type afterward. Practice returned to idle and the server stopped.
- Human playback, frame timing and independent review are pending. Production remains disabled.

## 0.25.0 — Vessel ascension

- The vessel rises four blocks from tick 140 to 200, holds for six ticks and descends by tick 260. Seven colour-coded trails spiral from the floor glyphs as the halo forms. The plugin checks the floor and overhead space, preserves camera direction on each lift step and does not change gravity or grant flight.
- Simulation — Java 21 clean Gradle build passed all 21 check groups, including bounds, speed, monotonic ascent and descent, and trail radius.
- Isolated server — Paper 1.21.11 build 133 on loopback. Four synthetic clients at normal speed. The server recorded a maximum tick of 50.960 ms. See PERFORMANCE.md. External authentication and version requests failed.
- Automated clients — the first vessel rose from Y -59 to -55 and returned to -59 with 20 HP. A low ceiling kept the vessel at -59. Reset at the peak returned the vessel to the starting block with full health. All three resets restored slot 5 and left no practice controls in the hotbar.
- Additional interruption tests — placing a block overhead at Y -54 when the vessel reached -57 returned it to -59 with 20 HP. Disconnecting at -57 and reconnecting restored the starting position, full health, slot 5 and empty hotbar. Practice was idle.
- Open checks — human camera comfort and visibility, latency, flight checks on other servers, rejected landings, a missing floor and independent review. Production remains disabled.

## 0.26.0 — The Absolute Form

- Seven crown points, two pauldrons, two splinters and one chest seal use item displays above existing gear. Eight custom models cover intact and fractured states. Twin halo rings reflect the selected authority and boss health. The ornaments collapse during Absolute Zero.
- Simulation — Java 21 clean Gradle build passed all 22 check groups. New checks cover assembly timing, crown height, aura bounds and collapse. Parsed pack JSON and verified all eight new item definitions, model bounds and texture references.
- Server — isolated Paper 1.21.11 build 133, loopback synthetic identities. Confirmed intact and fractured item keys on the server. External authentication and version requests failed.
- Automated clients — four Mineflayer clients. An observer tracked 13 item displays mid-assembly, 19 in combat, seven after collapse and zero after reset. The vessel cycled through all seven powers. After a move and turn, the server counted seven item displays within 0.55 blocks of the crown centre. An iron chestplate stayed equipped through cleanup. Finale timing was accelerated.
- Journey — all four clients crossed into the Null Realm. The server and observer each counted 19 item displays after transfer. Disconnecting the boss returned the three fighters to the lab and a realm query found no remaining item displays.
- The model sheet is a geometry preview. Human client rendering, camera clearance, visual alignment with armour and independent review are unverified. Production remains disabled.

## 0.27.0 — Seven authority effects

- Each authority has a distinct 12-tick particle animation and a short original procedural sound. A single visual is active at a time. The sound interval limits overlapping cues. Custom effects are opt-in with vanilla fallbacks. The existing six finale recordings are unchanged.
- Simulation — Java 21 clean Gradle build passed all 23 check groups. Checked cast mapping and particle bounds. All 13 packed Vorbis files decoded, matched the included sources and had measured peaks below full scale.
- Server — isolated Paper 1.21.11 build 133, synthetic identities and loopback only. External authentication key and version requests failed. Awakening was accelerated. Cast timing was normal.
- Automated clients — seven powers cast in the Null Realm. Verified 21 sound packets, one per authority to each of the vessel and two enrolled fighters. The bystander received none of those cues. A second Lance on cooldown produced no additional cue.
- Human listening, in-game rendering, remote latency and independent review remain open. Production remains disabled.

## 0.28.0 — Null Realm crossing

- Four broken arches and a layered eclipse assemble one display per tick during realm combat. Added rising particles, a rotating corona, inward seam trails and an expanding arrival wave. Two new original effects use the existing procedural sound workflow.
- Simulation — Java 21 clean Gradle build passed 24 check groups. Checked the bounds of the ruin pieces against all walkable island and bridge cells, plus existing checks for pad placement and shelter reachability. Both new Vorbis assets decoded from the packaged ZIP.
- Isolated server — Paper 1.21.11 build 133 with synthetic identities. External key and version requests failed. Awakening used tick sprint. The transfer and traversal ran at normal speed.
- Automated clients — the vessel and three fighters received both crossing cues. A fighter walked the south bridge from Z 13.5 to 28.6. Another fell over the gap and returned to centre at 20 HP. Server queries counted 57 realm block displays, including the 14 pillar parts. After the vessel disconnected all three fighters returned to their lab blocks, the realm query found no block displays and no pending return files remained.
- Open checks — human rendering, sound balance, low view distances, longer load tests and independent review. Production remains disabled.

## 0.29.0 — Isolated End boss and opt-in damage

- Added a dedicated End stage with a 48-block radius island, a central pad and a world-specific dragon spawn guard. End rehearsals preserve the initial lab checkpoint through the Phase VI transfer. The vessel uses the existing boss HP ledger. Fighters can select capped real ability damage at enrolment. Normal enrolment still simulates damage.
- Simulation — clean Java 21 Gradle build passed 25 check groups, including damage limits and the one-heart reserve before external modifiers.
- Server — Paper 1.21.11 build 133 on an isolated loopback lab. A summon attempt in the stage printed a success message, but entity queries immediately and four seconds later found no dragon. Authentication key and version requests failed. No vanilla dragon progression was attempted.
- Automated clients — four synthetic clients. One Lance hit three fighters. The opted-in fighter lost 6 HP, both simulated fighters stayed at 20 HP. Melee depleted the boss ledger through the first five phases. All four arrived in the Null Realm, then reset returned each to their original lab block with no pending return files. Awakening used tick sprint.
- Open checks — human testing, independent review, other damage plugins, authenticated identity, vanilla portal progression, persistent rewards and the production completion lock. Production remains disabled.

## 0.30.0 — The Fallen Absolute trial

- Added a default-off End trial. The first valid awakening reserves a lab record for the vessel UUID. The first aftermath tick commits completion. An interrupted run requires explicit operator recovery before a fresh attempt by that vessel. Normal rehearsals remain repeatable.
- Simulation — Java 21 clean Gradle build passed 26 groups, including competing reservations, interrupted restart, identity checks, completion, foreign lab and truncated file rejection.
- Server — Paper 1.21.11 build 133 on loopback. Authentication key and version requests failed. A synthetic vessel disconnected after activation. The server recorded interruption and the console authorised a retry. After the operator finale shortcut and tick sprint, maximum health moved from 20 to 16 in the stage and back to 20 in the lab.
- Automated client — following a full server restart the completed trial refused reactivation and operator recovery. Regular End practice still awakened. Repeat entry gave 16 maximum HP without stacking. A separate +2 HP modifier survived exit, leaving 22 HP until that modifier was removed.
- Open checks — human playthrough, independent review, authenticated identities, respawn under other plugins, full-party wipes, rewards and vanilla End progression. The trial uses synchronous file writes on transitions and requires hard links and atomic moves. Measure storage latency before larger trials. Production remains disabled.

## 0.31.0 — Party wipes and withdrawals

- The one-use trial closes enrolment on awakening and tracks each fighter once by UUID. Combat deaths, withdrawals and survivors are visible in status. A party with no survivors records a wipe only if every member died during combat. An empty solo rehearsal can still play through the ending.
- Simulation — Java 21 Gradle wrapper clean build passed 28 groups. Added duplicate death, observer, survivor, mixed departure, solo, persisted wipe, blocked completion and recovery checks.
- Server — Paper 1.21.11 build 133 on loopback. External authentication key and version checks failed. Tests used offline synthetic accounts, accelerated awakening and console kills to exercise death events. Simulated ability scores do not kill players.
- Automated clients — six fighters locked 920 HP. A seventh was refused after awakening. With five dead and one survivor, HP stayed at 920. The final death recorded WIPE, left the vessel at 20 maximum HP and cleared stage block displays. Two fighters died again to slimes in the normal-difficulty lab. Protect return sites from hostile mobs.
- Restart — Paper reopened WIPE and an operator recovered it. With two fighters the new maximum was 800 HP. One disconnect left the fight active. The other fighter died, producing INTERRUPTED with one death and one withdrawal.
- Repeat on Peaceful — the disconnected fighter logged back in at the saved lab block. After recovery, a six-fighter wipe returned the vessel and all six fighters to their original lab positions. The late observer exited separately to the correct block. The vessel retained 20 maximum HP and the stage query found no block displays.
- Open checks — human balancing, independent review, mixed damage plugins, cancellation and deaths mid-transfer, authenticated identities and production progression. No production deployment.

## 0.32.0 — Shattered Axiom and Heart of Creation

- Added lab-only claims after trial completion. The vessel receives Shattered Axiom. The top surviving contributor by actual boss HP removed receives a single Heart when eligible. The completion record stores both assignments before any claim. Missing serials during uncertain delivery require inspection.
- Simulation — clean Java 21 Gradle wrapper build passed 30 groups. Added contribution ties, survivor filtering, pending and interrupted delivery, stale writer rejection and duplicate claims. Pack JSON parsed and both model references and textures resolved. The Heart uses 34 parts and the broken blade uses 41.
- Server — loopback Paper 1.21.11 build 133. Auth key and version lookups failed. The test used tick sprint, an operator finale shortcut and fallback items. After a clean shutdown the Heart delivery flag was manually changed to ISSUING to simulate an interrupted confirmation. This was not a power-loss test.
- Automated clients — four synthetic clients. One fighter landed three hits for 30 boss HP. A full inventory deferred the Heart. After clearing the test filler, the vessel and winning fighter received one item each. The other fighter and observer received none. On restart the plugin recognised the existing Heart, restored the same delivery record byte for byte and refused repeat claims. Both inventories still held exactly one keepsake.
- Open checks — human model rendering, authenticated identities, independent review, real crash and storage failures, advancement triggers and sanctuary monument. The trial does not prevent administrative item copying, crafting or loss. Production remains disabled.

## 0.33.0 — Sanctuary, history and seven honours

- Stored up to ten trial results alongside the existing activation lock and reward assignments. The record includes UTC date, encounter time, roster, remaining fighters, damage, disabled pillars, authorities reached and crossing and shelter credit. Completed trials support a temporary seven-pillar monument and personal chat achievements.
- Simulation — clean Java 21 Gradle wrapper build passed 32 groups. Tests cover all seven honours, withdrawn fighters, observer exclusion, failed runs, history rollover and reward updates after reopen.
- Server — Paper 1.21.11 build 133 on loopback. Authentication key and version lookups failed. Tests used offline synthetic accounts, tick sprint and the operator finale shortcut. Two consecutive monument commands left 25 block displays and one text display. After 1,250 accelerated ticks the server found no displays of either type.
- Automated clients — the vessel, two enrolled fighters and an observer. Three strikes removed 30 HP. Both fighters earned shelter credit, the vessel earned The Fall of Divinity and the observer earned nothing. This short run recorded one authority, zero pillars and two surviving fighters.
- Restart — the same four clients saw the original date, duration, statistics and honours. Both claims reached DELIVERED without changing history. Rebuilding the monument produced the same counts and cleanup.
- Open checks — human viewing angles, live pillar and crossing achievement triggers, independent review and production progression. Unexpected process loss during combat can leave an interrupted lock without detailed statistics. No live deployment.

## 0.34.0 — Awakening choreography

- Seven distinct coloured strokes form in sequence. Fragment positions mirror the vessel's main hand. They separate on staggered curves, spread behind the shoulders during reconstruction and rejoin the orbit. Two visual waves pulse out from the altar before combat.
- Simulation — Java 21 Gradle wrapper clean build passed 34 groups. New checks cover stroke timing, hand mirroring, motion continuity, rear clearance during the fan and both wave radii. Updated lift and stone timing checks retain the four-block peak and stone movement limit.
- Server — Paper 1.21.11 build 133 on loopback with default flight checks. The first normal-speed run exposed a floating kick on the earlier six-second lift. Reduced the lift to 74 ticks including a four-tick hold, with no player flight grant or server setting change. Authentication key and version lookups failed.
- Automated clients — one vessel and three fighters completed the revised awakening at normal speed. The vessel reached Y -55 from Y -59, landed and reached combat with all three fighters. All four clients received particle packets. On a second run a reset near Y -55.04 returned the vessel to Y -59. Both resets left zero item and block displays.
- Preview — a silent 400-frame motion study uses the same timing and local curves. The artwork, camera, projection and lighting are illustrative. No human client rendering was verified.
- Open checks — left-handed client playback, attached pack, movement plugins, larger groups, independent review and a server peak of 66.709 ms in the first full run. See PERFORMANCE.md. Production remains disabled.

## 0.35.0 — Seven impact effects

- Added seven coloured hit effects for scored abilities, separate from attack warnings. Impacts retain the originating authority across delayed attacks and clear on reset or transfer. A viewer receives up to three nearby bursts per tick, prioritising their own. Reduced particle density on small rings and alternated combat halo points.
- Simulation — clean Java 21 Gradle wrapper build passed 36 groups. Checks include 48 simultaneous targets, distance boundaries, priority, expiry, seven distinct shapes and minimum ring density.
- Server — Paper 1.21.11 build 133 on loopback. Auth key and version checks failed. Normal-speed awakening and six-second combat samples used a vessel and five automated fighters. The final tested plugin JAR matched the packaged JAR by SHA-256.
- Automated clients — both final runs recorded eight simulated hits and 18,740 particle packets across all six clients, down from 27,664 in 0.34.0. The final reset cleared all item and block displays. See PERFORMANCE.md for timings, including an earlier 103.708 ms server spike.
- Preview — silent slow-motion visualisation of the seven computed paths. The glow and framing are illustrative. Human testing, independent review, full client playback of the six non-Energy impact types, larger groups and long profiling runs remain open. Production remains disabled.

## 0.36.0 — Redirectable Collapse and travelling Fracture

- Gravity + Matter gathers up to 24 temporary fragments over 30 ticks. One right-click in slot 2 or 3 changes the destination before launch. The five-block landing ring stays fixed for the final 50 ticks. Matter + Space splits debris outward along a 24-block seam with a safe bridge. Both effects use displays and client cracks, leaving collision and world blocks intact.
- Simulation — Java 21 build and 38 passing check groups, including redirect cutoff, repeat input rejection, shell bounds, trajectory and seam restoration timing.
- Server — isolated Paper 1.21.11 build 133 with offline accounts. The server JAR for the plugin matched the packaged plugin byte for byte. External version and authentication requests failed. Awakening and the gap between casts used tick sprint. Combo timing ran at normal speed.
- Automated clients — vessel and three fighters. A 90-degree redirect moved the hit from the original lane to the new target, scoring 10 only on the fighter there. Block display counts went from 14 to 38 and back to 14. Fracture spared the fighter at 12 blocks and scored 8 on the fighter at 18 blocks. Reset cleared all block and item displays. Repeating the fill over the 41 by 41 stone floor changed zero blocks.
- Open checks — human visual review, uneven terrain, high latency, larger groups and independent review. Production remains disabled.

## 0.37.0 — Event Horizon and Perfect Reconstruction

- Event Horizon expands from two to sixteen blocks over three seconds after a 36-tick warning. The safe sector rotates 90 degrees. Perfect Reconstruction replays the last seam backwards over 40 ticks, skipping unloaded chunks, changed block types and obstructed spaces. It changes no world blocks.
- Simulation — Java 21 clean build passed 40 check groups including wave timing, reach, gap tracking, single-hit scoring and reverse playback timing.
- Server — isolated Paper 1.21.11 build 133 with matching plugin JAR and offline accounts. External authentication and version checks failed. Tick sprint covered awakening and gaps between combinations. Attacks and shelter ran at normal speed.
- Automated clients — one vessel and three stationary fighters. Only the exposed fighter at 14 blocks scored 6 from the wave. The opening at 12 and the position at 18 were safe. Fracture scored 8 at 18. Changing one of 19 stone tiles to gold reduced replay to 18 fragments. Both casts returned to 14 baseline displays. Gold survived. Lance scored zero against both sheltered fighters and 6 each after expiry. Reset left no block or item displays.
- Human testing and independent review remain open. Check gap visibility in motion, latency and uneven terrain. Production remains disabled.

## 0.38.0 — Forgotten Monument

- Matter + Causality assembles six illuminated pillars from 18 temporary block displays. A floating countdown distinguishes the two seconds of assembly from the eight seconds of protection. The stones fall apart for 16 ticks after protection ends. They have no collision and do not modify terrain.
- Simulation — Java 21 clean build, 41 passing groups. Checked geometry, radius, timer alignment and disappearance at the end of the collapse.
- Server — isolated Paper 1.21.11 build 133, matching rehearsal JAR, offline accounts. External authentication and version checks failed. Tick sprint accelerated awakening and the cooldown between casts. Assembly and protection ran at normal speed.
- Automated clients — one vessel and three fighters. Lance was blocked at the centre and at three blocks. At five blocks it scored 6. After expiry it scored 6 on all three. The server reported Forming at 2s, Shelter at 8s and 3s, and no timer during collapse. Reset during the second cast left zero block, text or item displays. The floor remained unchanged.
- Human playtesting and independent review remain open. Check countdown readability from inside the ring, client interpolation and visibility on uneven ground. Production remains disabled.

## 0.39.0 — Astral Rupture

- Three pairs of rifts mark the ends of parallel lanes. One to three marks show firing order. Each rim brightens 12 ticks before firing and the cue rises in pitch with each lane. The far end follows the first solid obstruction up to 26 blocks. After firing the gate shrinks for eight ticks with no further hit checks.
- Simulation — Java 21 clean build and 42 passing groups. Checked timing, opening and collapse widths, lane spacing and reach.
- Server — isolated Paper 1.21.11 build 133 with the packaged JAR and offline accounts. External authentication and version lookups failed. Tick sprint accelerated awakening and the waits between casts. Beam timing ran at normal speed.
- Automated clients — one vessel and three fighters 12 blocks downrange. Three simulated hits of 6 arrived in order, 699 ms apart for both intervals. With a stone wall seven blocks down the middle lane only the two outer fighters were hit. Reset before the third volley fired cancelled all three hits and cleared block, item and text displays.
- Human playtesting and independent review remain open. Check that players can count the marks at distance and distinguish cues in combat. Production and vanilla End progression remain disabled in this build.

## 0.40.0 — Walk-in End rehearsal

- An operator can place a temporary entrance ring in absolute_lab with /absolute end gate. The configured vessel opens it by holding Axiom during the ordinary End gathering phase. Fighters hold sneak for 20 ticks to join with simulated hits. Up to 48 candidate landing positions face the central altar. Activation and reset remove the ring.
- Simulation — Java 21 clean build passed 43 check groups, including distinct pad positions, the ring boundary and interrupted holds.
- Server — isolated Paper 1.21.11 build 133 with offline accounts and a matching plugin JAR. External version and authentication checks failed. Created the End stage and Null Realm, tested without tick sprint and found no loaded dragon in the stage after reset. Entry awarded and announced the vanilla “The End?” advancement on this test server.
- Automated clients — two fighters entered together and landed three blocks apart. The third released sneak early and stayed in the lab. The roster showed two fighters and zero real damage enrolments. One returned by /absolute leave. The third tried again after activation and stayed in the lab. Reset returned the vessel and remaining fighter to their original blocks.
- Open checks — human visual review, independent review, full groups and third-party teleport cancellation. Release sneak before leaving to avoid another crossing while the ring is active. Normal portals are unchanged. Production remains disabled.

## 0.41.0 — The seven crowns

- The End stage assembles 91 nonpersistent block displays at up to four per tick. Seven gold altar segments line up with the vessel's starting direction and the combat objectives. Suspended obsidian pillars carry distinct crowns. Path inlays and crowns track the objective state. These decorations change neither world collision nor the underlying island. The plugin removes them on reset or completed realm transfer.
- Simulation — clean Java 21 build, 44 passing groups. Checked seven distinct crown shapes, floor overlay height, radial bounds and clearance above the targets.
- Server — isolated Paper 1.21.11 build 133 with the matching plugin JAR, offline accounts and an existing rehearsal stage. External version and authentication lookups failed. Tick sprint covered awakening. Assembly, movement and hits ran at normal speed.
- Automated clients — four connected, two fighters entered with the vessel. The stage had 91 block displays before awakening and 105 during combat. In the second run a fighter walked 12.3 blocks from the arrival pad without jumping, disabled Energy in three swings and received the Gravity objective. Seven displays changed to cracked bricks (four inlays, two crown pieces and the target). Reset returned all participants and left zero stage block displays.
- Open checks — human visual review, other six objectives in this layout, frame rates with larger groups, transfer cleanup in this version and independent review. Production remains disabled.

## 0.42.0 — The gathering

- A configurable delay starts with the first enrolled fighter once the End court is ready. Seven paths respond at 16-tick intervals and converge on the altar. A private cue leaves the vessel free to speak. The boss bar is hidden before activation and the manual trigger can interrupt the sequence. No forced camera movement or automatic dialogue.
- Simulation — Java 21 clean build, 45 passing groups. Checked the empty stage, delay, restart after withdrawal, seven pulses, convergence, disabled mode and no replay after completion.
- Server — isolated Paper 1.21.11 build 133 with matching JAR and offline accounts. External version and authentication lookups failed. Tests ran at normal speed.
- Automated clients — four connected, two fighters enrolled. One fighter recorded seven resonance cues 799–801 ms apart and one closing sound. During convergence 42 displays showed sea lanterns. Only the vessel received the quiet cue. Ordinary chat passed through. All three participants received the bar only on activation. A second run activated after cue two and the remaining five cues never fired. Both resets cleared the stage displays and returned participants.
- Limitations — one scheduled update while waiting at tick 0 took 71.663 ms in the first run. The cause is unconfirmed. Profiling, human visual and audio review, larger groups and independent review remain open. Production stays disabled.

## 0.43.0 — Awakening rays and setup profiling

- The End court builds at most two pieces per tick. The gathering skips hidden boss bar, combat and transformation updates while waiting. At activation the log separates entrance, scenery and remaining update peaks. The shard orbit shares one orientation per frame and reuses dust settings.
- Seven coloured rays follow the shoulder shards from 12.3 seconds until the halo returns at 17.7 seconds. They replace the 40 alignment points with 35 points per alignment frame. The final waves, lift, combat timing and damage are unchanged.
- Simulation — Java 21 clean build and 46 passing groups. Checked all seven rays for increasing reach along the stroke, bounded height relative to the shard, and placement behind the vessel.
- Server — two isolated Paper 1.21.11 build 133 launches, one per version. Offline accounts and the default pack settings. External version and authentication requests failed. Both runs used normal speed. See PERFORMANCE.md for the measured windows.
- Automated clients — four connected, two enrolled fighters and the vessel on stage. Combat began with 800 HP and both fighters. One fighter received 48 particle packets in the upper central ray region. The awakening averaged 20 TPS and peaked at 162 particle emissions and 131 displays in both builds. The reset returned the party and removed all stage block displays.
- Open checks — repeated samples, large groups, frame times, human review of the rays from different angles and independent review. The previous 71.663 ms gathering spike did not recur in these two samples. Production remains disabled.

## 0.44.0 — The Null Realm crossing

- Seven coloured fractures travel across the floor as the End court darkens. Fixed the spark depth by using a separate vector for the opening position. The seam closes behind the vessel over 34 ticks in the Null Realm. Neither effect changes terrain. The action bar reports preparation, return saves and transfer progress during longer waits.
- Simulation — clean Java 21 build and 47 passing groups. Checked seven staged fracture fronts, maximum spread and closing radius.
- Server — isolated Paper 1.21.11 build 133, offline accounts and a matching JAR. Startup logged external authentication and version lookup failures and missing flat-world layer settings. The lab used a manually filled stone floor. Only awakening used tick sprint. All three transfers completed. Return save wait including scheduling was 33.3 ms and the slowest teleport took 8.13 ms.
- Automated clients — two fighters joined the vessel through the entrance. Energy was disabled before melee reduced HP to 200/800. Before and after crossing, status showed two fighters, 100% stability, one completed pillar and 200 HP. A client received particles along the floor and at the closing seam. The End stage had no block displays left and the Null Realm had 57. Reset returned the party to its lab positions.
- Open checks — human visual review, large groups, interrupted transfers on this build and independent review. Production remains disabled.

## 0.45.0 — Eclipse and floating ruins

- Expanded the eclipse from 14 to 20 blocks across and tilted it toward the central island. Seven luminous panels form a gold rim behind the dark disc, independent of the 56 moving particle accents. Four suspended arches drift over a 12-second cycle. One group of nine pieces receives a new interpolation target every three ticks. The lights and fractured stone rotate independently. No collision or world edits.
- Simulation — Java 21 clean build, 48 passing groups. Checked the corona plane, drift limits and periodicity, the four update groups and horizontal island clearance.
- Server — isolated Paper 1.21.11 build 133 with the matching rehearsal JAR and offline accounts. External authentication and version requests failed. Only the awakening used tick sprint.
- Automated clients — a vessel and two fighters crossed at 200/800 HP with Energy disabled. In the first run a central client received no particles in the original eclipse region. Moving the disc centre from 26 north and 23 up to 20 north and 18 up brought its rim within 32 blocks of the central pad. The retest recorded 3,032 particle packets in the new sky region, 64 block displays including seven luminous panels, and four distinct lamp transforms. Reset cleared the block displays and returned all three players.
- Profiling — over 146 ticks after arrival, server p95 was 3.043 ms and plugin update p95 was 0.628 ms. This short run does not measure client frame rates or larger parties. Human review of visibility from outer islands, interpolation and independent review remain open. Production is disabled.

## 0.46.0 — Causality eclipse

- At the final 10% threshold the boss bar turns red and the vessel receives a slot 7 cue. In the Null Realm the seven black eclipse panels shrink and orbit a magma core, and the sparks reverse direction. The existing displays close on the first refusal heartbeat and the survival bar returns in purple. Damage and control timings are unchanged.
- Simulation — clean Java 21 build and 49 passing groups. Checked exactly 80/800 HP, seven fragment trajectories, early closure, duplicate refusal prevention and the 60-second clock after the introduction.
- Server — isolated Paper 1.21.11 build 133, matching plugin JAR and offline accounts. External authentication and version requests failed. Awakening used tick sprint. Combat, crossing and refusal ran at normal speed.
- Automated clients — a vessel and two fighters reached the Null Realm at 200 HP with Energy disabled. Melee took HP from 100 to 75 and unlocked Causality. Seven gold panels changed to magma, one measured disc panel shrank from 14.14 to 3.11 blocks and returned to 14.14 after lethal damage. Extra attacks did not duplicate the survival announcement. The bar changed from red to hidden to purple. Reset during survival returned all three players and cleared the realm displays.
- Open checks — full survival run on this build, larger groups, human visual review and independent review. Production remains disabled.

## 0.47.0 — Absolute Zero

- In the final 25 seconds fighters get a facing-relative arrow, distance to the ring edge, a ground-level warning or green shelter confirmation. The centre and four outer rings refresh on separate ticks. The vessel can left-click in slot 9 at the swing cue, 51.5 seconds into survival. The automatic release at 52.5 seconds preserves the same 53-second impact and seven-second wave.
- Simulation — clean Java 21 build and 50 passing groups. Checked compass directions, bridge selection, shelter status against the hit test on all island block centres, height limits and blade timing from manual to automatic release.
- Server — isolated Paper 1.21.11 build 133 with the packaged plugin and offline accounts. External authentication and version requests failed. Tick sprint covered awakening only. Combat, the crossing, refusal, survival and aftermath used normal speed.
- First three-client run — the survival bar disappeared at 59.993 seconds. One fighter sheltered and the other received one simulated hit of 20. The release confirmation was missing despite a swing attempt. Added a main-hand animation fallback guarded by slot, timing, ownership and single-use checks. A 58.6-second profile measured a 72.995 ms maximum scheduled update, above the 50 ms tick budget. The cause remains unknown. Slow finale updates now report the elapsed tick.
- Final three-client run — a second finale command was rejected. The slot 9 prompt arrived at 51.493 seconds, the swing went out at 51.743 and release was confirmed at 51.755. The sheltered fighter survived at 53.347. The fighter six blocks outside the ring scored 20 once at 54.707. The survival bar disappeared at 59.992 seconds. Aftermath completed at 68.050 seconds. Final scores were 0 and 20. All participants returned to the original lab blocks and neither block nor item displays remained in the realm.
- Profile — the final 1,172-tick sample averaged 20 TPS with 2.218 ms plugin p95 and 30.363 ms plugin maximum. The server maximum was 64.144 ms. Longer profiling, human visual review, larger parties and independent review remain open. Production stays disabled.

## 0.48.0 — The Fallen Absolute

- Each extinguished pillar sends one bright shard along a curved path to the altar. The seven displays give way to one falling blade at tick 56. Shattered Axiom appears by name on impact at tick 76. The vessel receives the title at tick 96 and the stage clears at tick 160. Trial feedback distinguishes an active penalty from one that applies on returning to the End stage.
- Simulation — clean Java 21 Gradle build passed 51 groups, including staggered shard origins, arc clearance at midpoint, convergence and the revised landing time.
- Server — isolated Paper 1.21.11 build 133 with a fresh disposable trial record. Three offline clients joined directly on the End stage. Used the operator finale shortcut and tick sprint for awakening and most of survival. The eight-second ending ran at normal speed. External authentication and version checks failed. This run skipped the Null Realm crossing.
- Server observations — the stage held three then seven item displays, then one blade and finally none. Maximum health went from 20 to 16 at completion, returned to 20 in the lab, then measured 16 and 20 on a repeat visit and exit. The completion update took 72.332 ms at finale tick 1260. Initial court scenery peaked at 222.923 ms. Both exceed the 50 ms tick budget and need profiling.
- Automated clients — both fighters survived in shelter. The vessel received the title and penalty cues. All three returned to their starting positions. Two claims produced one echo shard named Shattered Axiom and an already-delivered response. A second trial was refused.
- Restart — after a clean stop and restart, the same test account retained one relic. The server loaded COMPLETE and DELIVERED, refused both a duplicate claim and another activation, and reported 16 maximum HP on stage and 20 after exit.
- Human client and independent review — still open. The automated clients used fallback items. Packed visuals, perceived timing and sound balance need in-game review. Production remains disabled.

## 0.49.0 — End court and trial timing

- Seven paths now expand in layers, with the crowns last. The limit stays at two pieces per tick. The plugin prepares an unspawned block display in the lab at startup and reuses court block data. Trial completion still saves on the first ending tick. Notices move to tick five.
- Simulation — Java 21 clean Gradle build passed 52 groups, including layer order, outward progression and crown placement.
- Server — two fresh Paper 1.21.11 build 133 trials with the shortcut and accelerated awakening and survival. External authentication and version lookups failed. The first completion updates took 44.602 and 30.249 ms. One partial and one full court run measured scenery peaks of 17.044 and 61.538 ms. Startup display preparation took 957 and 543 ms. See PERFORMANCE.md for scope and command latency.
- Automated clients — three offline clients per trial. Both groups returned to their original lab positions. Both vessels received the delayed notices, claimed one Shattered Axiom and were refused a duplicate. Stage checks found no remaining item or block displays after reset.
- Human client and independent review — pending. Real frame rate, pack appearance and sound balance remain unverified. Production is disabled.

## 0.50.0 — End preparation

- The End setup command opens the dedicated Null Realm, requests six distinct landing and gap chunks through Paper, then checks the blocks on the main thread. Pending setup blocks conflicting journey starts. Repeated requests share the existing preparation. The fight and crossing still verify safety. The court defers the second display on a tick when the first consumes 2 ms or more.
- Simulation — Java 21 clean Gradle build passed 53 groups including the negative-coordinate chunks, shared landing chunk and void check.
- Server — two fresh loopback Paper 1.21.11 build 133 runs with external authentication and version lookups unavailable. Court peaks were 26.452 and 14.290 ms. Gate processing reached 139.023 ms. World opening, session setup, equipment, awakening and ending still have spikes. See PERFORMANCE.md.
- Automated clients, legacy trial — the vessel saw one ready message after two setup commands, then received Axiom 316 ms after requesting rehearsal. Used the finale shortcut and tick sprint for awakening and most of survival. Verified 91 court pieces, a single relic after two claims, replay refusal and maximum health of 16 on stage and 20 off stage.
- Automated clients, ordinary practice — two fighters entered through the gate. Tick sprint covered awakening only. All three crossed into the Null Realm with a 58.6 ms return-save wait including the tick interval and a slowest teleport of 23.34 ms. Combat started the finale. A duplicate command was rejected. The vessel released at 51.738 seconds. The protected fighter scored zero and the exposed fighter scored 20 once. The bar disappeared at 59.986 seconds and reset followed at 67.977. Everyone returned to their initial lab blocks. No item or block displays remained in the realm.
- Human client and independent review — still pending. No pack playback, actual player damage, authenticated players or production activation.

## 0.51.0 — Queued End entrance

- Fighters enter in qualification order, one per tick. The gate removes anyone who leaves the circle or releases sneak before their turn. A blocked transfer requires a fresh hold. Pad selection rotates past the previous arrival and skips unloaded chunks. The operator log now separates pad checks, transfer and enrolment.
- Simulation — clean Java 21 Gradle build passed 54 groups. Simulated 48 simultaneous holds, release and departure while queued, ordered admission, blocked retry and reset.
- Server — isolated loopback Paper 1.21.11 build 133 with offline clients and no production activity. External authentication and version lookups failed. See PERFORMANCE.md for timings.
- First automated run — 12 fighters entered together, each reached a distinct pad and combat locked at 1,640 HP. Used tick sprint for awakening only. Two fighters attacked the vessel after the Energy seal fell. All 13 crossed to the Null Realm. An operator reset during phase six returned every account to its starting block and cleared the return files. The initial display check used invalid command syntax and was discarded.
- Second automated run — after restarting the same server, repeated at normal speed. Again all 12 fighters entered in 12 ticks after the hold and received distinct pads. Both runs peaked below 50 ms for the gate alone. All 13 clients crossed and returned to their exact initial lab positions after reset. Four corrected entity checks found no loaded block or item displays in either arena within 1,000 blocks of the origin. No return files remained.
- Human client and independent review — pending. No production activation. The larger group did not play through the finale. Scenery, awakening and crossing spikes remain open.

## 0.52.0 — Absolute Zero group returns

- Phase V requests the Null Realm chunks in advance. The seam reuses an outstanding request or refreshes the load if it has finished. Arrival still waits for the landing checks and saved returns. Scores appear at the same point in the ending. The automatic return then takes one fighter per tick and resets the vessel last. Manual reset and shutdown retain immediate cleanup.
- Simulation — clean Java 21 build passed 55 groups. The return snapshot test covers a departure, a late addition, no duplicate returns and an empty party.
- First automated attempt — all 13 clients crossed. The harness scheduled only 15 attacks at 25 damage against 390 remaining HP, so it stopped before the finale. Corrected the harness to use two attackers with more attempts and started a fresh lab.
- Server — two fresh loopback Paper 1.21.11 build 133 instances with offline clients. External authentication and version requests failed. Both ran at normal tick speed. Transfer and awakening peaks still exceed 50 ms. See PERFORMANCE.md.
- Completed automated run — one vessel, 12 fighters and 1,640 HP. Combat triggered the finale. A second start was refused. The vessel released at 51.756 seconds. Six fighters across the five rings survived for zero damage. Four at radius 10 and two at radius 35 each received one simulated 20-point hit. The bar cleared at 59.996 seconds. All 12 scores matched. Automatic return restored all 13 original lab positions, cleared the return files and left no loaded item or block displays in either arena within 1,000 blocks of origin.
- Human visual, audio and independent review remain open. No real PvP damage, production locks or live deployment.

## 0.53.0 — Opt-in ability damage

- End rehearsal ability hits use one armour-sensitive MOB_ATTACK_NO_AGGRO damage request without attacker attribution. The 6 HP cap and 2 HP reserve apply before server modifiers. The public score remains simulated. Opt-in fighters get private immediate and cumulative HP and absorption changes. Healing does not reduce their totals.
- Simulation — clean Java 21 build passed 56 groups including fractional reserve checks and separate health and absorption accounting.
- Server — isolated Paper 1.21.11 build 133, normal difficulty, eight disposable fighters and a vessel. External authentication and version requests failed. Used the End stage, tick sprint for awakening and the operator finale shortcut. Survival and returns ran at normal speed. Corrected the natural regeneration gamerule after the initial command failed, adjusted the two low-health accounts and verified health on the server before impact.
- Automated clients — seven opted in. The eighth joined simulated mode and could not change it by submitting a second join. All exposed fighters scored 20. Server readings matched the private results below. All nine accounts returned to their original lab blocks. No loaded item or block displays remained near the stage.
- Human client and independent review — open. Other plugins, lethal combat, shields, totems and production PvP were not tested. Production remains disabled.

| Condition | HP before | HP after | Absorption used |
|---|---:|---:|---:|
| Unarmoured | 20 | 14 | 0 |
| Full diamond | 20 | 18.44 | 0 |
| Low health | 3.5 | 2 | 0 |
| At reserve | 2 | 2 | 0 |
| Resistance I | 20 | 15.2 | 0 |
| Absorption I | 20 | 18 | 4 |
| In shelter, score 0 | 20 | 20 | 0 |
| Simulated only | 20 | 20 | 0 |

## 0.54.0 — Directional shields

- A raised shield facing within 60 degrees of an incoming Lance or Dominion lane prevents that fighter's score and opt-in damage. The redirected Lance uses the exit direction. A 13-particle arc, shield sound and action bar mark the block. Other fighters in the lane are still evaluated. Pulse, non-Energy lanes, echoes and the finale retain their existing counters.
- The first isolated setup failed its combined chunk residency and landing check. The same pads passed verification with temporary chunk tickets. Setup now logs residency separately and checks the actual landing blocks after the async requests complete. Reloading an evicted chunk can add synchronous work.
- Preliminary client run — front blocks worked and rear hits landed. Slimes interfered with starting health in the lab, so the health comparison needed a fresh run.
- Simulation — clean Java 21 Gradle build passed 57 groups, including the shield angle boundary, rear, side, lowered and excluded cases.
- Server — fresh isolated Paper 1.21.11 build 133 on normal difficulty with lab mob spawning disabled. The asynchronous chunk requests completed in 5.92 s. Some chunks were no longer resident. Actual landing verification passed in 6.885 ms without forced loading by the operator. External authentication and version checks were unavailable. Tick sprint covered awakening. Combat ran at normal speed.
- Automated clients — one vessel and four fighters lined up at 6, 8, 10 and 12 blocks. A front-facing fighter blocked Lance, lowered the shield for a second Lance and blocked Dominion, ending at 14 HP. The rear-facing shield and unguarded fighters each ended at 2 HP. The simulated fighter blocked twice and scored six on the unguarded cast without losing health. Reset restored all five original lab positions.
- Independent and human review — pending. The redirected Lance, perceived arc and sound still need in-game review. Production remains disabled.

## 0.55.0 — Awakening crown and Energy lane markers

- Six bowed spans connect adjacent ray tips behind the vessel. Each uses up to four dust samples on the existing three-tick alignment cadence. The inner spans draw first and retract last. A separate 108-frame motion study uses the Java geometry sampled at 20 Hz. It omits the vessel, terrain and other effects and uses a moving camera.
- Lance, redirected Lance and Dominion now trace both sides of the lane in gold during the warning. The edge offset uses the same 1.15-block half-width as the collision test. The markers advance four blocks per eight ticks and stop at impact. The hit timing and scoring rules are unchanged.
- Simulation — Java 21 clean Gradle build passed 59 groups. New checks cover symmetrical span timing, placement behind the vessel, the 24-point cap, retraction and the warning marker cycle against the actual collision boundary.
- Server — isolated Paper 1.21.11 build 133, Java 21, normal speed throughout. The 438-tick awakening sample averaged 20.01 TPS with 162 peak particles and 131 displays. Plugin p95 was 7.552 ms and tick 400 peaked at 69.381 ms. The 371-tick combat window averaged 19.99 TPS with 189 peak particles and 124 displays. Plugin p95 was 5.131 ms and maximum 79.634 ms. Server maxima were 103.761 and 101.926 ms. These are short samples with spikes above budget.
- Automated clients — one vessel, three opt-in fighters and one simulated fighter. A fighter received 553 particle packets in the second beginning 15 seconds after activation, including other effects. Front-facing shields blocked Lance and Dominion. The lowered-shield Lance hit all four. Final fighter HP was 14, 2, 2 and 20. All five returned to their starting blocks after reset.
- Human client and independent review — pending. The preview is a geometry study, not gameplay footage. Client frame times and visibility with resource packs remain unverified. Production stays disabled.

## 0.56.0 — Seven strands

- During the lift each of seven strands begins at the altar and bends toward the current vessel position. Smaller sparks follow the head without jumping across the cycle boundary. Reused dust colours replace per-point colour construction.
- End court inlays and crowns flash gold in school order from tick 370. They return to idle ten ticks later per school, all by tick 392. Only display data changes. Hit effects use the existing seven samples per frame, with three white accents at contact and smaller coloured embers at tick six.
- Simulation — clean Java 21 Gradle build passed 61 groups including launch and moving endpoints, pre-combat court reset and hit colour stages. A separate six-second geometry study samples the ascent and shards at 20 Hz without a character or environment. The plugin draws the strands every two ticks.
- Server — isolated Paper 1.21.11 build 133, normal speed. Awakening averaged 19.96 TPS for 438 ticks. Plugin p95 and maximum were 11.832 and 72.037 ms. Ticks 80, 84 and 400 exceeded 50 ms. Peak particles were 162 and server maximum was 192.430 ms. The 371-tick combat window averaged 20.00 TPS with plugin p95 and maximum 4.388 and 75.159 ms and server maximum 135.529 ms.
- Automated clients — one vessel and four fighters. One fighter received 268 and 269 particle packets in the seconds starting eight and nine seconds after activation, including other effects. Forty display IDs switched to gold and back to a different state. The two already-gold crown pieces need no block colour change. The combat sample counted 980 impact packets, matching 0.55.0. Fighter HP ended at 14, 2, 2 and 20 after two Lances and Dominion. All five returned to their initial blocks.
- Independent review and human in-game visual testing are pending. The video is a geometry preview. Production remains disabled.

## 0.57.0 — Responsive regalia

- Successful combat casts lift one crown point and its neighbours, open the shoulders and splinters, and push the seal forward. Both halo layers weave in depth and expand in the cast colour. The response peaks at tick four and settles by tick twelve using the existing displays and particle samples.
- Clean Java 21 Gradle build passed 62 simulation groups including all seven schools. The 8.4-second motion study uses Java pose samples and pack geometry with simplified shading, illustrative colours and denser halo sampling. It omits the player and environment.
- Isolated Paper 1.21.11 with one automated vessel and four fighters at normal speed. The observing client tracked 19 item displays. During Lance the first spire moved from Y 83.168 to 83.613 and the left mantle moved from X 256.075 to 255.935 and back by the 617 ms sample. After moving two blocks and turning 90 degrees the mantle followed, dropped 0.35 blocks on crouch and returned on standing.
- Two Lances and Dominion produced 980 impact packets and fighter HP of 14, 2, 2 and 20. All five returned to their starting blocks. The observer counted zero remaining item displays after reset.
- Awakening averaged 20.00 TPS over 438 ticks with plugin p95/max 17.075/157.154 ms and server maximum 198.624 ms. Eight awakening updates exceeded 50 ms. Combat averaged 19.92 TPS over 425 ticks with plugin p95/max 9.539/95.612 ms and server maximum 359.124 ms. Investigate spikes before live use.
- Independent review and human in-game pack testing remain pending. Production remains disabled.

## 0.58.0 — Staggered glyphs and waves

- Glyphs and shockwaves now draw odd sample indices on the scheduled tick and even indices one tick later at the same frame coordinates. The white stroke tip keeps its original timing. The final wave completes at tick 399 before combat begins. Both loops use world coordinates directly, removing 6,370 temporary Location clones per full awakening.
- Simulation — 63 Java 21 check groups passed. Every scheduled index appears exactly once per pair. Glyph peak falls from 126 to 63 and overlapping wave peak from 84 to 42 emissions per tick for those effects alone.
- Build — the Gradle wrapper could not fetch its distribution. Compiled from source into an empty directory with JDK 21 against cached Paper libraries, ran MechanicsTest and AxiomPack, decoded the audio and verified every pack entry against the prior release. The Gradle clean build remains unverified on this version.
- Server — isolated Paper 1.21.11 build 133 at normal speed. Awakening peaked at 120 particles and 131 displays. Plugin p95/max were 7.005/44.035 ms with server maximum 68.909 ms. Combat averaged 20.00 TPS over 429 ticks with plugin p95/max 4.974/54.579 ms and server maximum 160.839 ms. See PERFORMANCE.md for limitations.
- Automated clients — one vessel and four fighters. One observer received every expected glyph and wave position. Two Lances and Dominion yielded 980 impact packets. Fighter HP ended at 14, 2, 2 and 20. All five returned to their original positions and zero item displays remained in the observer's view.
- Independent review and human pack testing remain pending. Production remains disabled.

## 0.59.0 — Combat effects

- All seven cast shapes alternate nine of their eighteen points every tick for twelve ticks. Every pair covers all indices. Space, Dimensions and Causality show both sides each tick. The cached points use the current age and the original cast direction. The last Energy points still converge at tick twelve.
- Cast visuals reuse immutable points and dust settings. Straight beams draw from numeric coordinates. Moving lane markers share one scratch location per warning update. The damage, cover and shield rules are unchanged.
- Simulation — 64 check groups passed. An additional comparison of the compiled 0.58.0 and 0.59.0 geometry functions produced identical coordinates for 1,638 combinations of school, age and index. Which samples are shown each tick has changed.
- Build — the Gradle wrapper could not download its distribution. A clean JDK 21 compilation against the cached Paper libraries, MechanicsTest, AxiomPack and direct packaging completed. Resource pack entries matched the previous version. Gradle verification remains pending.
- Server — isolated Paper 1.21.11 build 133. Combat took 427 ticks with plugin p95/max 4.249/51.306 ms and server maximum 151.402 ms. Combined combat particle peak rose to 189 from 148. Awakening retained its 120 peak, with updates above 50 ms at ticks 1, 80 and 400. See PERFORMANCE.md for the comparison.
- Automated clients — one vessel and four fighters. A fighter received all 108 expected Energy samples on each of two Lances and Dominion. Both Lances showed 66 markers per lane edge. Fighters one and four blocked the first Lance and Dominion. Final HP was 14, 2, 2 and 20 with 980 impact packets. All five returned to their starting positions and the observer tracked zero remaining item displays. All 6,370 expected awakening glyph and wave points matched.
- Independent review and human visual testing remain pending. Production remains disabled.

## 0.60.0 — Overlapping impacts and shield arcs

- Each complete hit now draws four sparks on each of seven ticks. The first three are the white contact accents. The remaining samples cycle through all seven spokes, ending with smaller embers. Nearby hits share a twelve-particle limit per viewer per tick. The viewer's own hit retains priority. Beam warnings and shield confirmations have separate schedules.
- Shield blocks reuse thirteen local offsets rotated into the defender's heading. This removes thirteen location clones and thirteen vector clones per successful block. All thirteen particles, sound and damage prevention remain immediate.
- Simulation — 66 groups passed, including the 48-hit visibility case, spoke coverage, immediate accents and all thirteen shield points at 24 headings.
- Build — the Gradle wrapper could not fetch its distribution. Compiled into an empty directory with JDK 21 and cached Paper libraries, ran MechanicsTest and AxiomPack, and verified the resource pack contents against the previous build. Gradle verification remains pending.
- Server — isolated Paper 1.21.11 build 133. Awakening averaged 20.00 TPS over 438 ticks with plugin p95/max 9.532/50.057 ms and server maximum 277.900 ms. Combat averaged 20.00 TPS over 427 ticks. The combined peak fell from 189 to 155 particles per tick, but plugin maximum rose to 80.342 ms. Timing spikes remain unresolved.
- Automated clients — one vessel and four fighters. The observer matched 196 hit points, 52 shield arc points, all 324 cast points and all 6,370 awakening glyph and wave points. Both Lances showed 66 markers per edge. Fighters one and four blocked the first Lance and Dominion. Final HP was 14, 2, 2 and 20. All participants returned to their original positions and the observer saw zero remaining item displays.
- Independent review and human visual testing remain pending. Production remains disabled.

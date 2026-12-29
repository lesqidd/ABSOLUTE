# ABSOLUTE • 0.60.0 • End boss rehearsal

This is a practice prototype. Use a separate Paper 1.21.11 test server running Java 21 with disposable inventories. Dragon suppression is limited to the dedicated End stage. Production events, vanilla portal progression and production locks remain disabled.

## One-use End trial

Leave `legacy-trial: false` for normal practice. To test the ending on a disposable server, set `legacy-trial: true` in `plugins/Absolute/config.yml` and restart with `absolute_lab` as the primary world. The setting affects the completed vessel on every visit to the dedicated End stage, including ordinary End practice.

1. Follow the End instructions below. In step 3 use `/absolute rehearsal legacy` in place of `/absolute rehearsal end`. Only the configured vessel with `absolute.lab` can start.
2. Enrol all fighters first. Typing `ABSOLUTE` with Axiom ready reserves the attempt and closes trial registration. An operator can check `/absolute legacy status`. Resetting before the trigger leaves it unused.
3. A reset or vessel disconnect after activation interrupts the attempt. After an interruption or wipe, once idle, an operator can run `/absolute legacy recover` to let that same UUID start again from the beginning. A restart with an active record also requires recovery.
4. The first aftermath tick locks the trial, even if an operator used the finale shortcut. Reward messages follow four ticks later. If interrupted after the lock, check `/absolute history` and `/absolute claim` back in the lab. Completed records cannot be recovered. The vessel loses four maximum HP in the End stage, leaving eight hearts at vanilla defaults. Other modifiers still count. Leaving the stage removes the penalty without healing lost HP.

The lab record lives in `plugins/Absolute/rehearsal-only/end-trial.txt`. Keep it with its lab backup. A missing file means a fresh trial. A malformed file or mismatched lab UUID disables the trial. For a clean repeat, use a separate disposable server copy. Disabling the setting suspends the effect and preserves the record. All trial records and keepsakes are confined to the test server.

### Party defeat

Use `/absolute status` to check remaining fighters, deaths and withdrawals. A solo test with no fighters cannot wipe. With a party, combat continues while at least one fighter remains. Losing everyone to confirmed combat deaths records `WIPE`. The vessel returns home without a curse or completion lock. A disconnect, withdrawal or death before combat counts as a withdrawal. If the roster empties with any withdrawals, the result is `INTERRUPTED`. A failed transfer can also interrupt the trial. Both outcomes require an operator decision before retrying.

Simulated hits never count as deaths. Opt-in ability damage still reserves one heart before server modifiers. Use disposable accounts and equipment for actual death tests. Keep the lab landing area clear of mobs. A player who dies on stage should return to the saved lab position after respawning.

### Sanctuary and encounter history

After a one-use trial, return to `absolute_lab`. Run `/absolute history` to see up to ten recent results, newest first. This includes normal interruptions and wipes. The date uses UTC. Duration counts encounter ticks at 20 ticks per second and excludes paused transfers. Damage sums actual boss HP removed. Remaining fighters exclude deaths and withdrawals. Older saves and abrupt process failures have no reconstructed statistics.

After victory an operator with `absolute.lab` can stand at the centre of a clear nine-block-wide space and run `/absolute monument`. Step back to see the suspended light, seven pillars and inscription. Each disabled pillar has an obsidian cap. The rest have amethyst caps. Repeating the command moves the monument. It fades after 60 seconds of server time. Resetting clears it immediately. The record persists and the command can rebuild the display after restart.

Use `/absolute achievements` for personal honours. These are plugin titles shown in chat. They are recorded only on trial completion, including runs using the operator finale shortcut. They confer no permissions or abilities.

| Honour | Requirement |
|---|---|
| Witness to Creation | Be the vessel or on the roster at awakening |
| The Seven Seals | Remain enrolled at victory after the group disabled all seven pillars |
| Defier of Gravity | Remain enrolled, deal boss HP damage and reach Gravity or later as a party |
| Beyond the End | Remain enrolled after the party completed the Null Realm crossing |
| Outcome Accepted | Finish as a surviving fighter |
| Survivor of Absolute Zero | Survive as an enrolled fighter and be inside a shelter when the strike reaches you |
| The Fall of Divinity | Be the vessel at completion |

### Claiming the two keepsakes

Only a completed one-use trial assigns rewards. Once the rehearsal is idle, return to `absolute_lab` and run `/absolute claim`. Keep one storage slot open. A full inventory leaves the claim pending. The claim follows your player UUID across restarts. Ordinary practice, interrupted trials and wipes issue nothing. Completed records from older builds stay locked and receive no retroactive items.

- **Shattered Axiom** goes to the vessel. It cannot trigger another awakening.
- **Heart of Creation** goes to one surviving enrolled fighter with the most actual boss HP removed by melee or arrows. Blocked hits and simulated damage taken do not count. Equal totals use the first UUID in ascending text order. If nobody qualifies, no Heart is created.

Install the matching pack and enable `shard-pack` for the custom models before claiming. The fallback items are an echo shard and prismarine crystals. Both keepsakes are cosmetic, transferable and subject to ordinary item loss and crafting. Losing a claimed item does not reopen the claim.

An operator can inspect owner UUIDs, serials and delivery state with `/absolute legacy status`. Back up the lab record together with player data. If delivery stops at `ISSUING`, keep the original item in the recipient's inventory and repeat the claim. The plugin checks the serial before confirming. If it cannot find that item, delivery stays paused for manual inspection. Do not delete the record to retry.

## How the dragon replacement works

The rehearsal puts a human player in charge of the boss encounter. The vessel keeps their own appearance and controls the attacks. The plugin runs the boss health bar, phase changes, pillar objectives and finale. At 25% HP the enrolled party crosses into the Null Realm. At zero HP the refusal starts a survival challenge. The last 25 seconds are Absolute Zero.

The dedicated stage has no dragon. A normal stronghold portal still leads to the normal End. For the planned live event, enrolled players would enter the event arena while the vessel is ready, then regain normal End access after the fight. The portal handoff, vanilla progression, rewards and permanent consequences still require production testing. Keep the normal End and its save data intact.

## Walk into the End rehearsal

Run `/absolute end create` before inviting fighters. This opens both disposable stages and requests the six chunks covering the landing pads and the gap between islands. Wait for **End rehearsal ready**. The earlier **End stage open** message means preparation is still running. If checks time out after 600 ticks or fail, inspect the lab and retry the same command. Repeating it during preparation does not start another load. The plugin checks landing safety again before the fight and at the crossing.

1. After the ready message, an operator in `absolute_lab` should stand on a flat stone floor with a clear five-block-wide area and run `/absolute end gate`. This marks a temporary entrance without changing blocks.
2. The configured vessel runs `/absolute end enter`, then `/absolute rehearsal end` on the central pad. Hold Axiom to keep the ring visible in the lab.
3. Fighters stand inside the white ring and hold sneak for one second. If several qualify together, the gate admits one fighter per tick in queue order. Keep sneaking until you arrive. Release sneak or leave the ring to cancel. If entry is blocked, release and try again. A successful crossing enrols you with simulated hits and faces you toward the altar from about 22 blocks away. Use `/absolute leave` to return. The usual Minecraft hazards still apply.
4. Use `/absolute status` to confirm the fighter count before typing `ABSOLUTE` as the vessel. This closes the ring, cancels waiting entries and begins the transformation. Reset also clears the entrance. Place a new one for the next run.

This ring only runs during the ordinary End rehearsal. Use the manual route below for spectator access, real damage opt-in or legacy trials. The ring does not replace stronghold portals. Entering this stage can grant and announce the vanilla “The End?” advancement on the test server. Release sneak before using `/absolute leave` so you do not start another crossing when you return to the ring.

## Playing the End boss

Use a separate lab server with disposable inventories. Start with the lab setup below and keep all nine vessel hotbar slots empty.

1. An operator runs /absolute end create and waits for End rehearsal ready. The plugin requires absolute_lab and creates its own absolute_end_stage world. It refuses an existing unmarked folder.
2. Each player stands on solid, level lab ground and runs /absolute end enter. Move off the centre after arriving so the vessel has room. The island is centred at X 256.5, Y 81, Z 0.5.
3. The configured vessel stands within two blocks of the centre and runs /absolute rehearsal end. Fighters use /absolute join for simulated hits. Survival fighters who want real ability damage must instead run /absolute join damage before enrolling. An already enrolled fighter must leave and re-enter to change modes.
4. Hold Axiom and type ABSOLUTE. The vessel uses the scaled boss HP bar. Fighter hits advance the phases. At 25% boss health the party travels to the Null Realm.
5. Use /absolute leave to withdraw, /absolute end exit to leave the stage, or /absolute rehearsal reset as an operator to return the enrolled party to its original lab blocks.

Real ability hits request up to 6 HP per hit and reserve 2 HP before server damage modifiers. The public scoreboard still shows the full simulated value. With `/absolute join damage`, each hit reports your immediate HP loss and absorption used. At the end you receive private totals for those ability hits. Healing between hits does not subtract from the totals. At or below 2 HP the plugin skips the damage request. Armour, resistance, absorption, immunity frames and other plugins can change the result. The ability uses a single armour-sensitive damage source with no attacker attribution. It does not award a melee hit to the vessel. Ordinary PvP, hunger, falls and other hazards still apply. The rehearsal does not reimburse lost health or durability. Use test gear. No real ability damage is enabled in the other rehearsal modes.

The plugin cancels dragon spawn events only in its own End stage. It does not remove a dragon from an existing world, complete a vanilla dragon battle, create an exit portal or issue vanilla rewards.

## Lab setup

1. Set level-name=absolute_lab on the test server before generating the world. Use a flat open area with at least 40 blocks of clear ground and PvP enabled for sparring.
2. Place the rehearsal JAR in plugins and restart. The default LeSqid account needs absolute.lab (defaults to op). Use survival mode. The world must already exist.
3. Optionally load Absolute-Shards.zip on every client and set shard-pack to true in plugins/Absolute/config.yml before restarting. The pack includes seven Axiom models, eight original texture tiles, eight ornament models and an orbiting shard model. Replace any older Absolute-Shards.zip first. Keep the flag off for vanilla item stand-ins.
4. Bring a bow and ordinary arrows for a fighter. Face the intended Energy pillar location seven blocks ahead. Empty the entire hotbar. Use /absolute rehearsal start. Hold the supplied Axiom. Fighters within 40 blocks use /absolute join.
5. Type ABSOLUTE in chat. Stand still on level ground for the 20-second intro. Leave six blocks of air above the floor. Watch the seven shards accelerate into orbit in sequence and settle into the slower combat orbit. The seven stones rise in a wave and settle in reverse order. No terrain is changed.
6. Left-click air for Lance, right-click for Pulse, sneak-left for Dominion and sneak-right for two seconds of Reflection. Aim horizontally. Lavender particles mark the warning and white marks impact. Cooldowns appear in the action bar. Solid cover stops straight attack lanes at beam height. A second line check protects fighters behind off-centre cover. Radial Pulse keeps its original jump counter.

Scored ability impacts open with three white sparks, show the authority colour and shrink to embers over six ticks. Shielded hits use their own cyan arc.

**Shield timing**

Raise your shield before the white impact flash. Face within 60 degrees of the incoming Lance or Dominion beam. For a redirected Lance, face the beam coming out of the exit gate. Moving gold marks trace the edges of the incoming lane, 1.15 blocks either side of its centre. They stop at impact. A cyan arc, a shield sound and a prevented-damage message confirm a block. It prevents both the score and the opt-in hit for that fighter only. The beam continues down the lane. Side and rear hits still count. Shields do not stop Pulse, time echoes or Absolute Zero. Use the shelter rings for the finale.
7. Fighters swing at the glowing amethyst cube from within four blocks three times, at least 0.6 seconds apart. Their melee and arrow hits against the boss should then remove 25 simulated HP instead of 10. A guarded arrow scores four simulated damage against the shooter. Check /absolute status. Depleting the vessel’s HP starts the finale.
8. Use /absolute leave to exit or /absolute rehearsal reset to clear. The boss leaving the world, disconnecting or moving beyond the practice radius ends the run. Rehearse again to check cleanup.

Practice counts simulated boss HP and attack scores. Ordinary hazards, unrelated PvP, inventory consumption and other game events still apply. Use only enrolled fighters in the test area. Recovery covers practice controls and return positions only. The vessel inventory is locked during practice. No swords, health or items are awarded on completion.

## Reading combat impacts

A short coloured burst marks a scored hit at the fighter's position. It can appear for simulated hits even when health stays unchanged. Shelter prevention skips the burst. The action bar still reports the score or health loss. Absolute Zero retains its own strike sequence.

| Source | Effect |
|---|---|
| Energy | Gold sparks spread out and fall |
| Gravity | Violet points pull inward |
| Matter | Green fragments rise to staggered heights |
| Space | A cyan diagonal cut sweeps across the target |
| Time | A pale gold arc runs backwards |
| Dimensions | A pink spiral turns around the target |
| Causality | Two red strands converge |

Only the vessel and enrolled fighters within 16 blocks of the hit see the extra particles. Each burst draws four sparks per tick from contact through tick six. A viewer sees at most three bursts per tick, for a maximum of twelve hit sparks per tick. Their own nearby hit takes priority. A new hit on the same target replaces the previous burst. Warnings, damage and scoring run independently.

Use `/absolute profile clear` before a test, then `/absolute profile` during combat. The impact counter reports individual particle sends since the last clear. It excludes warnings and ambient effects. The peak particle counter combines world particle calls and individual impact sends.

## Build

Use JDK 21 and ./gradlew clean build (gradlew.bat clean build on Windows). Outputs are in build/libs. For an offline dependency build after Gradle is installed, add -PpaperLibs=/absolute/path/to/paper/libraries pointing at the extracted Paper 1.21.11 dependency directory. Check docs/PROGRESS.md for validation limits.

## Gravity practice

Use an empty, level field with no drops or ceilings. Only enrolled fighters are moved. After awakening, slots 1–7 select Energy, Gravity, Matter, Space, Time, Dimensions and Causality. Slot 8 uses Step while standing and shares its cooldown with Space. Slot 9 cues the finale warning. The boss bar shows the selected authority. The projectile barrier persists if you switch back.

| Gravity control | Expected result | Cooldown |
|---|---|---|
| Left | Aim at the ground up to 25 blocks away. A 7-block field pulls after 1 second. Crouch to resist. | 8 s |
| Right | Warn within 16 blocks, then briefly launch grounded fighters after 1 second. Jump to dodge. | 16 s |
| Sneak + left | Aim up to 30 blocks. After 1.6 seconds a 10-block well pulls for 2.4 seconds. Anyone within 3 blocks at collapse scores 8 simulated damage. | 28 s |
| Sneak + right | Face an archer. For 3 seconds block arrows within 60 degrees to either side. A shot from behind should still drain simulated HP. | 18 s |

Aim down toward the floor to place fields close to you. Horizontal aim uses maximum range. Practice uses real velocity. Ability damage is simulated unless you explicitly join the End rehearsal with damage enabled. Minecraft environmental damage and normal physics still apply. Avoid walls, cliffs, lava and holes. End with /absolute rehearsal reset and retry to check cooldowns and display cleanup.

## Matter practice

Select slot 3. Left-click air with Axiom to raise nine display blocks from a patch four blocks ahead. The ground stays intact. After 1.2 seconds the formation is READY. It orbits the casting position for up to 15 seconds. Only one formation can exist at a time.

- Right-click to fire Arsenal. The shot starts at your new position, along your horizontal facing. Lavender lines mark the staggered fan. Each fighter takes at most 7 simulated damage per volley. Stand in a gap or dodge sideways.
- Sneak and right-click while READY to assemble Bastion three blocks ahead. After 0.6 seconds it absorbs up to three registered arrow hits on the boss for up to six seconds from cast. Flank it. Cover uses a straight line between the shooter's current eyes and the boss at impact. It cannot stop ordinary projectiles passing through the displays or prevent walking through.
- Sneak and left-click while READY, firing or shielded to recall the formation. The pieces return to the original patch over 1.2 seconds. An expired or spent formation returns automatically.

Cooldowns are 8 seconds for Disassemble, 12 for Arsenal, 18 for Bastion and 25 for Recall. A rejected cast does not spend a cooldown. Try resetting during each animation and verify all nine blocks disappear. Use flat terrain without obstructions. Wall interception and the volley are approximations and require client testing.

## Space practice

Select an open flat arena at least 80 blocks across. Select slot 4. Test only in absolute_lab. Step and Exchange really move players. This prototype checks supported floors, world border, loaded chunks, arena radius and two air blocks of clearance. Use grass blocks, stone or dirt. Avoid other teleport plugins during testing.

| Control | Ability | Rehearsal check |
|---|---|---|
| Left | Spatial Step | Face level ground. The landing ring appears roughly 16 blocks forward at a block centre. Stay grounded for 12 ticks. Block the landing with stone during the warning to test cancellation. Cooldown 5 s. |
| Right | Reality Severance | A 35-block floor seam opens after 28 ticks and scores six simulated damage. Move sideways out of the lane. Cooldown 14 s. |
| Sneak + left | Folded Horizon | Two rings last eight seconds. Select slot 1 and aim Lance through the near gate. The second segment crosses from the offset exit toward the original axis eight ticks after the first. One use, 20 s cooldown. |
| Sneak + right | Spatial Exchange | Aim directly at a grounded enrolled fighter within 20 blocks. After 30 ticks swap positions. Break sight, jump or leave range to cancel. Cooldown 22 s. |

Cooldowns start when a valid cast is armed. Step and Exchange check again at resolution. The horizontal beam must cross the near ring inside its ellipse, from either side. A miss continues straight and leaves the gate available. Blocking the entrance before impact or filling the exit during the warning cancels the second segment. Each Lance segment scores separately. No actual terrain is cut. Verify interrupted casts, a moving target and reset during each warning before relying on this behaviour.

## Time practice

Select slot 5 for Time. Use the same flat lab as Space. Fighters must use /absolute join.

| Control | Ability | Expected behaviour |
|---|---|---|
| Left | Temporal Suspension | Leave the 15-block warning ring within one second. Grounded fighters still inside are held for 1.5 seconds. They can look around and leave. Up to 32 airborne arrows fired by enrolled fighters inside the field have velocity held and then restored. Cooldown 20 s. |
| Right | Personal Rewind | Stand on valid floors for five seconds, move, then cast. After a 0.8 s marker return to the oldest safe pose sampled 3–5 seconds before the cast. Heal at most 60 simulated HP. Cooldown 30 s. |
| Sneak + left | Echoes of Time | Cast Energy Lance and let it fire. Switch to Time within ten seconds and within 25 blocks of its origin. Replay the last eligible lane or pulse at its original location after 1.5 s. Maximum range 25 blocks, three simulated damage per fighter. Cooldown 18 s. |
| Sneak + right | Temporal Acceleration | Movement speed increases by 40% for four seconds with a white trail. Cooldown 20 s. |

Verify a reset during each effect. Confirm normal speed and movement return, held arrows resume if still airborne, and no delayed attack or blink occurs. Try blocking the rewind marker after casting. The cooldown is spent but the blocked landing must prevent healing and movement. Arrows remain subject to vanilla collisions. Suspension is a brief movement constraint, not a world pause. No inventory snapshots are used.

## Manual Null Realm practice

Use a private rehearsal server with absolute_lab as its primary world. Finish any current practice before entering. Do not use the live End.

1. From the console or an account with absolute.lab run /absolute realm create. This generates absolute_null_realm on first use. Wait for the six landing points to be verified.
2. Each player stands on level grass or stone in absolute_lab and runs /absolute realm enter. The centre connects to four floating islands. Use the bridges and avoid the edges.
3. LeSqid starts /absolute rehearsal start from the centre with an empty hotbar. Fighters run /absolute join. Hold Axiom and type ABSOLUTE. Select slot 6 for Dimensions.
4. Finish with /absolute rehearsal reset. Each player uses /absolute realm exit to return to the lab. Reset alone keeps you in the arena. Entering or leaving the world as the vessel ends the current practice.

| Control | Effect | Counterplay |
|---|---|---|
| Left | Dimensional Rift links the centre to the north island for six seconds. | Crouch at either end to cross once per cast. |
| Right | Exile sends a targeted grounded fighter up to 20 blocks away to the east island for eight seconds. | Walk to the glowing goal for an early return. |
| Sneak + left | Realm Fracture flashes three alternating sets of lanes over 22 blocks. | Leave the marked lanes before each flash. Each hit scores five simulated damage. |
| Sneak + right | Null Sanctuary creates a three-block-radius ward for five seconds. | Three registered attacks break the ward. The boss has to stay inside to benefit. |

The world folder marker identifies a practice world to reload. Players leaving during Exile should check their return on reconnect. The plugin stores the lab block position on the player and looks for safe ground near spawn if that block becomes unsafe. This is practice recovery only. Verify with disposable inventories. No production crash journal, automatic raid transfer, gateway rewards or live End changes.

## Combinations and Causality

Select the first slot, press F, select its partner and click within three seconds. Either order works. F again cancels. An invalid pair or missing replay costs no cooldown. Once the window expires the next click is a normal cast. Successful combinations share a 25-second cooldown.

| Slots | Combination | Fighter response |
|---|---|---|
| 1 + 2 | Event Horizon | After a 1.8-second warning, the white wave expands from 2 to 16 blocks over three seconds. Move between the green rays as the opening turns a quarter circle, or run beyond 16 blocks. Each fighter can score 6 once. |
| 1 + 4 | Reality Severance | Avoid the eight-block approach and the offset 22-block exit. They fire at 1.6 and 2.4 seconds and share one hit per fighter. |
| 1 + 6 | Astral Rupture | Count the marks above the paired rifts. One, two and three marks mean the lane fires at 1.6, 2.3 and 3 seconds respectively. The rim turns white 0.6 seconds before firing. Move between lanes or behind solid cover. Each beam can score 6 once per fighter. |
| 2 + 3 | Celestial Collapse | Loose stone gathers for 1.5 seconds. The vessel can redirect once. When the target locks, leave the five-block circle within 2.5 seconds. |
| 3 + 4 | World Fracture | Avoid a 24-block simulated seam after 2.5 seconds. Debris splits outward in a travelling wave. White marks the safe crossing 10–14 blocks ahead. No terrain changes. |
| 4 + 5 | Temporal Displacement | Leave three-block circles at up to six positions recorded 3–5 seconds ago. With no history, a practice target appears eight blocks ahead. Overlap counts once. Three-second warning. |
| 2 + 6 | Prison of Infinity | Sneak to resist the inward pull. Aim at a white exit within four blocks and swing twice at least 0.4 seconds apart. Follow the opened lane. Fighters still caught at expiry score eight simulated damage. |
| 3 + 5 | Perfect Reconstruction | Watch fragments retrace the last World Fracture in reverse for two seconds. Changed block types are skipped. Follow the white path for eight seconds of shelter from simulated hits. Without a recorded seam, a 24-block practice path appears straight ahead. Stay within two blocks of the centre line. |
| 3 + 7 | Forgotten Monument | Six pillars assemble eight blocks ahead of the caster. During “Forming” you are still exposed. When “Shelter” appears, stay within three blocks of the centre. Protection ends when the timer disappears, even while the stones are falling. |
| 5 + 7 | Paradox | First fire a normal lane or pulse. Within ten seconds replay it from its original position with a two-second warning. Dodge the same lane or jump the pulse. Combination attacks cannot replace the recording. |

The prison, path and monument take two seconds to form and last eight more seconds. Stay within two vertical blocks of the effect. Path and monument protection applies to simulated attack scores only. The prison uses a local six-block ring, with no dimension transfer. No terrain edits occur. Test on open ground with room to move. The refusal clears these effects. Any new structures also clear at 25 seconds remaining.

To check cleanup, reset during an active prison, start a new rehearsal and confirm both exits require two hits again. For shelter testing, cast Lance through a fighter inside the monument, then retry after expiry. Confirm only the second hit adds to their score. Repeat outside the white ring to confirm both hits count. Reset while the pillars form and check that the timer and all 18 pieces disappear. The pillars have no collision.

During the last six seconds of awakening, watch seven lights spiral inward. After awakening, switch slots and check the halo trail changes colour. With the pack enabled, the selected slot shows Axiom while the other slots keep vanilla icons. The shard pack is optional.

On slot 7, right-click to absorb half of each incoming hit rounded down for three seconds, up to 50 total, then fire a counter from your original position. Sneak-left replays a recent lane or pulse from your current position. Sneak-right marks a Verdict zone for 2.5 seconds. Outcome Rejected is automatic.

## Testing the finale

Use /absolute rehearsal finale with absolute.lab during combat to start the three-second refusal before the timer, or fight to zero simulated HP. Try the command twice and verify the timer continues. Normal combat lasts another 35 seconds. Slot 9 then becomes selected. Click once to sound the warning before the swing prompt. When “Swing now” appears at 51.5 seconds elapsed, left-click in slot 9 within one second to drop the blade. If you miss the cue the blade drops automatically at 52.5 seconds. Both releases keep the same impact time. Fighters should gather within four blocks of the altar at ground level. In the Null Realm, each satellite island also has a shelter at its centre. The action bar shows an arrow relative to your facing and the distance to the ring edge. Stay on the paths and watch for “Sheltered” in green. If you are too high or low, return to ground level. Check your position until the wave passes you. At 53 seconds the wave expands for seven seconds. Exposed fighters receive 20 simulated damage once. Check the scores, empty hotbar and original selected slot after cleanup. Repeat with a manual reset mid-countdown. All timings assume 20 TPS.

## Reality Stability

The boss bar shows stability separately from HP. Each successful combination spends 18 points. Skills with cooldowns of at least 15 seconds spend five. Recovery starts after eight seconds without spending and restores one point every two seconds. At 1%, combinations pause until recovery. Basic attacks remain usable. Try a reset and verify the next run begins at 100%.

The halo starts to drift at 75%, fractures at 50%, turns crimson at 25% and becomes unstable at 10%. Aethros sends text warnings once per threshold per run. During the finale, normal costs and recovery stop. The remaining meter drains to zero at the strike, 53 seconds in. The 35-second input lock still applies.

## Axiom model checks

The included Axiom-States.png shows the geometry from the front. Test both hands in first and third person on a client with the updated resource pack enabled. Without every viewer loading the pack, leave shard-pack disabled.

| Moment at 20 TPS | Model |
|---|---|
| Before activation | Dormant |
| 2 seconds into awakening | Resonating |
| 4 seconds | Fragmented |
| 17 seconds | Awakened |
| Stability reaches 25% or below | Unstable |
| 25 seconds left in the finale | Absolute |
| 7 seconds left, at the strike | Broken |

Watch the two incomplete rings turn in opposite directions from 10 seconds into awakening. The title appears at 20 seconds. The broken blade is a temporary rehearsal state. Reset should remove it and the next run starts dormant. The Gradle generateAxiom task builds the geometry, textures and preview from src/pack/java/AxiomPack.java.

## Before the reveal

The End court builds up to two pieces per tick over at least 46 ticks. If the first piece takes 2 ms or more, the next waits until the following tick. Seven paths spread out from the altar together. Once the floor is complete, the pillars and their crowns appear. The first enrolled fighter starts a four-second gathering delay once the court is built. Over the next eight seconds, seven paths light up in turn, each with a short directional sound. Their lights rise and converge above the altar. The vessel receives a private cue when the sequence ends. The altar stays quiet until you choose to act. Late arrivals do not replay the sequence.

Speak to the party in your own words. No dialogue is sent on your behalf. Hold Axiom and type `ABSOLUTE` to begin whenever you want, including during the sequence. The boss bar appears on activation. If everyone leaves before the sequence finishes, the next group starts fresh.

Set `gathering-delay-seconds` in config.yml to 0–600 to change the wait, or -1 to skip the sequence. Existing configs default to 4. The gathering uses built-in effects on the Players channel and respects `cue-volume`. The encounter never starts automatically.

## Reading the End arena

From the entrance, follow the broken dark paths inward to a seven-sided gold altar. The vessel’s starting direction points at Energy. Each path leads to a suspended obsidian shaft with a different crown. Look for the fork (Energy), stacked bars (Gravity), stepped cubes (Matter), twin uprights (Space), hourglass (Time), offset diamonds (Dimensions) and converging tips (Causality).

When combat begins, the inlays along the active path and the crown turn gold while charging and white when the objective opens. Aim at the glowing amethyst target below the shaft. A successful strike briefly turns the inlays purple. A disabled pillar leaves cracked stone along its route.

The gaps are visual. The floor stays intact and you can shoot and walk through the scenery. Only the End rehearsal uses this overlay. The separate Null Realm keeps its own island layout.

## Seven pillar circuit

Use a flat area with overhead clearance. Seven display pillars appear seven blocks from the altar. Follow the particle trail from the altar to the active objective. The action bar shows the task and any countdown. Obsidian means idle, gold means charging, glowing amethyst with white particles means vulnerable, a sea lantern confirms a hit, and cracked bricks mark completion. Swing within four blocks with a clear view of the core. Allow at least 0.6 seconds between valid hits. The next pillar charges for two seconds.

| Order | Fighter objective |
|---|---|
| Energy | Interrupt the conduit three times. Incoming hits against the vessel increase from 10 to 25 simulated damage. |
| Gravity | Fire ordinary arrows through the floating core four blocks above the ground twice. Wait for it to glow before shooting. |
| Matter | Hit the core and wait two seconds for it to rebuild before hitting again. |
| Space | Hit the first seal, follow the core across the pedestal and hit it again within six seconds. |
| Time | Hit during three white pulses. The core alternates one second open and one second closed. |
| Dimensions | Sneak and strike the three successive fracture positions. |
| Causality | Two enrolled fighters strike within four seconds. With only one fighter enrolled, that fighter can strike twice. |

Each completed pillar adds 50% to future cooldowns for skills in its school. Existing timers and combination cooldowns stay unchanged. Expired windows reset only that pillar. Pillars are optional during rehearsal and stop accepting hits at the start of the finale. Check /absolute status for the completed count. Reset and restart to confirm the circuit begins at zero.

## Optional health-based rehearsal

Use /absolute rehearsal phases in place of /absolute rehearsal start, then hold Axiom and type ABSOLUTE as usual. Standard practice still unlocks all seven authorities immediately. In phased practice each unlock stays available after healing. Locked attempts spend no stability or cooldown. Combinations require both schools. The finale unlocks all schools until its existing input lock. Pillars remain independently available. To practise Dimensions inside the Null Realm, enter the realm before starting. In phases mode Phase VI does not move players automatically. Use journey mode for automatic transfer.

| Phase | Vessel HP for 0–5 fighters | New power |
|---|---|---|
| I | 800 | Energy |
| II | 680 or below | Gravity |
| III | 560 or below | Matter |
| IV | 440 or below | Space and slot 8 Step |
| V | 320 or below | Time |
| VI | 200 or below | Dimensions |
| VII | 80 or below | Causality |

## The final ten percent

At or below 10% HP the boss bar turns red. Select slot 7 to use Causality. In the Null Realm, look north and up. The black eclipse separates into seven orbiting fragments, exposing a magma core. Its sparks reverse direction. These are visual cues. Keep fighting and follow the active pillar objective.

At zero HP the eclipse starts closing immediately, even if the fragments were still separating. The gold rim returns on the first heartbeat. After the three-second refusal, the purple bar counts down 60 seconds of survival. This sequence adds no damage or extra survival time.

## Ground effects

To redirect Celestial Collapse, select Gravity (2), press F, switch to Matter (3) and left-click. While the fragments gather, turn and right-click once with either slot selected. The ring moves 14 blocks from the original casting position along your new horizontal aim. If you skip the redirect it stays at the original target. The landing point locks at tick 30. Impact occurs at tick 80 and scores 10 on fighters inside the radius and within two blocks vertically.

For World Fracture, select Matter (3), press F, switch to Space (4) and click. During the 50-tick warning, move onto the white bridge 10–14 blocks ahead or get more than two blocks to either side. The hit check resolves once at the end of the warning. The following ripple moves along the seam without further hits.

Test World Fracture (3 + 4) or Celestial Collapse (2 + 3) over level grass blocks, dirt, stone, end stone, blackstone, deepslate or polished deepslate. At most 24 temporary fragments are active at once. Collapse gathers fragments from near the caster and replaces them with landing debris on impact. Impact debris settles over four seconds. The white bridge is excluded from the seam effect. The vessel and enrolled fighters see cracked tiles. Collision and world blocks stay unchanged. Cleanup refreshes the viewer from current server block data. Test leaving mid-effect, resetting, joining late and triggering the finale lock. No permanent block edits or crash recovery journal are included.

## Journey • automatic Phase VI transfer

Start in absolute_lab with /absolute rehearsal journey instead of /absolute rehearsal start. This prepares the realm and enables health-based progression. Enrol with /absolute join before the transition. Maximum party size is one vessel and 48 fighters. Hold Axiom and type ABSOLUTE.

At 25% simulated HP or below, the encounter clock pauses and a seam opens for three seconds. Stand on clear, flat grass blocks or stone. Dismount before the seam closes. Each participant needs an unobstructed return spot and a clear landing pad. New joins close at the seam. The plugin preloads the arrival area and saves return files in plugins/Absolute/returns on a background worker. The party waits for every save before the first teleport. Fighters move one per tick, with the vessel last. Movement pauses during staging. Combat resumes after all arrivals are checked. A failed check or teleport ends practice and attempts to return anyone who moved.

HP, scores, stability, cooldowns and pillar progress carry over. Active attacks, temporary movement effects, recorded hazards and time history clear at the seam. Look north and up for the eclipse. During the finale, shelter in any of the five white rings. The completion, reset and leave paths attempt to return transferred players to the lab. If the original spot is blocked, the plugin looks for a safe floor near lab spawn. A player logging back into the realm also gets a return attempt. If blocked, clear lab spawn and use /absolute realm exit.

Test a full run, a reset after arrival, a disconnect and a blocked pad separately on a disposable server. Only return positions persist. A server restart does not resume combat or restore a complete inventory snapshot.

## Outcome Rejected • effects and timing

Replace the previous Absolute-Shards.zip on every participating client. For the original sound effects, set custom-sfx: true in plugins/Absolute/config.yml and restart. Keep shard-pack: true for the custom sword models. The flags are independent. Leaving custom-sfx off uses vanilla cues. Set cue-volume between 0 and 1 for the seven cast, two crossing and six finale cues. Existing configs default to 0.7. The Players audio slider affects these cues.

At zero simulated HP, the health bar hides and pending hazards clear. Two heartbeat cues play at 0.75 and 1.9 seconds. The seven shards spread and return. At three seconds the refusal title appears and the full 60-second survival timer begins. At 25 seconds remaining, input locks except for the warning cue. The shards spiral upward and align into one blade at 15 seconds remaining. The impact at seven seconds remaining is automatic. Reset during the introduction or countdown to test audio and display cleanup.

All fifteen effects use original procedural synthesis, without music or external samples. Editable source is in src/pack/audio/render.py. Gradle decodes the included Base64 Vorbis files without requiring Python or FFmpeg. Regeneration uses Python, NumPy, SciPy and FFmpeg with libvorbis.

## The Fallen Absolute • eight-second ending

After the survival timer reaches zero, watch the seven pillar cores go dark one at a time. Each core releases a shard that arcs back to the altar. At 2.8 seconds the seven shards meet above the altar and the broken blade drops. At 3.8 seconds it lands and its name appears. The Fallen Absolute title follows at 4.8 seconds. Ordinary practice shows eight cosmetic hearts. The one-use trial tells the vessel whether the two-heart penalty is active here or applies on returning to the End stage. Outside the one-use trial, health, attributes, rewards and activation rights stay unchanged. The scoreboard appears at eight seconds. For a party returning to the lab, fighters leave one per tick and the vessel leaves last. With 12 fighters, allow 13 more ticks (about 0.65 seconds at 20 TPS) before starting again. If a landing is blocked, follow the return prompt. A manual reset should cancel the ending and remove all remaining shards and the blade immediately.

The six new effects use distinct heartbeat transients, a metal catch, seven approaching fragments, a stone pressure wave and a blade settling against rock. Use the resource pack in this release for the complete set. The default custom-sfx setting is false.

## Performance controls

Use an account with absolute.lab or the server console. Run /absolute profile during rehearsal or after reset for the most recent 1,200 scheduled updates. /absolute profile clear starts a fresh sample. Starting a new rehearsal clears previous data. This measures the scheduled update, excluding separate event handlers. Server time comes from Paper's end-of-tick event. TPS uses the wall time between the first and last completed sample. Particles count emissions, not received packets. Heap usage is for the whole JVM at report time.

Run /absolute profile bench while practice is idle. This prepares the Null Realm if needed. The test needs an empty realm and cancels if anyone enters it. /absolute rehearsal reset also cancels. Each stage warms up for 40 ticks, then samples 200 ticks. Look in the server log for idle, orbit and overlap results plus the cleanup count. The orbit stage moves seven block displays and draws one ring every other tick. Overlap uses 31 displays and seven rings. All three stages keep the same four chunks loaded. Use a separate playtest with actual clients to measure combat, network load and rendering.

## Group scaling

Combat locks maximum HP when the 20-second awakening ends. Only enrolled, living non-spectator fighters count. The vessel is excluded. Bring up to 48 fighters. Practice uses 800 HP for 0–5 fighters, adds 120 per fighter above five and caps at 3,800 for 30 or more. All health gates use the same percentages. A six-fighter group starts at 920 HP and unlocks Gravity at 782 HP.

Outside the one-use trial, late fighters can join before the finale, except once the journey transfer starts. Adding or losing a fighter never changes the locked maximum. Rewind cannot exceed that maximum. Spectators may watch but do not participate. Use /absolute status to inspect current and maximum HP, and /absolute profile to see the recent peak fighter count.

### Testing interrupted transfers

Use /absolute profile clear just before reaching Phase VI, then /absolute profile after the transfer. The server log reports the number of arrivals, elapsed wait for the return records (including tick scheduling) and slowest individual teleport. During a separate rehearsal, reset after the first fighter crosses. Check the lab, original selected slot and return records after the background queue drains. A failed save or unsafe landing should end the rehearsal without starting combat in the destination. The seam has a 260-tick timeout, including its opening animation.

## Testing cover

Use the disposable flat lab. Face south from the middle of a block. Place one fighter three blocks ahead and a second nine blocks ahead. Build a three-block-high stone wall across the lane six blocks ahead. Keep both fighters still. Look up 45 degrees so the close fighter does not intercept the left-click. Lance follows your horizontal facing.

1. Cast Lance and check each fighter's action bar. Only the closer fighter should see +6.
2. Remove the wall, wait for Lance to recharge and repeat. Both should see +6.
3. Shift the distant fighter one block east. Restore only the eastern half of the wall, leaving the centre lane clear. Repeat both shots to test the edge of the lane.

The seven pillars appear in sequence over the last 14 ticks of awakening. They become interactive on tick 400. If an awakening update takes at least 50 ms, the server log records its tick and elapsed update time. The log excludes client rendering and other server tasks.

## Testing close combat and Folded Horizon

Use free practice. Enrol a fighter and stand two blocks apart. With Energy selected, left-click the fighter to fire Lance. Right-click the fighter to start Pulse. Check for a single simulated score per attack and unchanged vanilla health. A swing animation alone does not represent a direct attack on a player.

For the gate test, face south with the vessel standing at the centre of a block. Move the close fighter aside. Put one fighter nine blocks south of the vessel and another twelve blocks south and four east. Sneak and left-click air with Space selected, release sneak, then select Energy and left-click through the near ring. The second fighter should score +6 and the first should stay untouched. Repeat with a solid block at beam height three blocks south during wind-up, then with a block at the exit twelve south and eight east. Both should prevent the redirected hit. A paired shot consumes the rings even if blocked.

## Returning after an interruption

Start with all nine hotbar slots empty as usual. The rehearsal records which slot you selected before receiving Axiom. After a restart, reconnect to remove tagged practice swords and restore that selection. The encounter stays idle. The plugin does not copy or roll back ordinary inventory items. Use disposable inventories because death, world damage and other plugins can still affect them.

Realm entry records the lab world ID and return block with your player data. Phase VI keeps its separate return files as well. If the original block is unsafe or belongs to a different world, the plugin looks for safe ground near lab spawn. If no landing is possible, clear the obstruction and use /absolute realm exit. Keep the lab, realm, player data and plugin data together when restoring backups.

## Cancelled and redirected returns

If a Phase VI transfer fails, practice stops and the plugin attempts to return each player who crossed. A cancelled return or a landing more than half a block from the requested point leaves a pending checkpoint. This also applies if a second plugin redirected you to another part of the lab.

When the landing is safe and the server permits the move, run /absolute realm exit from the Null Realm or the lab. A pending return must be resolved before you can enter another rehearsal. The command uses the normal teleport event and respects cancellations. An unsafe original position can lead to a safe fallback near lab spawn.

At startup the plugin removes unfinished temporary files named pending followed by digits and .tmp from its returns folder. Keep unrelated files out of that folder. Committed UUID records use .txt. Normal shutdown gives the background writer up to two seconds to finish.

## Checking the awakening

Use a fresh server process for each comparison. Run a normal-speed awakening with the same number of fighters each time. The server log reports how long it took to prepare the stone block state during enable. After tick 199 it reports the slowest scheduled update across ticks 113–199, its tick number and the duration of tick 140. Run /absolute profile just after combat starts to check the whole sequence.

Watch from the side and behind. Look for shards accelerating in sequence, seven rising stones and a smooth change of orbit speed at combat start. To test cleanup, disconnect the vessel about six seconds after typing ABSOLUTE. The partially assembled ring and shards should disappear.

## Vessel ascension

Stand within half a block of the altar where you started practice. Use a flat, solid floor such as stone or grass blocks. Keep six blocks of air clear from your feet upwards across the entire width of your character. Stay on the ground, dismount and turn off flight.

At 20 TPS the awakening lasts 20 seconds. Watch from about eight blocks away, with one observer behind the vessel and another to the side.

| Time | What to look for |
|---|---|
| 0–2 s | Opening cue with the floor clear |
| 2–4 s | Seven coloured symbols draw in sequence, one every six ticks |
| 4–7 s | Fragments separate from the sword hand and accelerate into orbit |
| 7–10 s | Seven strands spiral from the floor toward the vessel. Each has a bright head and two smaller trailing sparks. At 8 seconds the vessel rises four blocks over 36 ticks. The stones follow. The vessel holds at the peak for four ticks |
| 10–14 s | The vessel lands at 11.7 seconds. The rings counter-rotate. At 12.3 seconds seven coloured rays with white tips extend from the shoulder shards |
| 14–17 s | Six curved spans of light connect the seven tips from the centre outward. The outer spans retract first as the crown and mantle settle. Watch from the front and side as the vessel turns |
| 17–20 s | The rays retract and the halo returns at 17.7 seconds. Two visual waves leave the altar at 17.9 and 18.3 seconds. They reach 10.75 and 7.75 blocks. From 18.5 seconds, the seven End court paths and crowns flash gold in turn for half a second. These are temporary display effects. Neither wave deals damage. Combat starts at tick 400 |

Glyphs and waves draw alternating points on consecutive ticks. In a client rehearsal, check the white leading spark on each unfinished glyph and watch both waves for gaps from a side view.

A blocked column skips the lift and keeps the ground effects. If you reset while airborne, the plugin attempts to return you to the takeoff point if it is still safe. It does not grant flight or disable gravity. The lift uses server teleports, so test with your movement and protection plugins before a group rehearsal.

## The Absolute Form

Use the matching Absolute-Shards.zip and set shard-pack to true in plugins/Absolute/config.yml before restarting. Install the pack on each client. With the flag off, vanilla items mark each piece. The Axiom-States.png contact sheet shows the model geometry from the front.

Watch seconds 14–17. Seven crown points spiral into place, followed by the two pauldrons, two floating splinters and the chest seal. These are temporary item displays. They never occupy equipment slots or grant armour points. Existing equipment stays visible and may overlap the ornaments.

Cycle slots 1–7 during combat. Energy pulses, Gravity stretches, Matter steps, Space folds, Time ticks, Dimensions sways and Causality ripples. The two halo rings rotate in opposite directions and weave in depth. A successful cast lifts its crown point up to 0.46 blocks, raises its neighbours and fans the shoulders and splinters outward. The chest seal and halo move in time. The response peaks after four ticks and settles after twelve. Switching slots during the pulse keeps the cast colour until it fades. As boss health falls, the ring develops gaps and the crown wobbles. Outcome Rejected switches the ornaments to fractured models and the halo to white. During Absolute Zero, the crown contracts and the armour fades before the strike.

Check first-person visibility, quick turns, crouching, movement and the view from a nearby fighter. Reset during reconstruction to check that only the temporary displays disappear.

## Authority effects

Install the 0.60.0 Absolute-Shards.zip on each participating client, set custom-sfx to true in plugins/Absolute/config.yml and restart. The seven short effects play on the Players channel. The preview presents one every 1.5 seconds in hotbar order.

| Slot | Authority | Sound | Shape at the cast position |
|---|---|---|---|
| 1 | Energy | Electrical snap and sparks | Gold ring focusing ahead |
| 2 | Gravity | Inward pressure and double impact | Purple circle drawing inward |
| 3 | Matter | Breaking stone and loose chips | Green rising columns |
| 4 | Space | Air tearing | Two blue edges pulling apart |
| 5 | Time | Brass escapement | Yellow dial stepping backwards |
| 6 | Dimensions | Receding bursts of air | Violet twin spirals |
| 7 | Causality | Reversed impact and metal strike | Red crossing lines |

The effect marks an accepted cast. Each complete cast draws nine points per tick for twelve ticks. Try turning immediately after casting. The shape should stay aligned with the original aim. Watch both edges of Space and both spirals of Dimensions for gaps. An interrupted ability can still fail after that cue. Damage warnings and safe areas retain their original timing and colours. A new cast replaces the previous shape. Sounds are spaced at least 11 ticks apart. For a full test use free practice in the Null Realm, where Dimensions is available. Regenerate only these effects with python3 src/pack/audio/render.py --casts-only.

## The Null Realm crossing

Start /absolute rehearsal journey in the lab and bring the vessel to 25% health. In Phase V the plugin starts loading the destination chunks. At the seam it requests them again if the first load has finished and checks the landing points before transfer. Keep everyone on solid ground. The seam widens over three seconds as sparks draw inward. Seven coloured cracks fan out from its base. On the End stage the corresponding crowns and path inlays go dark in sequence. The cracks do not change blocks or deal damage. The action bar reports progress if the crossing takes longer. Each player crosses after all return points have been saved. After the vessel arrives, the seam closes behind them over 1.7 seconds as a ring spreads across the centre. Use /absolute status to compare HP, stability, roster and completed pillars before and after the transfer. Combat resumes immediately.

Look north and up from the central island. The 20-block dark disc tilts toward you. Its gold rim uses display entities so it remains visible with particles turned down. Seven coloured groups of sparks sweep around it. Four broken arches drift over the gaps between islands, each a quarter cycle behind the next. Watch one for 12 seconds to see the full movement. Lanterns and loose shards rock independently. They are temporary scenery with no collision. Stay on the bridges. The arches provide no footing or combat cover. Reset removes the scenery without regenerating the world. Manual practice in the realm also builds the scenery once combat starts.

Use this version's Absolute-Shards.zip with custom-sfx enabled to hear the stone seam and wind on arrival. Vanilla sounds play by default. The preview puts the arrival at 3.25 seconds. Actual timing depends on chunk readiness, return saves and party size. Rebuild these two effects with python3 src/pack/audio/render.py --realm-only.

# ABSOLUTE • The Final Authority
## Master development prompt | Paper 1.21.11 • Java 21 • lesqidd/ABSOLUTE

Jae directs the project. LeSqid is the default in-game vessel. Codex leads implementation. Claude Code independently reviews it and may own assigned features. Use the role assigned in the current request. If asked to review, return findings before making edits. If asked to build, begin executing this specification. Treat all initial numbers as configurable design targets until tested.

## 01 — Primary directive

Build a one-time multiplayer raid for an SMP where a real player replaces the Ender Dragon. Players enter the End expecting a familiar fight and find their friend standing at the exit portal with an ordinary sword. They have to learn seven new mechanics together to defeat someone who can rewrite reality. The battlefield heals afterwards. The vessel carries the consequences forever.

Deliver a playable plugin, original resource pack, editable assets, isolated rehearsal environment, recovery tools and evidence from testing. Target ordinary vanilla Java clients with the pack. Preserve the surprise, human control, fair counterplay and safe restoration through every milestone.

## 02 — Development responsibilities

Think through each feature from the perspective of the boss, a nearby fighter, a distant archer and the server operator. Define what each should see, hear and be able to do. Check feasibility, choose the simplest reliable architecture, set acceptance criteria, implement, test, profile and refine. Resolve routine choices independently. Record decisions that affect other systems. Bring Jae specific choices when the answer changes the creative direction or live world.

## 03 — Engineering rules

Keep releases free of placeholder assets, empty abilities and commands that only print success. Preserve unrelated work. Never invent an API, test result, benchmark, asset or review. Never silently drop a difficult feature. Give the closest tested approximation and document the gap. Keep the main server thread free of blocking disk or network work. Bound every collection, simulation and effect. Build and test in isolation. Do not deploy to the live SMP, consume the real transformation or change unrelated plugins without explicit authorization.

## 04 — Validate the target

Inspect the repository and build environment first. Check current official Paper documentation and JavaDocs, Adventure, Java, Gradle and Minecraft 1.21.11 pack formats. Verify item definitions, wearable models, display interpolation, sounds, fonts, pack loading and the dragon fight lifecycle against this exact release. Record source links and decisions. Prefer supported APIs and isolate necessary version-specific code. Justify each dependency. Claim Folia support only after separate verification.

Prototype the hardest client limitations early. Test camera control, held-item movement, sky effects and audio transitions on an unmodified client. Use local geometry, model swaps, sound cues and encounter-scoped movement simulation where appropriate. Document anything that would require an optional client mod. Never make a shader or forced camera sequence essential for survival.

## 05 — Art direction

Give ABSOLUTE an original identity built around the number seven, incomplete circles, suspended stone, ancient instruments and a blade with fractures that follow its geometry. Let sound and stillness announce major attacks. Reserve dense motion for impact. Keep a clear silhouette around the vessel.

| Colour | Hex | Function |
|---|---|---|
| Absolute Black | #07070B | Void |
| Abyssal Violet | #25163D | Corruption |
| Celestial Purple | #9264DB | Authority |
| Ethereal Lavender | #C9AEFF | Edge light |
| Divine White | #F4F1FF | Full alignment |
| Ancient Gold | #D4B478 | Seals |
| Fracture Crimson | #A62D46 | Instability |

Use shape, motion and sound alongside colour. Create original models, textures, sound and music. Keep the block proportions and materials recognizable within Minecraft.

## 06 — Canon

Before the Overworld, Nether or End, a single consciousness called The Origin divided itself into Space, Time, Matter, Gravity, Dimensions, Causality and Energy. The division established the laws of existence and cost The Origin its consciousness.

A scholar called Aethros watched his civilization suffer and believed that reuniting the seven authorities could end death. He forged Axiom to contain them. As the first Absolute he rebuilt cities and reversed disasters. Each miracle erased a little of his memory. When he tried to rewind his own deterioration, the world began repeating its last moments. Gravity reversed. Entire settlements flickered out of existence. The boundaries between dimensions failed.

Aethros sacrificed his place in reality to end the First Collapse. The fragments were sealed in the End and the dragon guarded them. Axiom survived beneath the Overworld. Its sanctuary bears the inscription “He who commands creation shall surrender his place within it.”

LeSqid discovered the dormant blade. Its occasional backward particles, distant whispers and brief pulses foreshadow a second awakening. Opening the End completes the seal’s release. Aethros speaks during the fight because he recognizes his own mistake. His final warning should feel personal.

## 07 — Project architecture

Use a reproducible Gradle Kotlin build with wrapper, plugin metadata, Java 21 toolchain, tests, source assets, pack build tools and separate distribution output. Keep the plugin entry point small. Organize dev.absolute into core, encounter, authority, combat, animation, rendering, physics, timeline, arena, dimension, cinematic, audio, persistence, resourcepack, rehearsal, recovery, configuration, diagnostics, commands and listeners as needed.

Give each encounter an ID and a lifecycle owner for tasks, entities, listeners, player changes and world edits. Separate deterministic combat calculations from Bukkit adapters and visual effects. Test calculations with a controllable clock. Pass immutable snapshots to background work. Validate encounter ID and state before applying asynchronous results. Discard stale callbacks. Make cleanup safe to repeat.

## 08 — Encounter state machine

Use DORMANT → ARMED → GATHERING → INTRO → TRANSFORMING → COMBAT_I through COMBAT_V → REALM_TRANSFER → COMBAT_VI → COMBAT_VII → REFUSAL → ABSOLUTE_ZERO → RESTORING → SETTLING → COMPLETED.

Provide PAUSED and RECOVERY paths from every active state. Define entry guards, inputs, deadlines, effects, exit cleanup, legal successors and durable checkpoints. Serialize transitions. Multiple hits in one tick cannot advance two phases or trigger a second finale. At each threshold clamp overflow and enter the next phase once. Make the transition visible and keep it short.

Reserve a production attempt atomically at awakening. A restart resumes or recovers that same attempt. A technical abort restores participants and leaves an auditable recovery decision. A completed story consumes the lock permanently. Record victory, wipe and technical abort separately. Default a full party wipe to a failed attempt with cleanup, no victory rewards and no automatic reactivation. Provide an explicit operator decision on resuming that attempt. Never confuse a disconnect with a wipe.

## 09 — Identity and activation

Default configuration

    vessel:
      authorized-name: "LeSqid"
      allow-operator-bypass: false
      require-axiom: true
      require-end-world: true
      require-armed-event: true
      one-time-production-use: true

Administrators bind by IGN only. Resolve the authenticated identity internally and guard against reassignment. Validate online identity or trusted proxy forwarding before production. Require a matching persistent Axiom identifier and encounter state. Renaming an item or receiving operator status must never confer authority. Handle dropping, swapping, storing, death and duplicate relics. Keep rehearsal items distinct.

## 10 — Axiom

Build seven states. Dormant appears ordinary. Resonating has hairline illuminated fractures. Awakened reveals the celestial guard and blade. Fragmented separates into seven recognizable pieces. Unstable develops asymmetric cracks. Absolute forms a thin white edge. Broken preserves a permanently missing section.

Model blade, guard, handle and fragments separately. Author pivots so fragments can depart and return to their actual attachment points. Keep first-person aiming clear and verify both hands, third person, dropped item and inventory icons. Preserve editable source geometry, UVs and textures. The sword should be recognizable at a distance and convincing up close.

## 11 — End arena

Scope changes to the configured event world. Preserve prior dragon, portal and gateway progress. Verify control of dragon spawning and completion before arming. Use a dedicated event arena if reliable isolation requires it. Never erase an existing End island.

Design a central altar, seven distinct obsidian pillars, an inactive exit portal, fractured walkways, elevated routes, protected arrival points, floating ruins, ancient inscriptions and an eclipse approximation. Start with pillars equally spaced around the altar and adjust for sightlines and travel time. Leave passable routes for unassisted movement. Give ranged fighters clear vantage points and melee fighters cover. Validate landings, line of sight, escape routes and void rescue.

## 12 — Arrival

Allow a configurable gathering period. Register participants explicitly and separate spectators. Offer a safe exit. Keep the dragon absent within the encounter. Ease out the ambience as the pillars resonate. Leave space for LeSqid to speak manually.

> You came here to kill a dragon.
>
> Did you ever wonder what it was guarding?
>
> Or what it was keeping imprisoned?

The authorized vessel holds Axiom and types ABSOLUTE. Match the entire trimmed phrase in the correct state, world and hand. Consume only a valid activation message. Move world changes onto the server thread and revalidate before starting. Prevent duplicate activation. Let ordinary conversation pass through.

## 13 — Transformation

Author a configurable 400-tick timeline at 20 TPS. Use one clock for gameplay, sounds and visuals. Keep the vessel framed from multiple directions.

| Ticks | Stage | Direction |
|---|---|---|
| 0–39 | Silence | Stop encounter attacks. Fade controllable audio. Let one low tone remain. |
| 40–79 | Recognition | Light seven distinct floor glyphs in sequence. Each answers a pillar. |
| 80–139 | Fracture | Separate the blade along authored seams. Begin a slow orbit with staggered acceleration. |
| 140–199 | Ascension | Raise the vessel four blocks along a smooth curve. Pull loose stone a moment later. |
| 200–279 | Alignment | Fan the fragments behind the shoulders. Counter-rotate two broken halo rings. |
| 280–339 | Reconstruction | Assemble wearable elements from the outside inward. Preserve the player’s identity. |
| 340–399 | Awakening | Hold briefly, release a radial wave, settle into a readable combat silhouette. |

Cue “Vessel recognized”, “Seven authorities awakened” and “Commencing reconstruction” at distinct beats. Display ABSOLUTE / The Final Authority. Restore movement and combat controls on tick 400. On interruption, release every affected player immediately through the same cleanup path. Test late observers and reconnects.

## 14 — Animation framework

Support keyframes, local and world transforms, parent-child hierarchies, quaternions, nonuniform scale, Bézier paths, orbits, reverse playback, sequencing, parallel tracks, loops, event markers, cancellation, audio cues and observer budgets. Include linear, quadratic, cubic, quartic, exponential, circular, back and configurable easing.

For blade i use angular offset 2πi/7. Integrate angular speed over time to preserve continuity. Blend the final orbit pose into the authored halo pose. Use shortest-path quaternion interpolation and avoid snapping when the player turns. Keep critical hitboxes authoritative. Interpolate decorative displays where supported. A player joining halfway should see the current pose without replaying every earlier sound.

## 15 — Boss controls

LeSqid controls movement, timing, aim, defence, attacks, resource use and combinations. Reserve forced animation for short narrative beats. Provide remapping.

| Input | Function |
|---|---|
| Slots 1–7 | Select unlocked authority in encounter order |
| Left / right click | Primary / secondary |
| Sneak + left / right | Advanced / defensive or utility |
| Swap hand | Arm a combination, then select a second authority |
| Slot 8 | Mobility |
| Slot 9 | Contextual ultimate |

Show selection, cooldown, valid combination and cancellation feedback. Debounce paired hand events and held input. Passive abilities occupy their designated slot as status indicators. Keep the final survival transition automatic if the vessel does not trigger it. Save and restore inventory, armour, selected slot, XP, effects, flight, movement, attributes and location without copying boss items into survival.

## 16 — Health and difficulty

Start with 800 HP at 5 participants, 1,400 at 10, 2,000 at 15, 2,600 at 20, 3,200 at 25 and 3,800 at 30. Interpolate within that range. Freeze scaling at combat start. Define late arrivals and spectators explicitly. Aim for 15–25 minutes and tune from observed damage, deaths, phase durations and player feedback.

Use one authoritative health ledger. Handle armour, resistance, totems, melee, arrows, maces, crystals, anchors, explosions, damage over time, void and fall damage. Never apply the same hit through both manual and vanilla paths. Show immunity windows and their conditions. Test with realistic SMP loadouts.

## 17 — Seven authorities and 28 abilities

For every ability configure range, radius, wind-up, active time, recovery, cooldown, damage in HP, stability cost, valid targets, line of sight, knockback, immunity, interruption and cleanup. Record a tested profile for each. The tables give initial ranges in blocks and cooldowns in seconds. Define whether the distance denotes aim range or effect radius in the configuration. Treat self as a self-cast. Each ability must show its danger area and an escape or response before damage. Cap repeated control effects and grant a short recovery window after release.

### I • Energy

| Ability | Range | CD | Behaviour and response |
|---|---:|---:|---|
| Celestial Lance | 40 | 4 | Charge along Axiom, lock the line and fire. Sidestep the visible path. |
| Radiant Pulse | 12 | 10 | Expand a ring whose leading edge resolves a single hit. Jump or retreat. |
| Energy Dominion | 22 | 20 | Suspend constructs and fire in the order they light up. Move between lanes. |
| Divine Reflection | Self | 16 | Flash the guard and intercept eligible projectiles briefly. Delay shots or use melee. |

### II • Gravity

| Ability | Range | CD | Behaviour and response |
|---|---:|---:|---|
| Gravitational Pull | 25 | 8 | Mark a point and accelerate targets inward with capped velocity. Escape the edge. |
| Reverse Gravity | 16 | 16 | Lift fighters and debris after a floor warning. Leave the circle or receive a safe landing. |
| Singularity | 30 | 28 | Draw matter into a bounded field, pause and collapse. Cross the boundary before impact. |
| Gravitational Barrier | Self | 18 | Bend eligible incoming attacks around an arc. Flank the exposed side. |

### III • Matter

| Ability | Range | CD | Behaviour and response |
|---|---:|---:|---|
| Disassemble | 20 | 8 | Mark approved terrain and raise temporary fragments. Step off marked tiles. |
| Celestial Arsenal | 32 | 12 | Launch stored fragments in a staggered fan. Use gaps or cover. |
| Reconstruction | 24 | 25 | Return fragments along visible paths to rebuild cover. Avoid the paths. Never seal a player inside. |
| Bastion | 10 | 18 | Form a temporary directional wall with a breakable centre. Flank or focus the core. |

### IV • Space

| Ability | Range | CD | Behaviour and response |
|---|---:|---:|---|
| Spatial Step | 16 | 5 | Mark the destination, then blink after validating footing and clearance. Watch the exit. |
| Reality Severance | 35 | 14 | Draw a narrow fracture across terrain before it opens. Move perpendicular to it. |
| Folded Horizon | 24 | 20 | Pair two visible gates that redirect eligible attacks. Leave the exit lane. |
| Spatial Exchange | 20 | 22 | Link two valid positions before swapping occupants. Break line of sight to cancel. |

### V • Time

| Ability | Range | CD | Behaviour and response |
|---|---:|---:|---|
| Temporal Suspension | 15 | 20 | Suspend eligible movement and projectiles briefly. Signal the boundary and release. |
| Personal Rewind | Self | 30 | Return to a safe recorded pose with bounded healing inside the current phase. Mark the destination. |
| Echoes of Time | 25 | 18 | Replay historical attacks through translucent echoes. Show their path before damage. |
| Temporal Acceleration | Self | 20 | Grant a limited speed burst with a visible trail. Defend until it expires. |

Keep a bounded ring buffer of positions, orientation, health, movement, eligible projectiles, temporary changes and attack events. Never rewind inventories, rewards, activation locks, phase transitions or the global server clock. Skip unsafe snapshots and reject cross-world history.

### VI • Dimensions

| Ability | Range | CD | Behaviour and response |
|---|---:|---:|---|
| Dimensional Rift | 30 | 14 | Open a short-lived fracture linking prepared platforms. Mark both ends. |
| Exile | 20 | 30 | Send a marked target into a brief side challenge. Supply an objective, timeout and safe automatic return. |
| Realm Fracture | 22 | 25 | Alternate solid and hazardous lanes. Signal the next safe lane in advance. |
| Null Sanctuary | Self | 24 | Create temporary cover anchored by visible, destructible seals. |

### VII • Causality

| Ability | Range | CD | Behaviour and response |
|---|---:|---:|---|
| Outcome Rejected | Self | Once | Passive. Intercept the first lethal event in Phase VII and enter the final refusal exactly once. |
| Deferred Consequence | 24 | 20 | Store capped damage and discharge it in a marked direction. Stop attacking or move clear. |
| Causal Echo | 20 | 25 | Repeat an eligible attack at reduced strength after a readable delay. Never echo another echo. |
| Inevitable Verdict | 32 | 35 | Mark a location and strike it after a countdown. Leave the mark. |

## 18 — Combination registry

Implement explicit recipes with costs, cooldowns, target checks, telegraphs, animations, damage, counters, cleanup, restoration and budgets. Reserve resources once and use a defined refund policy on cancellation. Disallow recursive combinations. Provide a practice preview for each.

| Inputs | Result | Playable interaction |
|---|---|---|
| Gravity + Matter | Celestial Collapse | Gather debris into a sphere, then let the vessel redirect it at a marked landing zone. |
| Space + Energy | Reality Severance — Horizon | Route a lance through linked fractures. Telegraph each exit. |
| Time + Matter | Perfect Reconstruction | Reverse the last eligible destruction sequence and restore a route. |
| Dimensions + Gravity | Prison of Infinity | Pull targets toward a pocket arena with breakable exits. |
| Time + Causality | Paradox | Replay one recorded hazard with its original safe lanes highlighted. |
| Space + Matter | World Fracture | Split a platform along a seam while preserving a traversable bridge. |
| Energy + Gravity | Event Horizon | Bend energy around a core. Leave a moving gap. |
| Space + Time | Temporal Displacement | Mark past positions and allow targets to leave the affected zone. |
| Dimensions + Energy | Astral Rupture | Fire staggered beams between rifts. Show their order. |
| Matter + Causality | Forgotten Monument | Restore a broken monument as temporary shelter, then show its collapse timer. |
| All seven | Absolute Zero | Finale only. Resolve the survival mechanic in section 24. |

## 19 — Phase progression

| Phase | Health | Unlock | Encounter change |
|---|---|---|---|
| I | 100–85% | Energy | Learn lanes and charge cues. |
| II | 85–70% | Gravity | Use outer routes and anchors. |
| III | 70–55% | Matter | Cover and paths change. |
| IV | 55–40% | Space | Watch paired exits and split positions. |
| V | 40–25% | Time | Earlier attacks return as echoes. |
| VI | 25–10% | Dimensions | Transfer the arena into the Null Realm. |
| VII | 10–0% | Causality | Coordinate final seals and trigger the refusal. |

At each boundary enter the new phase. Preserve earlier abilities with pillar debuffs. Introduce one major rule at a time and let players read it before layering old attacks. Move unfinished pillar objectives into the new realm or resolve equivalent mechanics there. Avoid unavoidable overlapping attacks.

## 20 — Pillars

Energy requires interrupting conduits. Gravity exposes suspended anchors to archers. Matter rebuilds around a vulnerable core. Space links pairs of seals. Time repeats a sequence players interrupt. Dimensions requires sealing fractures. Causality requires coordinated interactions within a visible window.

For each pillar define a readable idle, charging, vulnerable, interrupted and disabled state. Scale simultaneous requirements to living players. Give small groups sequential alternatives. A disabled pillar weakens its matching authority through range, cooldown, regeneration, duration or vulnerability. Announce the exact change to both sides. Prevent farming and duplicate rewards.

## 21 — Reality Stability

Begin at 100% independently of HP. Meter ability costs and phase drains against observed fight duration. Stability controls the vessel’s deterioration and the risk of using combinations. Keep basic attacks available.

| Remaining | State | Visible cue |
|---|---|---|
| 100–76 | Ascended | Balanced orbit and quiet halo |
| 75–51 | Distorted | Slight phase drift and delayed light |
| 50–26 | Fractured | Broken geometry and uneven sound |
| 25–11 | Rejected | Crimson cracks and missing halo segments |
| 10–1 | Terminal | Fragment instability and Aethros’s final warning |
| 0 | Collapse | Resolve Absolute Zero once |

Default to a floor of 1 before the finale. At the floor temporarily lock expensive combinations until recovery or the final refusal. Never skip a phase through resource depletion. At refusal unlock all authorities, keep the countdown authoritative and drain remaining stability to zero at the strike. Keep its end predictable.

Aethros first whispers “You have demonstrated your authority.” Later he pleads “You have nothing left to prove. Surrender the blade.” Before the strike he says “So you have chosen the same ending.”

## 22 — Null Realm

Prepare absolute_null_realm with floating islands, a giant eclipse, broken columns, traversal routes, void rescue and distinct ambience. At 25% the vessel cuts a vertical seam. Widen it as the battlefield appears to split. Persist return points and load safe destinations before moving anyone. Carry health, cooldowns, status, equipment, pillar progress, stability and participant identity forward.

Make transfer transactional. If only some players arrive, pause hazards and finish or reverse the transfer. Recover offline players at login. No participant should be abandoned in a temporary world. Test interrupted transfers and unsafe return locations.

## 23 — Final refusal

At lethal Phase VII damage, atomically consume Outcome Rejected. Pause combat, remove the health bar and leave enough silence for players to think they won. Play a heartbeat. Reconstruct the vessel from a faint outline as seven fragments return from different directions.

Display “OUTCOME REJECTED” and “The Absolute refuses to die.” Replace the objective with SURVIVE 60 SECONDS. The boss remains human-controlled during active combat. Telegraph increased danger and retain defensive options. Switch to a survival timer instead of ordinary boss HP. Disable repeat lethal triggers. Let the last 25 seconds contain Absolute Zero so the advertised countdown is accurate.

## 24 — Absolute Zero

At 35 seconds elapsed, with 25 seconds left on the countdown, begin the following sequence.

| Elapsed within finale | Event |
|---|---|
| 0–5 s | Detach glyphs and draw loose stone inward. Thin the score to a sustained original sound. |
| 5–10 s | Align the fragments above the vessel. Collapse the seven colours into one white blade. |
| 10–18 s | Show safe zones on solid ground with geometry, sound and text. Cancel displacement that could force players out. |
| 18–25 s | Let the vessel swing at the cue or resolve automatically. Sweep a visible wave across the arena. Finish at zero. |

Guarantee reachable safe areas from every playable island. Verify the warning window against ordinary movement speed. Resolve each participant once when the wave passes. Protect successful survivors even under reduced effects. Use configurable consequences outside safety. Avoid strobing, excessive audio and disorienting camera changes. Let silence follow. Restore players and reconstruct the arena in reverse order.

## 25 — The Price of Divinity

After production completion, wake LeSqid in the sanctuary with the seven pillars extinguished. Return the shattered relic and display “The authorities no longer recognize you.” A later activation attempt answers “You have already paid the price.”

Apply The Fallen Absolute title, eight hearts of maximum health by default, occasional cosmetic fractures, the sanctuary’s recognition and the permanent activation lock. Use an identifiable plugin-owned health modifier compatible with unrelated modifiers. Reconcile on respawn, join, restart and world change. Never stack penalties. Provide explicit recovery for administrative mistakes. Rehearsal must never write these records.

## 26 — Legacy and rewards

Award one unique Heart of Creation with an original model. Record its identity before delivery and reconcile uncertain delivery without duplicating it. Define eligibility and full-inventory handling. Add Witness to Creation, The Seven Seals, Defier of Gravity, Beyond the End, Outcome Accepted, Survivor of Absolute Zero and The Fall of Divinity with specific documented triggers.

Build a sanctuary monument recording the vessel, date, duration, participants, survivors, pillars, authorities, outcome and encounter statistics. Keep only intended narrative changes. Restore access to the exit portal and configured gateway progression. Verify normal post-event End access without replaying the raid.

## 27 — Environmental engine

Prefer simulated debris for decorative destruction. For real edits, use a bounded encounter region and durable journal containing world ID, coordinates, original material and block data, supported block entity state, expected replacement, timestamp, encounter ID and restoration status. Commit records before mutation. Protect containers, unrelated builds and unsupported block states. Suppress duplicate drops, fluid spread and physics cascades.

Rotate debris around its centre of mass. Limit acceleration and fragment counts. Use swept collision for fast hazards. Stage reconstruction from the last valid pose and return the exact state in batches. Detect conflicting edits and preserve them for inspection. Resume unfinished restoration after crashes. Compare before and after snapshots including block properties, inventories and deliberate exceptions.

## 28 — Original audio

Produce original playable cues for resonance, separation, authority recognition, gravity, spatial tears, suspended time, dimensional travel, reconstruction, outcome rejection, deterioration, Absolute Zero and final collapse. Give danger cues precedence over music. Limit overlapping sounds, tune distance and provide volume and music controls. Use the available Sound generation tool for original music by default. Keep source and attribution records.

| Track | Role |
|---|---|
| The Forgotten Seal | Distant ancient ambience |
| Recognition | Restrained pulses |
| Sevenfold Ascension | Transformation crescendo |
| The Final Authority | Rhythmic combat |
| Fractures in Creation | Increasing instability |
| Beyond the End | Isolation |
| Outcome Rejected | Heartbeat and desperation |
| Absolute Zero | Convergence and space for the strike |
| A Mortal Once More | Quiet aftermath |

Plan loop points, transitions and cue timing around phase changes. Test players joining during playback. Where mixing is limited, prepare compatible sections offline. Supply actual files and list any missing cues.

## 29 — Resource pack

Use a dedicated namespace and editable sources for all sword states, seven fragments, wearable elements, halo components, glyphs, icons, relic, animated fractures, fonts, sounds and music. Validate metadata, item definitions, references, paths, case sensitivity, JSON, textures and sounds. Build a ZIP with pack metadata at its root, checksum and configurable delivery. Verify on a clean client. Diagnose pack rejection or load failures before combat. Offer a documented practice fallback and preserve essential gameplay warnings.

## 30 — Visual review

Review the first and last frame of every transition and inspect the moments between. Keep targets, safe zones, attack origin and direction legible. Distinguish decoration from danger by shape and timing. Give each authority a recognizable silhouette and rhythm. Keep the boss’s crosshair clear. Use anticipation, impact, recovery and quiet beats. Judge scale from the environment’s response.

Capture the boss’s first and third person views, nearby and distant fighters, an elevated spectator and a directly affected target. Repeat critical readability checks at reduced settings. Record actual footage or mark visual verification pending.

## 31 — Performance

Baseline the same server, arena, hardware, view distances and player counts with effects off. Test ordinary combat and peak overlapping effects separately. Aim for sustained 20 TPS, total p95 server tick time below 50 ms and ordinary plugin p95 below 8 ms. Record sample duration, methods, counts, memory, tick percentiles and worst spikes. Measure client performance separately. These are targets.

Use per-observer distance limits, bounded fragment and particle counts, interpolation, batched terrain work, one timeline scheduler and capped history. Degrade distant cosmetic effects first. Keep safe zones and damage timings intact. Require zero leaked entities, unbounded task growth, missing registered restores and duplicate unique rewards.

## 32 — Recovery

Persist participant snapshots and checkpoints before irreversible transitions. Use transactions or atomic storage. On startup inspect unfinished attempts before accepting a new one. Distinguish completed operations from pending work. Keep recovery safe to run twice.

Handle vessel disconnect with a configurable grace period, pause hazards and recover on timeout. Handle player death, disconnect, late arrival, pack failure, bad configuration, unloaded worlds, failed transfer, interrupted animations, plugin disablement, crash, interrupted restoration and reward settlement. Provide offline return records. Stop combat cleanly if prerequisites fail. A crash must never silently consume the only activation.

## 33 — Commands

Implement the following under /absolute. Add tab completion, granular permissions, concise feedback and state checks. Require confirmation for irreversible recovery. Provide no casual production reset.

    help | status | version
    bind <player> | give <player>
    arm | disarm | start | stop | pause | resume
    participants | participants add <player> | participants remove <player>
    arena create | arena inspect | arena restore
    sanctuary
    rehearsal start | rehearsal stop | rehearsal reset
    rehearsal phase <1-7> | rehearsal ability <ability>
    rehearsal transform | rehearsal ultimate | rehearsal curse
    preview model <model> | preview animation <animation> | preview sound <sound>
    pack status | diagnostics | performance
    recovery inspect | recovery restore | reload

Start prepares gathering. The valid chat trigger activates the vessel. Stop enters restoration. Reload refuses incompatible changes mid-fight. Status identifies the mode, phase, pending restoration and production lock.

## 34 — Private rehearsal

    rehearsal:
      enabled: true
      world: absolute_lab
      production-state-isolation: true
      permanent-curse: false
      consume-transformation: false
      persistent-world-damage: false
      player-damage: false
      allow-phase-selection: true
      allow-ability-preview: true
      allow-cinematic-preview: true
      allow-resource-pack-preview: true

Provide repeatable transformations, stage scrubbing, each ability and combination, target dummies, model previews, hitbox inspection, restoration, realm transfer, ultimate and temporary curse preview. Support opt-in practice damage within the lab. Show timeline position, ownership, ranges, active displays, debris, particle counts and restoration queues. Verify production records remain identical across repeated runs and restarts.

## 35 — Configuration

Ship documented config.yml, vessel.yml, encounter.yml, authorities.yml, combinations.yml, animations.yml, arena.yml, audio.yml, performance.yml, messages.yml, rewards.yml and rehearsal.yml. Include units, ranges and defaults. Expose identities, event world, coordinates, timing, player scaling, phase thresholds, ability profiles, resource costs, appearance, sound, terrain edits, batch sizes, delivery, rewards and curse. Validate relationships such as descending thresholds and reachable safe zones. Report invalid values with the exact path and expected range. Preserve last valid settings on rejected reload.

## 36 — Verification plan

- Unit-test the clock, phase boundaries, simultaneous lethal hits, cooldowns, scaling, identity checks, combinations, interpolation, history, config, snapshots and reward idempotency.
- Start a real isolated Paper 1.21.11 server. Verify plugin enable and disable, commands, Axiom binding, unauthorized rejection, dragon behaviour, combat, damage, dimensions, cleanup and normal End progression.
- Test multiplayer with melee, ranged and burst damage, coordinated teams, single survivors, late arrival, disconnect, deaths, overlapping casts and packet delay. Identify human and simulated clients separately.
- Run controlled interruptions during awakening, each combat transition, destruction, transfer, refusal, strike, settlement and restoration. Reboot twice and verify participant inventories, attributes, blocks, rewards, curse and lock.
- Capture real client evidence for weapon poses, model seams, orbital continuity, safe-zone readability, audio transitions and the final reconstruction. Headless testing cannot establish visual quality.
- Reproduce defects, identify the cause, fix it and retain a regression scenario. Record failed checks alongside successful ones.

## 37 — Quality gates

Track NOT_STARTED, IN_PROGRESS, IMPLEMENTED, COMPILED, UNIT_TESTED, SERVER_TESTED, VISUALLY_VERIFIED, MULTIPLAYER_VERIFIED, PRODUCTION_READY and BLOCKED. Track independent evidence separately where appropriate. Link each claim to a commit, environment, command or recording, observed result and limitations. Only mark production-ready after applicable gates pass. If tools are missing, state the exact unverified behaviour and continue independent work.

## 38 — Milestones

First deliver a playable rehearsal slice with a bound Axiom, awakening, complete Energy authority, one pillar, a reversible arena interaction, boss damage, cleanup and a repeatable reset. Use it to check the architecture before expanding all seven authorities.

| Build | Focus |
|---|---|
| 0.0.1 | Research and architecture |
| 0.1.0 / 0.1.5 | Lifecycle, config, persistence and recovery |
| 0.2.0 / 0.2.5 | Arena and rehearsal |
| 0.3.0 / 0.3.5 | Axiom, transformation and animation |
| 0.4.0 / 0.4.5 | Combat, Energy and Gravity |
| 0.5.0 / 0.5.5 | Matter, Space, Time and Dimensions |
| 0.6.0 / 0.6.5 | Causality and combinations |
| 0.7.0 / 0.7.5 | Environment and seven pillars |
| 0.8.0 / 0.8.5 | Null Realm, refusal and Absolute Zero |
| 0.9.0 / 0.9.2 | Asset integration and sound |
| 0.9.4 / 0.9.6 | Visual polish and profiling |
| 0.9.8 / 0.9.9 | Multiplayer balancing and release candidate |
| 1.0.0 | Verified release |

## 39 — Project memory

Keep AGENTS.md and CLAUDE.md at the root pointing to one canonical docs/MASTER_SPEC.md. Use docs/ for ARCHITECTURE, LORE, COMBAT, ANIMATIONS, VISUALS, AUDIO, PERFORMANCE, TESTING, ROADMAP, DECISIONS, PROGRESS, KNOWN_ISSUES, ASSET_MANIFEST, REQUIREMENTS, TASKS and REVIEW_LOG in Markdown. Maintain README and CHANGELOG.

Track each requirement against implementation and evidence. Record decisions, reproducible defects, asset sources, completed work, current task and next step. At session start inspect repository state, instructions, progress and the last verified build. Continue existing work and preserve unrelated changes. Avoid duplicating authoritative settings across documents.

## 40 — Distribution

Release Absolute-1.0.0.jar, Absolute-ResourcePack.zip, Absolute-Source.zip, Absolute-AssetSources.zip, configuration, licences, checksums and previews. Include installation, operator, abilities, rehearsal, recovery, event preparation and troubleshooting guides. Supply test, performance, compatibility and known-issue reports. Provide reproducible build commands. Label incomplete artifacts as previews. Exclude credentials, live player data and private server files.

## 41 — Release checklist

- [ ] Clean checkout builds and starts on target Paper and Java.
- [ ] IGN binding, identity validation and unauthorized rejection pass.
- [ ] Seven Axiom states, seven authorities, 28 abilities and 11 combinations work.
- [ ] Boss controls, damage, all phases and all pillar objectives pass.
- [ ] Transformation, models, pack and original audio verified on clients.
- [ ] Null Realm transfers, disconnect recovery and returns pass.
- [ ] Final refusal activates once and Absolute Zero has reachable safe zones.
- [ ] Environmental restoration and interrupted recovery pass.
- [ ] Practice remains isolated from production.
- [ ] One-time completion, curse persistence and reward uniqueness pass.
- [ ] Exit portal and intended End progression work.
- [ ] Performance measured and multiplayer balance evaluated.
- [ ] Documentation, evidence and outstanding limitations supplied.

## 42 — Execution

When assigned implementation, begin with repository inspection, research, build validation and the playable slice. Deliver working increments. If a step fails, diagnose, correct and verify it. Keep working on independent tasks during blockers. Report what actually changed, how it was verified and where evidence lives. Do not claim unattended work or elapsed development that did not happen. Avoid treating the roadmap as a reason to delay a necessary early experiment.

## 43 — Final creative test

Imagine the first player through the portal. They spent weeks gathering gear for a dragon. In the silence they recognize the same player who helped build their first house. That player draws a sword. Seven pillars answer.

At the end, the survivors should understand how they saved one another. When they return, their homes are intact. The sword is broken. The friend they fought has eight hearts and can never become Absolute again. Years later, the monument still tells the story. Preserve those moments when making technical tradeoffs.

## 44 — Codex and Claude Code collaboration

### 44.1 — Roles and actual connection

Jae directs gameplay and makes final creative decisions. Codex owns architecture, Java implementation, integration, animation mathematics, profiling, recovery and build evidence. Claude Code independently reviews the specification, combat fairness, edge cases, performance, visual direction and tests. Claude may implement separately assigned features. Both agents may challenge decisions and propose alternatives.

GitHub repository https://github.com/lesqidd/ABSOLUTE is the shared workspace. The Claude GitHub App was verified as installed with only this repository selected. At handoff the main branch contained README.md alone. Automatic Claude review was not configured or tested. Recheck current state. Never assume a second agent has received a request or responded.

### 44.2 — First review

When assigned to Claude for review, read this entire document before implementing anything. Trace a normal victory, a party wipe, a server crash during realm transfer and a second lethal hit during refusal. Check whether the control layout, cooldowns, boss HP, phase locks, pillar requirements and time budget can coexist. Identify vanilla client limits and testable alternatives. Prioritize the five issues most likely to break the event. For each, cite a section, describe a concrete failure, propose replacement wording and give a test. Preserve Jae’s human-controlled finale.

### 44.3 — Shared work

Read both agent instruction files, the canonical specification and active task list. Use one owner per change and separate branches such as codex/transformation-engine or claude/pillar-tests. Coordinate shared interfaces before parallel edits. Use pull requests with scope, evidence and unresolved issues. Integrate through develop if present. Protect main and avoid merging on AI approval alone. Never overwrite another contributor’s uncommitted work.

### 44.4 — Review protocol

Have the other agent review each substantial milestone when available. Inspect requirements, code, tests, asset evidence, multiplayer behaviour, recovery and performance. Report P0 for world corruption or critical failure, P1 for a broken core mechanic, P2 for significant quality or gameplay issues, P3 for minor defects and P4 for optional improvements. Include file and location or specification section, triggering conditions, observed or predicted impact, expected behaviour, proposed fix and verification. Label hypotheses explicitly. Record the reviewed commit and real review link.

### 44.5 — Disagreements

Reproduce each finding where possible. Compare alternatives under the same test conditions. Consult official documentation, record tradeoffs and justify accepting or declining each recommendation. Retest the corrected revision. Escalate unresolved creative choices to Jae. Never treat agreement as proof or invent a review.

### 44.6 — Automation and accountability

When automation setup is authorized, verify the approved Claude authentication method, repository workflow and trigger separately. Use a trusted maintainer trigger, limited permissions, bounded runtime and one review per requested revision. Avoid bot loops and repeated paid runs. Keep credentials in the approved secret store. Never print them or put them in project files. Verify a real test pull request, a successful workflow run and Claude’s actual response before reporting automated collaboration active.

If Claude is unavailable, continue independent work and record the pending review. Do not impersonate Claude, imply direct chat access or send external messages outside authorized scope. No automated merge, live deployment or production event activation without Jae’s authorization.

End every development handoff with the current build, evidence, outstanding risks and the next concrete task.


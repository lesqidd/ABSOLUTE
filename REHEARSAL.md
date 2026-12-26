# ABSOLUTE • 0.2.0 Energy and Gravity rehearsal

This is a practice prototype. Use a separate Paper 1.21.11 test server running Java 21 with disposable inventories. There is no production event, dragon replacement or permanent lock in this build.

1. Set level-name=absolute_lab on the test server before generating the world. Use a flat open area with at least 40 blocks of clear ground and PvP enabled for sparring.
2. Place the rehearsal JAR in plugins and restart. The default LeSqid account needs absolute.lab (defaults to op). Use survival mode. The world must already exist.
3. Optionally load Absolute-Shards.zip on every client and set shard-pack to true in plugins/Absolute/config.yml before restarting. The pack supplies one original 3D shard model using vanilla block textures. Keep the flag off for plain iron sword displays.
4. Face the intended pillar location seven blocks ahead. Select an empty hotbar slot. Use /absolute rehearsal start. Hold the supplied Axiom. Fighters within 40 blocks use /absolute join.
5. Type ABSOLUTE in chat. During the 20-second intro stand still. Watch blades move into a halo and seven obsidian displays rise and sink. No terrain is changed.
6. Left-click air for Lance, right-click for Pulse, sneak-left for Dominion and sneak-right for two seconds of Reflection. Aim horizontally. Lavender particles mark the warning and white marks impact. Cooldowns appear in the action bar.
7. Fighters swing at the glowing amethyst cube from within four blocks three times, at least 0.6 seconds apart. Their melee and arrow hits against the boss should then remove 25 simulated HP instead of 10. A guarded arrow scores four simulated damage against the shooter. Check /absolute status. Depleting 800 HP ends practice.
8. Use /absolute leave to exit or /absolute rehearsal reset to clear. The boss leaving the world, disconnecting or moving beyond the practice radius ends the run. Rehearse again to check cleanup.

Practice counts simulated boss HP and attack scores. Ordinary hazards, unrelated PvP, inventory consumption and other game events still apply. Use only enrolled fighters in the test area. This prototype has no crash journal. The vessel inventory is locked during practice. No swords, health or items are awarded on completion.

## Build

Use JDK 21 and ./gradlew clean build (gradlew.bat clean build on Windows). Outputs are in build/libs. For an offline dependency build after Gradle is installed, add -PpaperLibs=/absolute/path/to/paper/libraries pointing at the extracted Paper 1.21.11 dependency directory. Check docs/PROGRESS.md for validation limits.

## Gravity practice

Use an empty, level field with no drops or ceilings. Only enrolled fighters are moved. During combat press the swap-hand key (F by default) while holding Axiom to alternate between Energy and Gravity. Practice exposes both immediately, independent of HP. The status bar still identifies the Energy training encounter. The projectile barrier persists if you switch back.

| Gravity control | Expected result | Cooldown |
|---|---|---|
| Left | Aim at the ground up to 25 blocks away. A 7-block field pulls after 1 second. Crouch to resist. | 8 s |
| Right | Warn within 16 blocks, then briefly launch grounded fighters after 1 second. Jump to dodge. | 16 s |
| Sneak + left | Aim up to 30 blocks. After 1.6 seconds a 10-block well pulls for 2.4 seconds. Anyone within 3 blocks at collapse scores 8 simulated damage. | 28 s |
| Sneak + right | Face an archer. For 3 seconds block arrows within 60 degrees to either side. A shot from behind should still drain simulated HP. | 18 s |

Aim down toward the floor to place fields close to you. Horizontal aim uses maximum range. Practice uses real velocity with simulated ability damage. Minecraft environmental damage and normal physics still apply. Avoid walls, cliffs, lava and holes. End with /absolute rehearsal reset and retry to check cooldowns and display cleanup.

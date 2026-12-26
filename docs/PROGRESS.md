# 0.1.0 rehearsal

Implemented a practice loop in absolute_lab, Axiom metadata and chat trigger, seven display orbit, simulated rising blocks, four Energy controls, one seal, multiplayer score tracking and repeatable cleanup. The early slice combines tasks from several roadmap milestones. No roadmap version is certified complete.

Java 21 compilation with Paper 1.21.11 build 133 libraries. Deterministic MechanicsTest covers gating, timing, guard, cooldown, seal multiplier, clear, geometry and fresh state. Run checkMechanics with Gradle. Reference docs https://docs.papermc.io/paper/dev/project-setup/ and https://docs.papermc.io/paper/dev/display-entities/

Pending real server enable and client verification, particularly seal targeting, PvP interception, display smoothing, pack appearance, inventory handling, forced shutdown and reconnect. Verify the steps in REHEARSAL.md with two clients. No Claude review or automated review workflow has run.

Known limits include horizontal lanes through walls, flat ground assumptions, simulated damage only, generic vanilla sounds, no custom held blade, no forced ascension, no pack delivery, no persistent recovery or authenticated production binding. Remaining authorities, combinations, End progression, arena, curse, rewards, soundtrack and performance work remain open. Keep production disabled.

## 0.2.0 rehearsal

Added a Gravity practice toggle with independent cooldowns, ground-targeted pull, reverse launch, delayed singularity and directional arrow barrier. The awakening now lights seven glyphs in sequence and eases the blades outward. No permanent changes to the world. Both authorities are unlocked immediately for rehearsal. Production phase gating, gravity pillar and airborne debris mechanics remain pending.

JDK 21 / Gradle 8.14.3 offline clean build passed against Paper 1.21.11 build 133 libraries. Added tests of guard angle, force bounds, cooldown independence and expiry. Paper remapped and discovered Absolute 0.2.0 on localhost. Initial boot reached the Minecraft EULA gate before enablement. No client or multiplayer results yet.

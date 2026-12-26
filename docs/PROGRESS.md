# 0.1.0 rehearsal

Implemented a practice loop in absolute_lab, Axiom metadata and chat trigger, seven display orbit, simulated rising blocks, four Energy controls, one seal, multiplayer score tracking and repeatable cleanup. The early slice combines tasks from several roadmap milestones. No roadmap version is certified complete.

Java 21 compilation with Paper 1.21.11 build 133 libraries. Deterministic MechanicsTest covers gating, timing, guard, cooldown, seal multiplier, clear, geometry and fresh state. Run checkMechanics with Gradle. Reference docs https://docs.papermc.io/paper/dev/project-setup/ and https://docs.papermc.io/paper/dev/display-entities/

Pending real server enable and client verification, particularly seal targeting, PvP interception, display smoothing, pack appearance, inventory handling, forced shutdown and reconnect. Verify the steps in REHEARSAL.md with two clients. No Claude review or automated review workflow has run.

Known limits include horizontal lanes through walls, flat ground assumptions, simulated damage only, generic vanilla sounds, no custom held blade, no forced ascension, no pack delivery, no persistent recovery or authenticated production binding. Remaining authorities, combinations, End progression, arena, curse, rewards, soundtrack and performance work remain open. Keep production disabled.

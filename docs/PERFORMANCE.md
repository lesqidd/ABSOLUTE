# Server performance • 0.17.0 rehearsal

Isolated Paper 1.21.11 build 133 with Java 21, 3 active processors, maximum heap 1250 MiB and view and simulation distances of 3. One synthetic run with no connected players in a pre-generated Null Realm. The same four chunks were held throughout. Each stage discarded 40 warmup ticks and measured 200 ticks. Values are milliseconds except where noted.

Server p95 is the nearest-rank 95th percentile of the tick duration reported by Paper. Update timing uses System.nanoTime around the scheduled task. It excludes independent event handlers, the tick-end statistics collector and client work. Counts are per-tick peaks. Heap is the whole JVM's current used heap at each stage boundary. Results from short stages can vary with garbage collection and background tasks.

| Stage | TPS | Server p95 / max | Update p95 / max | Displays | Particles | Heap MiB |
|---|---:|---:|---:|---:|---:|---:|
| Idle | 20.00 | 2.116 / 2.912 | 0.020 / 0.064 | 0 | 0 | 428 |
| Orbit | 20.00 | 0.894 / 1.161 | 0.316 / 0.540 | 7 | 48 | 360 |
| Overlap | 20.00 | 1.160 / 52.479 | 0.321 / 0.661 | 31 | 336 | 370 |

The overlap run had a server spike above 50 ms. The cause is unknown. No active benchmark displays remained after cleanup. The idle p95 exceeded both effects stages, so these samples cannot isolate the cost of effects by subtracting the baseline. No connected clients received packets and no combat logic ran in this benchmark. Repeat with live groups, full abilities, network load and client frame-time capture before making capacity claims.

## 0.18.0 • automated clients

A separate loopback-only Paper 1.21.11 build 133 instance ran synthetic offline identities using Mineflayer. JVM options used 3 processors and 1,400 MiB maximum heap. View and simulation distances were 3. The same machine ran the clients. No human players, rendering or pack playback.

| Normal-speed sample | Ticks | TPS | Server p95 / max ms | Update p95 / max ms |
|---|---:|---:|---:|---:|
| Awakening through late join, eight clients | 481 | 20.00 | 4.164 / 144.142 | 1.768 / 142.350 |
| Melee and Phase VI journey, seven clients | 223 | 20.00 | 2.920 / 177.403 | 0.594 / 170.878 |

Both windows contain slow outliers. Investigate display creation, synchronous return records and teleport work before increasing party size. The profiler does not attribute spikes to individual operations. The journey awakening and finale used tick sprint outside these windows. These short runs do not establish encounter duration, player capacity or release readiness.

## 0.19.0 • staged Phase VI transfer

Same isolated host, JVM settings and synthetic client setup as the 0.18.0 experiment. Eight automated clients were connected. The first run had one vessel, six participating fighters and one bystander. The benchmark started after the accelerated awakening and measured melee and transfer at normal tick speed. It did not include end-of-fight cleanup.

| Sample | Ticks | TPS | Server p95 / max ms | Scheduled update p95 / max ms |
|---|---:|---:|---:|---:|
| Seven crossing, 0.18.0 | 223 | 20.00 | 2.920 / 177.403 | 0.594 / 170.878 |
| Seven crossing, 0.19.0 | 236 | 20.00 | 5.377 / 20.836 | 1.925 / 16.706 |

In the first 0.19.0 run the slowest individual teleport took 15.50 ms. Waiting for the asynchronous save took 36.1 ms of elapsed time including the tick interval. The plugin checks readiness on later ticks. It does not wait on the server thread. The observed maximum fell while the 95th percentile rose. Short runs with different cache and JVM conditions cannot establish a general speedup or prove the earlier spike is eliminated. The boss activation spike requires separate testing.

A separate warm run moved all eight clients. Over 236 ticks in 11.7 seconds, the server averaged 20.00 TPS. Server tick p95 and maximum were 4.726 and 10.695 ms. Scheduled update p95 and maximum were 2.949 and 9.203 ms. The slowest teleport took 9.06 ms. The save wait took 41.0 ms including scheduling.

## 0.20.0 • awakening with seven fighters and one vessel

Two consecutive normal-speed runs on a loopback Paper 1.21.11 build 133 server with Java 21, three active processors, 1,400 MiB maximum heap and view and simulation distances of three. Eight automated clients connected. Each sample started just before the activation phrase and ended before the first Lance. Both peaked at 139 particle emissions and 28 simultaneous displays.

| Run | Ticks | Server p95 / max ms | Scheduled update p95 / max ms |
|---|---:|---:|---:|
| First | 422 | 10.375 / 72.470 | 3.027 / 30.316 |
| Repeat | 422 | 4.552 / 78.643 | 0.963 / 8.791 |

Both averaged about 20 TPS. The scheduled update stayed below 50 ms in these samples. Whole-server ticks still exceeded that budget in both runs. The older 0.18.0 sample included a late join and used a different time window. These results cannot establish the cause of the old spike or guarantee smooth playback.

## 0.23.0 • recovery test observation

A four-client fault test recorded a 117.510 ms scheduled update at awakening tick 140 while tick sprint was enabled. That tick introduces the seven rising block displays. This is a lead for normal-speed profiling, not a measurement of the individual spawn calls or a comparison with earlier normal-speed samples.

## 0.24.0 • normal-speed awakening

Three fresh Paper 1.21.11 build 133 processes, Java 21, three active processors, 1,400 MiB maximum heap, view and simulation distances three. The same four Mineflayer clients joined on loopback. Each run went from rehearsal start through the first second of combat. No tick sprint. The 0.23.0 comparison copy logged its existing update timer specifically at tick 140. Timing is in milliseconds.

| Implementation | Tick 140 update | Slowest update | Server p95 / max | Update p95 |
|---|---:|---:|---:|---:|
| 0.23.0, seven stones at once | 206.139 | 206.139 | 7.570 / 211.492 | 2.026 |
| Staggered creation only | 0.728 | 175.690 | 7.231 / 180.467 | 1.829 |
| 0.24.0, staged with prepared block state | 2.227 | 23.757 | 7.567 / 33.808 | 1.800 |

Staging alone shifted the peak to the first stone at tick 113. In the final build, preparing the reusable block state took 302.173 ms during plugin enable. The largest scheduled update in ticks 113–199 was 5.315 ms at tick 170. All three windows contained 455 ticks with peaks of 28 displays, 139 particles and three fighters. The final sample stayed under the 50 ms tick budget. One run per variant cannot establish a worst case. The gain was in the largest outlier, with similar server p95. Startup preparation time is outside the rehearsal measurement. Client frame times remain unknown.

## 0.25.0 • four-block lift

One normal-speed rehearsal using four Mineflayer clients and Paper 1.21.11 build 133 on loopback, Java 21, three processors and a 1,400 MiB maximum heap. Across 445 ticks, server p95 and maximum were 7.432 and 50.960 ms. Scheduled update p95 and maximum were 2.433 and 29.011 ms. The lift window from tick 113 through 199 peaked at 4.827 ms. Tick 140 took 1.564 ms. The maximum server tick exceeded the 50 ms budget. These measurements do not capture camera motion, client rendering or network latency on a remote connection.

## 0.26.0 • The Absolute Form

One normal-speed awakening and combat start with three fighters and one vessel on loopback Paper 1.21.11 build 133. The custom item model flag was enabled. Across 458 ticks the server p95 and maximum were 14.353 and 48.981 ms. Scheduled update p95 and maximum were 2.500 and 38.254 ms. The sample peaked at 40 tracked displays and 139 particle emissions. Client rendering was not measured. The finale used tick sprint outside the sample.

## 0.27.0 • authority casts

One vessel, two enrolled fighters and one bystander on loopback Paper 1.21.11 build 133. After an accelerated awakening, the normal-speed sample covered 216 ticks and averaged 20.01 TPS. Server p95 and maximum were 4.089 and 7.617 ms. Scheduled update p95 and maximum were 1.553 and 5.320 ms. The peak was 247 particle emissions and 42 displays. The sample covered one accepted cast per authority plus one rejected repeat. Client sound mixing and rendering were not measured.

## 0.28.0 • Null Realm traversal

Four automated clients crossed on loopback Paper 1.21.11 build 133. The return save wait was 33.8 ms including scheduling. The slowest teleport took 15.38 ms. After assembly the traversal sample covered 118 normal-speed ticks with 76 tracked displays and a peak of 153 particle emissions. Server p95 and maximum were 7.138 and 10.680 ms. Scheduled update p95 and maximum were 1.161 and 2.094 ms. This short window excludes the transition itself and cannot establish client performance or maximum participant capacity.

## 0.34.0 • normal-speed awakening

One vessel and three automated fighters on the loopback Paper 1.21.11 build 133 server, three active processors, 1400 MiB heap, view and simulation distance 3. The run used fallback items and default flight checks. At 466 sampled ticks over 23.2 seconds the server reported p95 16.451 ms and max 66.709 ms. Scheduled encounter updates measured p95 6.193 ms and max 45.131 ms. Peaks were 162 particles and 40 displays. The highest server tick exceeded 50 ms. This single sample does not identify the cause or predict client FPS. Repeat with a warmed server, larger groups and human clients.

## 0.35.0 • Lance and Pulse

Six synthetic clients on isolated Paper 1.21.11 build 133. Java 21, three active processors, 1400 MiB heap, view and simulation distances of three. Following normal awakening, the vessel fired Lance and then Pulse 1.8 seconds later. Clients counted world particle packets for six seconds from the first swing. The profiler covered 128 ticks including a brief lead-in. The second final run followed cooldown recovery in the same session.

| Build | Six-client particle packets | Simulated hits | Server p95 / max ms | Encounter update p95 / max ms |
|---|---:|---:|---:|---:|
| 0.34.0 | 27,664 | 8 | 9.214 / 12.947 | 2.044 / 6.826 |
| 0.35.0 preliminary | 18,740 | 8 | 16.645 / 103.708 | 2.568 / 32.846 |
| 0.35.0 final | 18,740 | 8 | 5.662 / 21.831 | 1.937 / 8.774 |
| 0.35.0 final repeat | 18,740 | 8 | 6.850 / 9.807 | 1.881 / 3.260 |

The vessel and fighters at 4, 8, 12, 21 and 29 blocks received 3,178, 3,210, 3,242, 3,250, 3,174 and 2,686 packets respectively on both final samples. The three closest fighters registered two hits each, the others one. The 32.3% drop includes 868 individual impact sends in each new run. The peak particle counter now mixes world calls with individual impact sends, so compare client packet totals instead. The preliminary build also had a 50.855 ms scheduled update at combat entry. The spikes were absent in the two short final combat samples. Causes remain unverified. These results do not measure client frame rates, bandwidth in bytes or large-party performance.

## 0.43.0 — End gathering and awakening

Each build ran once on a newly launched loopback Paper 1.21.11 build 133 server with the same saved stage, three active processors, 1,400 MiB maximum heap, view distance four and simulation distance three. Four clients connected. The vessel and two fighters entered the End while a fourth client stayed in the lab. No tick sprint. The first window starts at rehearsal creation and includes assembly, entry and the gathering. The second begins after profile clear and includes the manual trigger, the full awakening and the start of combat. All timings below are milliseconds.

| Version | Window | Ticks | Server p95 / max | Plugin update p95 / max | Peak particles / displays |
|---|---|---:|---:|---:|---:|
| 0.42.0 | Gathering | 344 | 5.184 / 56.308 | 1.752 / 39.344 | 73 / 91 |
| 0.42.0 | Awakening | 428 | 3.648 / 22.855 | 1.156 / 15.586 | 162 / 131 |
| 0.43.0 | Gathering | 344 | 4.741 / 37.198 | 1.370 / 23.614 | 73 / 91 |
| 0.43.0 | Awakening | 428 | 3.172 / 21.086 | 1.178 / 18.701 | 162 / 131 |

Across all 372 waiting ticks up to activation, including the interval after profile clear, the 0.43.0 plugin reported separate peaks of 12.230 ms for the entrance, 22.884 ms for court construction and 1.145 ms for remaining work. The peaks can occur on different ticks. The slowest awakening update was at tick 118. The observed gathering times fell while the awakening plugin p95 and maximum rose slightly. These short samples do not establish a consistent improvement or resolve the earlier 71.663 ms outlier. No client frame times were measured.

## 0.49.0 • End court and one-use trial

Paper 1.21.11 build 133, Java 21, three active processors, 1,400 MiB heap, view distance 4, simulation distance 3. Each run used a fresh loopback lab with three offline Mineflayer clients. The vessel triggered the finale during Energy. Tick sprint covered awakening and most of the survival timer. The ending ran at normal speed. These tests exclude the Null Realm crossing, real damage and client rendering.

The scenery timer covers the scheduled two-piece batches during the waiting phase. It excludes world creation, rehearsal command latency, startup and any batches after activation. The completion timer covers the scheduled update at the first aftermath tick. Snapshot includes winner selection and roster construction. Commit includes grant construction and the durable record write. Notice delivery runs four ticks later. All timings are milliseconds.

| Run | Waiting ticks | Startup display preparation | Scenery peak | First ending update | Snapshot | Commit | Notices |
|---|---:|---:|---:|---:|---:|---:|---:|
| 0.48.0 | 48 | — | 222.923 | 72.332 | — | — | — |
| 0.49.0 A | 16 | 956.992 | 17.044 | 44.602 | 8.507 | 26.710 | 0.814 |
| 0.49.0 B | 124 | 542.955 | 61.538 | 30.249 | 10.907 | 16.068 | 1.126 |

Run A activated before the 46-tick build finished. Its scenery peak covers only the first 16 ticks. Run B waited for the Axiom prompt before allowing the court to finish. The server counted 10 then 91 block displays. The prompt was present when polled 6.397 seconds after sending the start command, which includes first-time Null Realm preparation and client scheduling. Measure world creation and landing checks individually before attributing this delay.

Both completion samples finished under 50 ms. The full waiting sample still exceeded that budget. Display preparation shifts cold work to startup and the small samples do not establish an improvement in total cost. Keep the trial write synchronous until crash safety is demonstrated for any replacement.

## 0.50.0 • preparing the End

Two fresh isolated Paper 1.21.11 build 133 servers with Java 21, three active processors, 1,400 MiB heap, view distance 4 and simulation distance 3. Each used three offline Mineflayer clients. No resource pack rendering or audio playback was measured.

The operator creates the stage before starting a rehearsal. Opening the Null Realm still runs on the server thread. Paper loads six distinct chunks asynchronously. A scheduled task checks completion once per tick for up to 600 ticks. Chunk wait is elapsed wall time including polling, not server CPU time. The plugin rechecks the pads at rehearsal start and again during the normal crossing. The stage command, player movement and world generation are excluded from the later session and equip timings.

| Run | Realm open ms | Chunk wait ms | Verify ms | Checks and session ms | Equip ms | Court peak ms |
|---|---:|---:|---:|---:|---:|---:|
| One-use trial | 248.598 | 2553.296 | 2.878 | 190.165 | 83.187 | 26.452 |
| Gate and crossing | 362.191 | 2730.181 | 0.898 | 127.113 | 57.420 | 14.290 |

The first client observed the stage ready by 3.218 seconds after setup, including a duplicate request that was refused while loading. It received the Axiom prompt 316 ms after starting the legacy rehearsal. The earlier 0.49.0 poll at 6.397 seconds included initial realm preparation. The two measurements cover different work. Setup is earlier and still incurs synchronous world opening, session construction and equipment work.

The 2 ms court pacing check runs after each display. It can postpone a second display but cannot interrupt a slow first one. Both court peaks were below 50 ms. Gate processing reached 139.023 ms in the second run. The first run had a 103.957 ms awakening update at tick 1 and a 52.224 ms finale update logged after the 34.730 ms initial completion frame. The second JVM began startup during the first ending. Repeat on dedicated hardware before treating these observations as capacity estimates.

The second run's 1,172-tick finale sample averaged 20.00 TPS over 58.5 seconds. Server p95 and maximum were 7.355 and 199.231 ms. Plugin p95 and maximum were 2.562 and 90.601 ms. The plugin peak occurred at survival tick 984. These peaks may occur on separate ticks. No cause was isolated.

## 0.51.0 • simultaneous gate entry

A fresh loopback Paper 1.21.11 build 133 server used Java 21, three active processors, 1,400 MiB heap, view distance 4 and simulation distance 3. One vessel and 12 offline Mineflayer fighters used the ordinary End rehearsal. Fighters started on distinct lab blocks in the ring and crouched together. All qualified on the same tick. The gate admitted one per tick. The final entrant waited 11 additional ticks after the 20-tick hold. Client confirmations arrived 1.020 to 1.589 seconds after the test sent sneak inputs. All 13 End positions were distinct.

| Gate measurement | Peak ms |
|---|---:|
| Dragon check and pad selection | 1.877 |
| Return tracking and teleport | 36.985 |
| Enrolment and arrival cues | 1.843 |
| Whole entrance update | 37.603 |
| Court construction | 14.712 |

Peaks are independent. The 116-tick entry window ran at 20.03 TPS. Server p95 and maximum were 32.633 and 43.008 ms. Plugin update p95 and maximum were 18.042 and 37.676 ms. The previous 139.023 ms gate peak used only two fighters on a different server run. These observations do not establish a repeatable speedup or 48-client capacity. The queue limits transfers per tick but cannot interrupt a single slow transfer.

In the first run, only awakening used tick sprint. The mixed-speed profile cannot be used for normal TPS comparisons. The Null Realm crossing saved 13 return points with 217.9 ms elapsed including tick polling, and the slowest teleport took 91.01 ms. The peak scheduled update in the mixed sample was 221.984 ms.

A second run restarted the same server and used normal speed throughout. All 12 fighters qualified together again. Entry confirmations arrived from 0.993 to 1.556 seconds. Peak queue depth was 12, and the longest extra wait was 11 ticks. Pad selection peaked at 2.918 ms, transfer at 44.126 ms and enrolment at 1.229 ms. The entrance peak was 45.990 ms. During the 116-tick entry sample the server averaged 19.99 TPS with p95 and maximum of 31.982 and 78.879 ms. Plugin p95 and maximum were 18.185 and 46.043 ms. The longer gathering interval included a 69.988 ms scenery peak. Awakening tick 50 took 98.895 ms.

The normal-speed run's final rolling 1,200-tick sample averaged 20.00 TPS. Server p95 and maximum were 16.046 and 163.849 ms. Plugin p95 and maximum were 5.937 and 98.895 ms. All 13 arrived in the Null Realm with a 32.6 ms return-save wait including polling and 11.03 ms peak teleport time. Both tests used simulated hits, two active attackers and a manual phase-six reset. Neither tested a 12-fighter finale or client frame rates.

## 0.52.0 • 12-fighter finale

Isolated Paper 1.21.11 build 133 servers with Java 21, three active processors, 1,400 MiB heap, view distance 4 and simulation distance 3. Each fresh lab used one vessel and 12 offline Mineflayer fighters at normal tick speed. The gate admitted one per tick. Only two fighters attacked. Damage to fighters was simulated. Client rendering and audio were not tested.

The first run reached Phase VII before the attack script stopped early. Entrance processing peaked at 98.054 ms, court construction at 69.491 ms and the combined waiting update at 167.632 ms. Awakening tick 160 took 75.177 ms. The Phase VI crossing saved 13 returns in 75.9 ms including tick polling and the slowest teleport took 16.44 ms. The rolling 1,200-tick sample through the crossing averaged 20.00 TPS with a 107.324 ms server maximum.

The completed second run measured 46.569 ms peak entrance work and a 67.566 ms awakening update. The crossing recorded 123.2 ms waiting for return saves including polling and a 57.55 ms slowest transfer. The rolling 1,200-tick sample through that stage averaged 19.97 TPS with server and plugin maxima of 223.181 and 134.183 ms. Early requests do not guarantee a sub-50 ms crossing.

During a 1,150-tick sample of survival, the server averaged 20.00 TPS. Server p95 and maximum were 10.341 and 78.335 ms. Plugin p95 and maximum were 3.544 and 28.147 ms. This sample ended before the last two outer hits. The slowest individual fighter exit took 11.852 ms, and the final vessel return and cleanup took 11.074 ms. These are scoped timings and exclude other work on those ticks.

## 0.53.0 • mixed damage modes

One normal-speed 1,132-tick survival sample with eight automated fighters on the End stage averaged 20.00 TPS. Server p95 and maximum were 11.122 and 216.718 ms. Plugin p95 and maximum were 3.205 and 83.623 ms. The plugin reported slow updates at finale elapsed ticks 673 and 1063. Both preceded the first exposed fighter taking damage. The slowest fighter return took 19.556 ms and the vessel and cleanup took 13.762 ms. No client frame timings were collected.

## 0.58.0 • paired particle ticks

For each two-tick frame, the server sends alternating glyph and wave points on successive ticks. The full sequence still has 4,942 glyph samples and 1,428 wave samples. The busiest pair now splits 63 + 63 glyph points or 42 + 42 wave points. Orbital shards, pillars, halo and other concurrent effects also contribute to profiler peaks. This scheduling change does not reduce overall packet volume.

Fresh isolated Paper 1.21.11 build 133, Java 21, three active processors, 1,400 MiB heap, one vessel and four automated fighters at normal speed. A fighter recorded world particle coordinates. Comparing the received multiset against the original full frames at the stage altar to five decimal places matched all 6,370 expected points including repeats. This checks delivery, not rendering or exact arrival time.

| Awakening window | 0.57.0 | 0.58.0 |
| --- | ---: | ---: |
| Sample ticks | 438 | 438 |
| Peak particles per tick | 162 | 120 |
| Peak displays | 131 | 131 |
| Plugin p95 in ms | 17.075 | 7.005 |
| Plugin maximum in ms | 157.154 | 44.035 |
| Server maximum in ms | 198.624 | 68.909 |

Each column represents one run. Cold starts, CPU scheduling and garbage collection can affect latency. These observations do not establish a repeatable timing improvement. Server ticks still exceeded 50 ms.

## 0.59.0 • combat effects

A complete cast previously sent 18 points every second tick for six frames. It now sends nine each tick for twelve frames. Both schedules send 108 points. Each adjacent pair of points contributes one sample per tick, with alternating sides. The renderer caches local geometry for all seven schools and reuses the heading captured at cast time. This removes the per-sample location and two vector clones from the cast loop. Straight beam points use numeric world coordinates. The warning still checks loaded chunks and passable blocks at the original lane edges.

To repeat the connected check, use the same four fighters as 0.58.0. Put the vessel at (256.5, 81, 0.5) facing positive Z. Place the fighters 6, 8, 10 and 12 blocks down the lane. Face fighters one and four toward the vessel and fighter two away. Raise shields on one, two and four for the first Lance and Dominion, lowering them for the second Lance. Opt the first three into rehearsal damage. Capture particle coordinates on one fighter and compare each cast separately, including duplicate positions at convergence.

| Combat window | 0.58.0 | 0.59.0 |
| --- | ---: | ---: |
| Sample ticks | 429 | 427 |
| Plugin p95 in ms | 4.974 | 4.249 |
| Plugin maximum in ms | 54.579 | 51.306 |
| Server maximum in ms | 160.839 | 151.402 |
| Peak particles per tick | 148 | 189 |
| Impact packets | 980 | 980 |

One normal-speed run per build with automated inputs scheduled in wall time. Tick alignment varies between runs. The combined particle peak increased despite the smaller per-cast batches. No repeatable latency improvement is established. Profile overlapping lane warnings, shield arcs and hits separately before changing their schedules.

## 0.60.0 • overlapping impacts

A full uninterrupted hit sends 28 particles per eligible viewer. The previous schedule sent seven on alternate ticks. The current one sends four on every tick from zero through six. With three visible hits the maximum per viewer falls from 21 to 12 per tick. For five viewers with three eligible hits each, the impact-only ceiling falls from 105 to 60. The overall profiler peak includes other effects.

The same three-hit cap now applies across both odd and even ages. Under sustained overlapping hits, some older or newer bursts can lose samples when more than three are in range. A viewer's own nearby hit takes priority. The effect does not queue delayed work. Neither damage checks nor shield timing depend on the particle budget.

An additional Java-only stress run injected eight hits per tick for 600 ticks, cycling through 48 nearby targets and all seven authorities. Each of 48 simulated viewers checked the visible list every tick. Once all 48 were active, every viewer's own hit stayed first. The maximum was twelve calculated particle sends per viewer per tick. The pool expired after the final hits. This was a scheduling test, not a 48-client network test.

| Combat window | 0.59.0 | 0.60.0 |
| --- | ---: | ---: |
| Sample ticks | 427 | 427 |
| Plugin p95 in ms | 4.249 | 4.128 |
| Plugin maximum in ms | 51.306 | 80.342 |
| Server maximum in ms | 151.402 | 155.942 |
| Peak particles per tick | 189 | 155 |
| Impact packets | 980 | 980 |

One five-client run per version, using the previous section's attack sequence. The observing fighter received 56, 84 and 56 hit points in the three windows and 26, zero and 26 shield arc points, matching the expected coordinates for each version. The combined peak varies with the overlap of other effects. The lower particle peak did not translate into a lower worst-case update in this sample.

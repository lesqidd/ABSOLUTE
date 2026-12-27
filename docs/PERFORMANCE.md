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

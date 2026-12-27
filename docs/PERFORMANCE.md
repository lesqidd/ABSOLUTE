# Server performance • 0.17.0 rehearsal

Isolated Paper 1.21.11 build 133 with Java 21, 3 active processors, maximum heap 1250 MiB and view and simulation distances of 3. One synthetic run with no connected players in a pre-generated Null Realm. The same four chunks were held throughout. Each stage discarded 40 warmup ticks and measured 200 ticks. Values are milliseconds except where noted.

Server p95 is the nearest-rank 95th percentile of the tick duration reported by Paper. Update timing uses System.nanoTime around the scheduled task. It excludes independent event handlers, the tick-end statistics collector and client work. Counts are per-tick peaks. Heap is the whole JVM's current used heap at each stage boundary. Results from short stages can vary with garbage collection and background tasks.

| Stage | TPS | Server p95 / max | Update p95 / max | Displays | Particles | Heap MiB |
|---|---:|---:|---:|---:|---:|---:|
| Idle | 20.00 | 2.116 / 2.912 | 0.020 / 0.064 | 0 | 0 | 428 |
| Orbit | 20.00 | 0.894 / 1.161 | 0.316 / 0.540 | 7 | 48 | 360 |
| Overlap | 20.00 | 1.160 / 52.479 | 0.321 / 0.661 | 31 | 336 | 370 |

The overlap run had a server spike above 50 ms. The cause is unknown. No active benchmark displays remained after cleanup. The idle p95 exceeded both effects stages, so these samples cannot isolate the cost of effects by subtracting the baseline. No connected clients received packets and no combat logic ran in this benchmark. Repeat with live groups, full abilities, network load and client frame-time capture before making capacity claims.

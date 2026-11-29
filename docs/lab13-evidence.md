# Laboratory Work 13 — Performance Evidence

## Variant 5

- Cache: Caffeine
- Cached method: CatalogueService.search
- Asynchronous task: Search-index update
- Scheduled task: Cache warm-up, fixedDelay 5 minutes
- Endpoint delay: 350 ms
- Tomcat platform thread pool: 20 threads
- Measurement concurrency: 200
- Total requests per measurement: 2000
- Load generator: oha 1.17.0

## 1. Performance Measurement Results

| Configuration | Concurrency | req/s | p50, ms | p99, ms | Errors |
|---|---:|---:|---:|---:|---:|
| MVC, platform threads (20) | 200 | 97.4382 | 3534.9 | 3849.8 | 848 |
| MVC, virtual threads | 200 | 694.9697 | 355.5166 | 387.2364 | 523 |
| WebFlux, Mono.delay | 200 | 622.4961 | 351.9877 | 382.7152 | 240 |
| WebFlux, Thread.sleep on the event loop | 200 | 280.5950 | 3574.2 | 7100.6 | 1808 |
| WebFlux, sleep on boundedElastic | 200 | 312.5701 | 705.7 | 1429.1 | 448 |

## 2. Successful and Failed Requests

| Configuration | HTTP 200 | Failed | Success rate |
|---|---:|---:|---:|
| MVC, platform threads | 1152 | 848 | 57.60% |
| MVC, virtual threads | 1477 | 523 | 73.85% |
| WebFlux, Mono.delay | 1760 | 240 | 88.00% |
| WebFlux, blocking | 192 | 1808 | 9.60% |
| WebFlux, boundedElastic | 1552 | 448 | 77.60% |

## 3. Theoretical Throughput Ceiling

According to Little's Law:

L = λ × W

λ = L / W

N = 20 threads

W = 350 ms = 0.350 seconds

Maximum theoretical throughput:

20 / 0.350 = 57.14 requests per second.

The measured platform-thread warm-up throughput was 56.2988 requests per second, which was close to the theoretical ceiling.

During the main measurement, oha reported 97.4382 requests per second, but this included failed requests.

The actual successful throughput was:

1152 / 20.5258 = 56.12 successful requests per second.

Therefore, the successful throughput remained below the theoretical ceiling of 57.14 requests per second.

## 4. Performance Analysis Using Little's Law

1. With 20 platform threads and a waiting time of 350 ms, Little's Law predicts a throughput ceiling of 57.14 requests per second, which is consistent with my measured successful throughput of 56.12 requests per second.

2. Virtual threads made waiting cheaper and reduced the median response time from 3534.9 ms to 355.5166 ms because sleeping requests did not need to occupy platform threads continuously.

3. The non-blocking WebFlux endpoint achieved an 88% success rate and a median response time of 351.9877 ms because Mono.delay allowed many requests to wait without blocking a thread.

4. Using Thread.sleep directly in the reactive endpoint blocked event-loop threads, increased the p99 latency to 7100.6 ms, and reduced the success rate to 9.60%.

5. Moving the blocking operation to boundedElastic improved the success rate to 77.60% and reduced p99 latency to 1429.1 ms, but its limited worker pool still caused requests to wait.

## 5. Measurement Limitations

Connection resets and other connection errors occurred during high-concurrency measurements. Possible causes include operating system resource limits and server connection-handling limits, although the exact cause was not independently verified.

All failed requests were included in the evidence table. The reported requests-per-second values are the original oha measurements and should not be confused with successful HTTP throughput.

## 6. Conclusion

The experiment demonstrated the differences between platform threads, virtual threads, and reactive programming. WebFlux with Mono.delay achieved the highest success rate under the measured workload. Virtual threads also significantly reduced latency while preserving the traditional Spring MVC programming model.

For the existing catalogue application, I would choose Spring MVC with virtual threads because the application already uses Spring MVC, JPA, and blocking database operations. This approach improves concurrency without requiring a complete migration to reactive database access.
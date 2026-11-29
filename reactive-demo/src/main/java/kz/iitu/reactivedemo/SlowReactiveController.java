package kz.iitu.reactivedemo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Map;

@RestController
public class SlowReactiveController {

    @GetMapping("/slow")
    public Mono<Map<String, Object>> slow() {
        return Mono.delay(Duration.ofMillis(350))
                .map(t -> Map.of(
                        "ok", true,
                        "thread", Thread.currentThread().getName()
                ));
    }

    @GetMapping("/blocking")
    public Mono<Map<String, Object>> blocking() {
        return Mono.<Map<String, Object>>fromCallable(() -> {
            Thread.sleep(350);
            return Map.of(
                    "ok", true,
                    "thread", Thread.currentThread().getName()
            );
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
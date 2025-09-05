package org.booleanuk.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("api/mono")
public class MainMonoController {

    @GetMapping("hello")
    public Mono<String> hello() {

        return Mono.just("Hello");
    }

    @GetMapping("uuid")
    public Mono<String> uuid() {

        return Mono.fromSupplier(() -> UUID.randomUUID().toString())
                .map(u -> "generated=" + u);
    }

    @GetMapping("maybe")
    public Mono<ResponseEntity<String>> myabe(@RequestParam Optional<String> name) {

        return Mono.justOrEmpty(name)
                .map(n -> ResponseEntity.ok("Hi " + name.get()))
                .defaultIfEmpty(ResponseEntity.ok("Hi guest"));
    }

    @GetMapping("delayed")
    public Mono<String> delayed() {

        return Mono.delay(Duration.ofMillis(2000))
                .map(tick -> "ready after 2 sec");
    }

    @GetMapping("fromCallable")
    public Mono<String> fromCallable() {

        return Mono.fromCallable(() -> {
            Thread.sleep(2000);
            return "ready after 2 sec";
        }).subscribeOn(Schedulers.boundedElastic());
    }
}

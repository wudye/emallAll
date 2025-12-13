package com.mwu.mock;



import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/baApi")
public class BaApiController {

    private final Random random = new Random();

    @GetMapping("/health")
    public Mono<String> health() {
        return Mono.just("OK");
    }

    @PostMapping(path = "/items", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.TEXT_PLAIN_VALUE)
    public Mono<String> postItem(@RequestBody Map<String, Object> payload) {
        return Mono.just("received: " + payload.toString());
    }

    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamEvents() {
        return Flux.interval(Duration.ofSeconds(1))
                .map(i -> "event-" + i)
                .take(10);
    }

    @GetMapping("/unstable")
    public Mono<String> unstable() {
        if (random.nextDouble() < 0.5) {
            return Mono.just("ok");
        } else {
            return Mono.error(new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "simulated failure"));
        }
    }
}

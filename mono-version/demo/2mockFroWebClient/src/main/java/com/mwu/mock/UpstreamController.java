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
@RequestMapping("/")
public class UpstreamController {

    private final Random random = new Random();



    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP I am a mock service",
                "timestamp", System.currentTimeMillis()
        );
    }



    @PostMapping(path = "/items", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.TEXT_PLAIN_VALUE)
    public Mono<String> postItem(@RequestBody Map<String, Object> payload) {
        // 简单回显，实际可保存到 DB 或做其它处理
        return Mono.just("received: " + payload.toString());
    }

    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamEvents() {
        // 每秒发一个事件，发送 10 个后完成
        return Flux.interval(Duration.ofSeconds(1))
                .map(i -> "event-" + i)
                .take(10);
    }

    @GetMapping("/unstable")
    public Mono<String> unstable() {
        // 50% 概率返回 500，用于测试重试逻辑
        if (random.nextDouble() < 0.5) {
            return Mono.just("ok");
        } else {
            return Mono.error(new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "simulated failure"));
        }
    }
}

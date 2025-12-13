package com.mwu.one.demo.restTemplateVSWebClient.webClient;



import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ExternalApiController {

    private final ExternalApiService service;

    public ExternalApiController(ExternalApiService service) {
        this.service = service;
    }

    // 只检查本服务，不使用 WebClient
    @GetMapping("/nohealth")
    public ResponseEntity<?> nohealth() {
        return ResponseEntity.ok(service.getHealth());
    }
    @GetMapping("/aaa")
    public Mono<ResponseEntity<String>> health() {
        System.out.println("Received /api/health request");
        return service.getHealth()
                .map(body -> ResponseEntity.ok(body))
                .onErrorResume(e ->
                        Mono.just(ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("upstream error: " + e.getMessage()))
                );
    }

    @GetMapping("/health-retrieve")
    public Mono<ResponseEntity<String>> healthRetrieve() {
        return service.getHealthRetrieve().map(ResponseEntity::ok);
    }

    @GetMapping("/health-status")
    public Mono<ResponseEntity<String>> healthWithStatus() {
        return service.getHealthWithStatus().map(ResponseEntity::ok);
    }

    @PostMapping("/items")
    public Mono<ResponseEntity<String>> postItem(@RequestBody Map<String, Object> body) {
        return service.postItem(body).map(ResponseEntity::ok);
    }

    @GetMapping(value = "/sse", produces = "text/event-stream")
    public Flux<String> sseStream() {
        return service.streamEvents();
    }

    @GetMapping("/block-test")
    public ResponseEntity<String> blockTest() {
        String result = service.blockForTest();
        return ResponseEntity.ok(result);
    }
}

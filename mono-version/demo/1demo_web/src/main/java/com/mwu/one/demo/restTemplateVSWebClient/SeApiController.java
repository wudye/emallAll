package com.mwu.one.demo.restTemplateVSWebClient;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.Map;

/*
无论是 RestTemplate 还是 WebClient，如果它们能向任意 URL 发起请求，都会带来 SSRF（Server‑Side Request Forgery）、内网访问泄露、访问云实例元数据（如 AWS IMDS）、端口扫描、资源耗尽与日志/缓存中泄露敏感数据等风险。非阻塞与否不改变 SSRF 风险，只影响线程使用与性能。
RestTemplate 是阻塞的：发起请求时会占用调用线程（Servlet 线程池里的线程）。如果你用 RestTemplate 同一个进程/同一端口去调用自己，且请求处理需要新的 servlet 线程来响应，就可能出现线程池耗尽 -> 自调用阻塞/死锁/超时的问题（典型场景：N 个请求互相等待新的线程来处理内部请求，池被耗尽）。
WebClient 是非阻塞的：使用 Reactor/Netty 的异步 HTTP 客户端，不会像 RestTemplate 那样直接占用 servlet 请求线程，因此更不容易因为线程池耗尽而死锁。它可以在同一进程内「代理」或转发流（SSE）而不阻塞事件循环（前提是不在事件循环里做阻塞调用）。
但注意两点：
非阻塞不等于不存在风险——如果你的路由逻辑直接把某个端点转发到自己（A 调 A），无论 RestTemplate 还是 WebClient 都会形成逻辑上的无限递归，最终导致资源耗尽或堆栈/连接耗尽。
在混合场景（在响应式代码里调用阻塞的 RestTemplate、或在 Servlet 应用里用 WebClient 但随后做阻塞操作）仍会引起问题。
对你选中的代码（sseRe）：它用 reWebClient 请求 reBase + "/sse"。如果 reBase 真的是同一应用且 /sse 最终路由回 sseRe 本身，就会形成循环；如果 /sse 是另一个独立的端点（例如 reApi 在另一个应用或是不同控制器的 SSE 源），WebClient 会安全地把事件流代理出来而不会因线程池阻塞而死锁。
 */
@RestController
@RequestMapping("/seApi")
public class SeApiController {

    private final RestTemplate restTemplate;
    private final WebClient reWebClient;
    private final WebClient baWebClient;
    private final String reBase;
    private final String baBase;

    public SeApiController(RestTemplate restTemplate,
                           @Value("${re.base-url:http://localhost:8080/reApi}") String reBase,
                           @Value("${ba.base-url:http://localhost:8081/baApi}") String baBase,
                           WebClient.Builder webClientBuilder) {
        this.restTemplate = restTemplate;
        this.reBase = trimTrailingSlash(reBase);
        this.baBase = trimTrailingSlash(baBase);
        this.reWebClient = webClientBuilder.baseUrl(this.reBase).build();
        this.baWebClient = webClientBuilder.baseUrl(this.baBase).build();
    }

    private static String trimTrailingSlash(String url) {
        return (url != null && url.endsWith("/")) ? url.substring(0, url.length() - 1) : url;
    }

    @GetMapping("/health/re")
    public ResponseEntity<String> healthRe() {
        return getSimple(this.reBase + "/health");
    }

    @GetMapping("/health/ba")
    public ResponseEntity<String> healthBa() {
        return getSimple(this.baBase + "/health");
    }

    @PostMapping("/items/re")
    public ResponseEntity<String> postItemsRe(@RequestBody Map<String, Object> payload) {
        return postSimple(this.reBase + "/items", payload);
    }

    @PostMapping("/items/ba")
    public ResponseEntity<String> postItemsBa(@RequestBody Map<String, Object> payload) {
        return postSimple(this.baBase + "/items", payload);
    }

    @GetMapping("/unstable/re")
    public ResponseEntity<String> unstableRe() {
        return getSimple(this.reBase + "/unstable");
    }

    @GetMapping("/unstable/ba")
    public ResponseEntity<String> unstableBa() {
        return getSimple(this.baBase + "/unstable");
    }

    @GetMapping(value = "/sse/re", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> sseRe() {
        return reWebClient.get()
                .uri("/sse")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .retrieve()
                .bodyToFlux(String.class);
    }

    @GetMapping(value = "/sse/ba", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> sseBa() {
        return baWebClient.get()
                .uri("/sse")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .retrieve()
                .bodyToFlux(String.class);
    }

    private ResponseEntity<String> getSimple(String url) {
        try {
            String body = restTemplate.getForObject(url, String.class);
            return ResponseEntity.ok(body);
        } catch (HttpStatusCodeException ex) {
            return ResponseEntity.status(ex.getStatusCode()).body(ex.getResponseBodyAsString());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
        }
    }

    private ResponseEntity<String> postSimple(String url, Object payload) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Object> req = new HttpEntity<>(payload, headers);
            ResponseEntity<String> resp = restTemplate.postForEntity(url, req, String.class);
            return ResponseEntity.status(resp.getStatusCode()).headers(resp.getHeaders()).body(resp.getBody());
        } catch (HttpStatusCodeException ex) {
            return ResponseEntity.status(ex.getStatusCode()).body(ex.getResponseBodyAsString());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
        }
    }
}

package com.mwu.one.demo.restTemplateVSWebClient.webClient;


import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.Map;

@Service
public class ExternalApiService {

    private final WebClient webClient;

    public ExternalApiService(WebClient webClient) {
        this.webClient = webClient;
    }

    /*
    /health 是一个相对路径：它不是浏览器/前端的 URL，而是 WebClient 发起请求时附加在 WebClient 的 baseUrl 后面的上游接口路径。举例：
如果 WebClient 的 baseUrl 是 http://localhost:8081，则 .uri("/health") 最终请求为 `http://localhost:8081/health`。
如果 baseUrl 错误地指向 http://localhost:8080，就会变成自调用（可能导致循环或超时）。
     */
    // 非阻塞调用，返回 Mono<String>
    public Mono<String> getHealth() {
        Mono<String> mono = webClient.get()
                .uri("/health")
                .exchangeToMono(response -> {
                    var status = response.statusCode();
                    return response.bodyToMono(String.class)
                            .defaultIfEmpty("")
                            .doOnNext(body -> System.out.println("Upstream status: " + status + ", body: " + body))
                            .flatMap(body -> {
                                if (status.is2xxSuccessful()) return Mono.just(body);
                                return Mono.error(new RuntimeException("Upstream " + status + " - " + body));
                            });
                });
        mono.subscribe(
                value -> System.out.println("Received: " + value),
                error -> System.err.println("Error: " + error),
                () -> System.out.println("Completed")
        );
        System.out.println(mono.block()); // 仅用于调试，阻塞获取结果打印（不推荐在生产代码中使用）
        return mono;
    }

    private Mono<Throwable> handleError(ClientResponse resp) {
        return resp.bodyToMono(String.class)
                .defaultIfEmpty("empty body")
                .flatMap(body -> Mono.error(new RuntimeException("Upstream error: " + resp.statusCode() + " - " + body)));
    }

    // 仅在特殊场景下需要同步调用（并不推荐），可使用 .block()
    public String getHealthBlocking() {
        System.out.println("Starting blocking call to /health");
        String res = getHealth().block();
        System.out.println("Blocking result: " + res);
        return res;
    }



    // 获取状态码与 body，非 2xx 抛异常
    public Mono<String> getHealthWithStatus() {
        return webClient.get()
                .uri("/health")
                .exchangeToMono(response -> {
                    var status = response.statusCode();
                    return response.bodyToMono(String.class)
                            .defaultIfEmpty("")
                            .doOnNext(body -> System.out.println("Upstream status: " + status + ", body: " + body))
                            .flatMap(body -> {
                                if (status.is2xxSuccessful()) return Mono.just(body);
                                return Mono.error(new RuntimeException("Upstream " + status + " - " + body));
                            });
                });
    }

    // POST JSON 示例
    public Mono<String> postItem(Map<String, Object> payload) {
        return webClient.post()
                .uri("/items")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(String.class);
    }

    // SSE / 流式响应示例（返回 Flux）
    public Flux<String> streamEvents() {
        return webClient.get()
                .uri("/sse")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .retrieve()
                .bodyToFlux(String.class)
                .doOnNext(evt -> System.out.println("SSE event: " + evt));
    }

    // 带重试的调用（遇到网络错误重试）
    public Mono<String> getWithRetry() {
        return webClient.get()
                .uri("/unstable")
                .retrieve()
                .bodyToMono(String.class)
                .retryWhen(Retry.backoff(3, Duration.ofMillis(200))
                        .filter(throwable -> throwable instanceof WebClientRequestException));
    }

    // 简单 GET，使用 retrieve\(\) 直接拿 body
    public Mono<String> getHealthRetrieve() {
        return webClient.get()
                .uri("/health")
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(body -> System.out.println("Received body: " + body));
    }
    // 在测试或迁移时可短暂阻塞获取结果（不推荐在生产业务线程使用）
    public String blockForTest() {
        return getHealthRetrieve().block();
    }
}

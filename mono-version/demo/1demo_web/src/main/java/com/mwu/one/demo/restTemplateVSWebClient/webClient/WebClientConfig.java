package com.mwu.one.demo.restTemplateVSWebClient.webClient;


import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/*
WebClient 是 Spring WebFlux 提供的非阻塞式 HTTP 客户端，适合高并发场景。
WebClient 的 base URL 是创建 WebClient 时设置的基础地址，用来和你请求中的相对路径拼接
（例如 baseUrl = http://api.example.com，uri("/health") 最终请求 http://api.example.com/health`）。如果把 base URL 设置为当前应用（例如 http://localhost:8080`），并且请求的是相对路径，会造成自调用循环

WebClient 的 baseUrl 是发送请求时的「上游服务地址基础部分」。例如 baseUrl = http://api.example.com 且使用 uri("/health") 时，最终请求目标是 `http://api.example.com/health`。
这不是前端 URL。前端（或 Postman）请求的是你的后端，例如 http://localhost:8080/api/health`。后端收到请求后可能会用 WebClient 再去请求别的「上游」服务（由 base-url` 指定）。
如果你把 base-url 配成 http://localhost:8080（也就是指向自己），后端就会调用自己，造成自调用循环与超时。
 */
@Configuration
public class WebClientConfig {

    @Bean
    public WebClient externalApiWebClient(
            @Value("${external.api.base-url:http://localhost:8081}") String baseUrl,
            @Value("${external.api.connect-timeout-ms:3000}") int connectTimeoutMs,
            @Value("${external.api.response-timeout-seconds:5}") int responseTimeoutSeconds) {

        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeoutMs)
                .responseTimeout(Duration.ofSeconds(responseTimeoutSeconds))
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(responseTimeoutSeconds, TimeUnit.SECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(responseTimeoutSeconds, TimeUnit.SECONDS)));

        return WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .baseUrl(baseUrl)
                .build();
    }

    private ExchangeFilterFunction logRequest() {
        return ExchangeFilterFunction.ofRequestProcessor(req -> {
            System.out.println("WebClient Request: " + req.method() + " " + req.url());
            return Mono.just(req);
        });
    }

    private ExchangeFilterFunction logResponse() {
        return ExchangeFilterFunction.ofResponseProcessor(resp -> {
            System.out.println("WebClient Response status: " + resp.statusCode());
            return Mono.just(resp);
        });
    }
}

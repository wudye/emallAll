package com.mwu.one.demo.restTemplateVSWebClient.webClient;

import reactor.core.publisher.Mono;

/*
Mono 是 Project Reactor 提供的一个响应式类型，用于表示一个异步计算的结果，该结果要么产生 0 个值（完成或空），要么产生 1 个值，可能还会伴随一个错误。常用于 Spring WebFlux 中表示单个异步响应（例如 HTTP 返回体）。
要点总结：
表示 0..1 个元素（与 Flux 的 0..N 区别）。
惰性（只有在订阅时才执行）。
非阻塞、可组合，提供丰富的操作符（map、flatMap、onErrorResume 等）。
在框架层常直接返回给控制器方法（如 Mono<ResponseEntity<T>>），框架会自动订阅并写回响应。
若需阻塞取值可使用 .block()（不推荐在反应式线程中使用）。
 */
public class MonoExample {
    public static void main(String[] args) {
        Mono<String> mono = Mono.just("Hello, Mono!")
                .map(s ->s.toUpperCase())
                .flatMap(s -> Mono.just(s + " Welcome to WebClient."))
                .onErrorResume(e -> Mono.just("Error: " + e.getMessage()));



        mono.subscribe(System.out::println);

        mono.subscribe(
                value -> System.out.println("Received: " + value),
                error -> System.err.println("Error: " + error),
                () -> System.out.println("Completed")
        );
        String result = mono.block();
        System.out.println("Blocking result: " + result);
    }
}

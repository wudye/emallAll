package com.mwu.one.demo.restTemplateVSWebClient.restTemplate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/*
RestTemplate 是 Spring 提供的同步（阻塞）HTTP 客户端模板类（位于 spring-web），
用于以更高层次的 API 发起 HTTP 请求并自动进行序列化/反序列化。常用方法有 getForObject、getForEntity、postForEntity、exchange 等，
内部通过 HttpMessageConverter 处理请求/响应体。
它可配置超时、拦截器、错误处理器和请求工厂（连接池等）。在 Spring 5 之后，官方推荐在新项目中优先使用非阻塞的 WebClient，但 RestTemplate 在大量经典同步场景仍然常用。
 */
@Configuration
public class RestTemplateConfig {

    /*
    区别概述
第一个 restTemplate()：直接 new RestTemplate()，无超时等额外配置，使用 Spring 的默认设置。
第二个 restTemplate(RestTemplateBuilder builder)：通过 RestTemplateBuilder 构建，指定了 SimpleClientHttpRequestFactory 并设置了连接超时和读取超时（示例中分别为 5s / 10s），更可配置且可注入 RestTemplateBuilder 提供的其他定制能力。
依赖与用途
第一个不依赖其他 bean，快速返回一个默认客户端，适合不需自定义的场景。
第二个依赖 RestTemplateBuilder（由 Spring Boot 提供），适合需要统一配置超时/拦截器/消息转换器等场景。

    @Bean
    @ConditionalOnMissingBean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
     */
    // @ConditionalOnMissingBean，意图是“只有当容器中没有 RestTemplate 时才创建
    @Value("${external.backend.base-url:http://localhost:8001}")
    private String baseUrl;

    // 可在需要时把 baseUrl 暴露给其他类（或通过 @Value 注入）
    @Bean
    public String externalApiBaseUrl() {
        return baseUrl;
    }

    @Bean
    public RestTemplate restTemplate() {
        var factory = new HttpComponentsClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(5000);
        return new RestTemplate(factory);
    }
}

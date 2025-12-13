package com.mwu.autoConfig.demo.restTemplate;

import com.mwu.autoConfig.demo.restTemplate.LastNLinesResponseInterceptor;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.boot.web.client.RestTemplateCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Configuration
public class RestTemplateCustomizers {

    @Bean
    public RestTemplateCustomizer restTemplateCustomizer() {
        return restTemplate -> {
            ClientHttpRequestInterceptor loggingInterceptor = (request, body, execution) -> {
                System.out.println("Request URI: " + request.getURI());
                System.out.println("Request Method: " + request.getMethod());
                System.out.println("Request Headers: " + request.getHeaders());
                return execution.execute(request, body);
            };
            // 不覆盖已有拦截器，改为在现有列表中添加
            List<ClientHttpRequestInterceptor> interceptors = restTemplate.getInterceptors();
            if (interceptors == null) {
                interceptors = new ArrayList<>();
            }
            interceptors.add(loggingInterceptor);
            restTemplate.setInterceptors(interceptors);

            // 保证响应体可重复读取
            restTemplate.setRequestFactory(
                    new BufferingClientHttpRequestFactory(new SimpleClientHttpRequestFactory())
            );
        };
    }

    @Bean("customRestTemplate")
    public RestTemplate customRestTemplate(ObjectProvider<RestTemplateBuilder> builderProvider) {
        int connectTimeoutMs = 3_000;
        int readTimeoutMs = 10_000;

        /*
        CloseableHttpClient 是 Apache HttpComponents HttpClient（这里是 5.x 版本）提供的一个可关闭的同步 HTTP
         客户端实现（类路径为 org.apache.hc.client5.http.impl.classic.CloseableHttpClient）。
         它负责执行 HTTP 请求并管理连接池、超时、重试、认证、代理、TLS 等配置。因为实现了 Closeable，
         在不再使用时应调用 close() 以释放底层连接和线程池资源。Spring 中常与 HttpComponentsClientHttpRequestFactory 配合
         ，用于替换 RestTemplate 的默认请求工厂以获得更强的 HTTP 能力和可配置性。

         */
        CloseableHttpClient httpClient = HttpClientBuilder.create()
                .build();

        /*
        HttpComponentsClientHttpRequestFactory 是 Spring 的一个 ClientHttpRequestFactory 实现，
        用于让 RestTemplate 使用 Apache HttpComponents 的 CloseableHttpClient 作为底层 HTTP 客户端。它相较于默认的
        SimpleClientHttpRequestFactory 提供连接池、精细的超时/重试/认证/代理/TLS 配置等高级能力。通常会和
        BufferingClientHttpRequestFactory 组合以允许拦截器多次读取响应体。注意：CloseableHttpClient 用完需要关闭以释放资源。

         */
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);
        factory.setConnectTimeout(connectTimeoutMs);
        factory.setReadTimeout(readTimeoutMs);

        // header 拦截器
        ClientHttpRequestInterceptor headerInterceptor = (request, body, execution) -> {
            request.getHeaders().add("X-App-Name", "my-app");
            return execution.execute(request, body);
        };

        // 保留最后 10 行的拦截器
        LastNLinesResponseInterceptor last10Interceptor = new LastNLinesResponseInterceptor(10);

        RestTemplateBuilder builder = builderProvider.getIfAvailable();
        if (builder != null) {
            return builder
                    // 包装为 BufferingClientHttpRequestFactory，保证拦截器能读取并替换响应体
                    .requestFactory(() -> new BufferingClientHttpRequestFactory(factory))
                    .additionalInterceptors(last10Interceptor, headerInterceptor)
                    .build();
        }

        // 同样包装 factory
        RestTemplate rt = new RestTemplate(new BufferingClientHttpRequestFactory(factory));
        rt.getInterceptors().add(last10Interceptor);
        rt.getInterceptors().add(headerInterceptor);
        return rt;
    }
}

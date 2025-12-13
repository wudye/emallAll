package com.mwu.one.demo.restTemplateVSWebClient.restTemplate;


import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class ExternalApiServiceSync {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public ExternalApiServiceSync(RestTemplate restTemplate, String externalApiBaseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = externalApiBaseUrl.endsWith("/") ? externalApiBaseUrl.substring(0, externalApiBaseUrl.length()-1) : externalApiBaseUrl;
    }

    // 简单 GET，阻塞
    public String getHealthSync() {
        try {
            return restTemplate.getForObject(baseUrl + "/health", String.class);
        } catch (HttpStatusCodeException ex) {
            throw new RuntimeException("upstream error: " + ex.getStatusCode() + " " + ex.getResponseBodyAsString(), ex);
        } catch (Exception ex) {
            throw new RuntimeException("request failed: " + ex.getMessage(), ex);
        }
    }

    // 获取状态码与 body
    public String getHealthWithStatusSync() {
        try {
            ResponseEntity<String> resp = restTemplate.getForEntity(baseUrl + "/health", String.class);
            if (resp.getStatusCode().is2xxSuccessful()) {
                return resp.getBody();
            }
            throw new RuntimeException("Upstream " + resp.getStatusCode() + " - " + resp.getBody());
        } catch (HttpStatusCodeException ex) {
            throw new RuntimeException("upstream error: " + ex.getStatusCode() + " " + ex.getResponseBodyAsString(), ex);
        }
    }

    // POST JSON，阻塞
    public String postItemSync(Map<String, Object> payload) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
            return restTemplate.postForObject(baseUrl + "/items", request, String.class);
        } catch (HttpStatusCodeException ex) {
            throw new RuntimeException("upstream error: " + ex.getStatusCode() + " " + ex.getResponseBodyAsString(), ex);
        }
    }

    // 在阻塞代码中直接调用（等同于 getHealthSync）
    public String blockForTestSync() {
        return getHealthSync();
    }

    // 注意：SSE / 流式响应不适合用 RestTemplate 原生处理，建议使用 WebClient 或专门的 HTTP 客户端实现流式消费
}

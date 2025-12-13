package com.mwu.one.demo.restTemplateVSWebClient.restTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/*
是的，RestTemplate 会向指定后端 URL 发起同步 HTTP 请求，并把后端返回的响应体取回到调用方法里（作为 String、指定的 POJO、或 ResponseEntity）。
你的两种实现作用：
fetchDataFieldUsingJackson：先把后端响应当作 String，用 Jackson 解析 JSON，再取出 data 字段（若是字符串用 asText()，否则用 toString()）。适合后端返回任意 JSON 且只需部分字段的场景。
fetchDataFieldUsingDto：直接让 RestTemplate 把响应反序列化为 ApiResponse 类，返回 getData()。适合后端响应结构固定且有对应 DTO 的场景。
其它常用方法：getForObject（直接返回 body）、getForEntity（返回 ResponseEntity 包含 status/headers/body）、postForEntity、exchange（支持任意方法和自定义 HttpEntity）。
注意事项：
RestTemplate 是阻塞的，不适合 SSE/流式长连接或高并发非阻塞场景；那类场景用 WebClient。
如果启动时出现 NoClassDefFoundError（如缺 org.apache.hc.client5.http.classic.HttpClient），说明你在 RestTemplateConfig 使用了 HttpComponentsClientHttpRequestFactory 但没加 Apache HttpClient5 依赖。解决办法：要么在 pom.xml 加入 httpclient5，要么改用 SimpleClientHttpRequestFactory（无需额

 */
@Service
public class MyService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();


    public MyService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String fetchDataFromApi(String url) {
        return restTemplate.getForObject(url, String.class);
    }


    // 方法1：用 Jackson 解析 JSON 并取出 data 字段（如果 data 是字符串用 asText()，否则用 toString()）
    public String fetchDataFieldUsingJackson(String url) {
        try {
            String body = restTemplate.getForObject(url, String.class);
            if (body == null) {
                return null;
            }
            JsonNode root = objectMapper.readTree(body);
            JsonNode dataNode = root.path("data");
            return dataNode.isMissingNode() || dataNode.isNull() ? null : (dataNode.isTextual() ? dataNode.asText() : dataNode.toString());
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse response", e);
        }
    }

    // 方法2：反序列化为 DTO（需要后端返回结构匹配 ApiResponse）
    public Object fetchDataFieldUsingDto(String url) {
        ResponseEntity<ApiResponse> resp = restTemplate.getForEntity(url, ApiResponse.class);
        ApiResponse body = resp.getBody();
        return body == null ? null : body.getData();
    }
        // 使用 getForObject，直接返回响应体（适合只需 body 的简单场景）
    public String getForObjectExample(String url) {
        return restTemplate.getForObject(url, String.class);
    }

    // 使用 getForEntity，可以拿到 ResponseEntity（包含 status、headers、body）
    public ResponseEntity<String> getForEntityExample(String url) {
        return restTemplate.getForEntity(url, String.class);
    }

    // 使用 postForEntity 发送 POST 并获取 ResponseEntity
    public ResponseEntity<String> postForEntityExample(String url, Object request) {
        return restTemplate.postForEntity(url, request, String.class);
    }

    // 使用 exchange 支持任意 HTTP 方法和自定义 HttpEntity（headers/body）
    public ResponseEntity<String> exchangeExample(String url, HttpMethod method, HttpEntity<?> entity) {
        return restTemplate.exchange(url, method, entity, String.class);
    }
}


package com.mwu.autoConfig.demo.restTemplate;


import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/*

restTemplate.getForObject(url, String.class) 会发起 HTTP 请求并把响应体转换为 String，对于网页就是返回该页面的 HTML 源码（文本）。
restTemplate.getForEntity(url, String.class) / exchange(...) 可以拿到 ResponseEntity，包含响应体、状态码和响应头（可从头部看 Content-Type 和字符集）。
转换使用 Spring 的 message converters，会遵循响应头里的 Content-Type/charset；如果服务未指明字符集，字符解码可能依赖默认编码（建议检查响应头或使用 byte[] 获取原始二进制再手动解码）。
若需解析 HTML，建议用 Jsoup 等 HTML 解析库；若需二进制（图片、压缩内容等），使用 byte[]。
 */
@RestController
@RequestMapping("/re")
public class TestRestTemplateController {

    private final RestTemplate defaultRestTemplate;
    private final RestTemplate customRestTemplate;

    public TestRestTemplateController(RestTemplate defaultRestTemplate,
                                      @Qualifier("customRestTemplate") RestTemplate customRestTemplate) {
        this.defaultRestTemplate = defaultRestTemplate;
        this.customRestTemplate = customRestTemplate;
    }

    // 1) 简单 GET 使用默认 RestTemplate
    @GetMapping("/default/get")
    public ResponseEntity<String> defaultGet(@RequestParam("url") String url) {
        try {
            String body = defaultRestTemplate.getForObject(url, String.class);
            String last10 = lastNLines(body, 10);

            System.out.println("defaultGet called with url: " + url + ", response body" + last10);
            return ResponseEntity.ok(last10);
        } catch (RestClientException ex) {
            return ResponseEntity.status(500).body("defaultGet error: " + ex.getMessage());
        }
    }
    private String lastNLines(String text, int n) {
        if (text == null || text.isEmpty()) return "";
        String[] lines = text.split("\\R"); // 支持任意换行符
        int start = Math.max(0, lines.length - n);
        return String.join("\n", java.util.Arrays.copyOfRange(lines, start, lines.length));
    }

    // 2) 简单 GET 使用自定义 RestTemplate
    @GetMapping("/custom/get")
    public ResponseEntity<String> customGet(@RequestParam("url") String url) {
        try {
            String body = customRestTemplate.getForObject(url, String.class);
            String last10 = lastNLines(body, 10);
            System.out.println("defaultGet called with url: " + url + ", response body" + body.length() + " chars, last 10 lines:\n" + last10.length());

            return ResponseEntity.ok(body);
        } catch (RestClientException ex) {
            return ResponseEntity.status(500).body("customGet error: " + ex.getMessage());
        }
    }

    // 3) POST（转发 JSON body）- 默认 RestTemplate
    @PostMapping("/default/post")
    public ResponseEntity<String> defaultPost(@RequestParam("url") String url,
                                              @RequestBody String jsonBody,
                                              @RequestHeader(required = false) HttpHeaders headers) {
        try {
            HttpEntity<String> request = new HttpEntity<>(jsonBody, headers);
            ResponseEntity<String> resp = defaultRestTemplate.postForEntity(url, request, String.class);
            System.out.println("defaultGet called with url: " + url + ", response body" + resp);

            return ResponseEntity.status(resp.getStatusCode()).body(resp.getBody());
        } catch (RestClientException ex) {
            return ResponseEntity.status(500).body("defaultPost error: " + ex.getMessage());
        }
    }

    // 4) POST（转发 JSON body）- 自定义 RestTemplate
    @PostMapping("/custom/post")
    public ResponseEntity<String> customPost(@RequestParam("url") String url,
                                             @RequestBody String jsonBody,
                                             @RequestHeader(required = false) HttpHeaders headers) {
        try {
            HttpEntity<String> request = new HttpEntity<>(jsonBody, headers);
            ResponseEntity<String> resp = customRestTemplate.postForEntity(url, request, String.class);
            System.out.println("customPost called with url: " + url + ", response body" + resp);
            return ResponseEntity.status(resp.getStatusCode()).body(resp.getBody());
        } catch (RestClientException ex) {
            return ResponseEntity.status(500).body("customPost error: " + ex.getMessage());
        }
    }

    // 5) 查看请求头（建议将 url 指向 httpbin.org/headers）- 自定义 RestTemplate 可观察 X-App-Name
    @GetMapping("/custom/headers")
    public ResponseEntity<String> customHeaders(@RequestParam("url") String url) {
        try {
            String body = customRestTemplate.getForObject(url, String.class);
            System.out.println("customHeaders called with url: " + url + ", response body" + body);
            return ResponseEntity.ok(body);
        } catch (RestClientException ex) {
            return ResponseEntity.status(500).body("customHeaders error: " + ex.getMessage());
        }
    }

    // 6) 检查响应状态码并返回原始 body - 默认 RestTemplate 使用 exchange
    @GetMapping("/default/status")
    public ResponseEntity<String> defaultStatus(@RequestParam("url") String url) {
        try {
            ResponseEntity<String> resp = defaultRestTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY, String.class);
            System.out.println("defaultStatus called with url: " + url + ", response body" + resp);
            return ResponseEntity.status(resp.getStatusCode()).body("status: " + resp.getStatusCodeValue() + "\nbody:\n" + resp.getBody());
        } catch (RestClientException ex) {
            return ResponseEntity.status(500).body("defaultStatus error: " + ex.getMessage());
        }
    }

    // 7) 测试超时行为（建议 url 指向一个会延迟响应的测试端点，如 httpbin.org/delay/5）
    @GetMapping("/custom/timeout")
    public ResponseEntity<String> customTimeout(@RequestParam("url") String url) {
        try {
            String body = customRestTemplate.getForObject(url, String.class);
            System.out.println("customTimeout called with url: " + url + ", response body" + body);
            return ResponseEntity.ok("success:\n" + body);
        } catch (RestClientException ex) {
            return ResponseEntity.status(504).body("customTimeout (likely timeout) error: " + ex.getMessage());
        }
    }

    // 8) 自定义请求头示例（在 client 端增加/覆盖 header 并转发）
    @GetMapping("/default/forward-headers")
    public ResponseEntity<String> defaultForwardHeaders(@RequestParam("url") String url) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.add("X-Test-From", "default-client");
            HttpEntity<Void> req = new HttpEntity<>(headers);
            ResponseEntity<String> resp = defaultRestTemplate.exchange(url, HttpMethod.GET, req, String.class);
            System.out.println("defaultForwardHeaders called with url: " + url + ", response body" + resp);
            return ResponseEntity.status(resp.getStatusCode()).body(resp.getBody());
        } catch (RestClientException ex) {
            return ResponseEntity.status(500).body("defaultForwardHeaders error: " + ex.getMessage());
        }
    }
}

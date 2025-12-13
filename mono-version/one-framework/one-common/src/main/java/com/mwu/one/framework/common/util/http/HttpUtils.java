// java
package com.mwu.one.framework.common.util.http;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;

/**
 * HTTP 工具类
 *
 * 已移除对 Hutool 的依赖，全部使用 JDK / Spring 实现。
 */
public class HttpUtils {

    /**
     * 编码 URL 参数
     *
     * @param value 参数
     * @return 编码后的参数
     */
    public static String encodeUtf8(String value) {
        if (value == null) return null;
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /**
     * 使用 UriComponentsBuilder 替换/添加指定 query 参数
     */
    public static String replaceUrlQuery(String url, String key, String value) {
        if (url == null) return null;
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url);
        // remove existing occurrences and add the new one
        builder.replaceQueryParam(key);
        builder.queryParam(key, value);
        try {
            // 保持与原实现类似的编码行为
            UriComponents components = builder.build(true);
            return components.toUriString();
        } catch (Exception e) {
            return builder.build().toUriString();
        }
    }

    /**
     * 移除 URL 的 query 与 fragment
     */
    public static String removeUrlQuery(String url) {
        if (url == null || !url.contains("?")) {
            return url;
        }
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url);
        builder.replaceQuery(null).fragment(null);
        try {
            return builder.build(true).toUriString();
        } catch (Exception e) {
            return builder.build().toUriString();
        }
    }

    /**
     * 拼接 URL（保留原有逻辑，基于 Spring UriComponentsBuilder）
     */
    public static String append(String base, Map<String, ?> query, Map<String, String> keys, boolean fragment) {
        UriComponentsBuilder template = UriComponentsBuilder.newInstance();
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(base);
        URI redirectUri;
        try {
            // assume it's encoded to start with (if it came in over the wire)
            redirectUri = builder.build(true).toUri();
        } catch (Exception e) {
            // ... but allow client registrations to contain hard-coded non-encoded values
            redirectUri = builder.build().toUri();
            builder = UriComponentsBuilder.fromUri(redirectUri);
        }
        template.scheme(redirectUri.getScheme()).port(redirectUri.getPort()).host(redirectUri.getHost())
                .userInfo(redirectUri.getUserInfo()).path(redirectUri.getPath());

        if (fragment) {
            StringBuilder values = new StringBuilder();
            if (redirectUri.getFragment() != null) {
                String append = redirectUri.getFragment();
                values.append(append);
            }
            for (String key : query.keySet()) {
                if (values.length() > 0) {
                    values.append("&");
                }
                String name = key;
                if (keys != null && keys.containsKey(key)) {
                    name = keys.get(key);
                }
                values.append(name).append("={").append(key).append("}");
            }
            if (values.length() > 0) {
                template.fragment(values.toString());
            }
            UriComponents encoded = template.build().expand(query).encode();
            builder.fragment(encoded.getFragment());
        } else {
            for (String key : query.keySet()) {
                String name = key;
                if (keys != null && keys.containsKey(key)) {
                    name = keys.get(key);
                }
                template.queryParam(name, "{" + key + "}");
            }
            template.fragment(redirectUri.getFragment());
            UriComponents encoded = template.build().expand(query).encode();
            builder.query(encoded.getQuery());
        }
        return builder.build().toUriString();
    }

    /**
     * 从 Authorization Header 或参数中获取 Basic 授权的 clientId / clientSecret
     */
    public static String[] obtainBasicAuthorization(HttpServletRequest request) {
        String clientId;
        String clientSecret;
        // 先从 Header 中获取
        String authorization = request.getHeader("Authorization");
        if (StringUtils.hasText(authorization) && authorization.startsWith("Basic ")) {
            String base64 = authorization.substring(6).trim();
            try {
                String decoded = new String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8);
                int idx = decoded.indexOf(':');
                if (idx >= 0) {
                    clientId = decoded.substring(0, idx);
                    clientSecret = decoded.substring(idx + 1);
                } else {
                    clientId = decoded;
                    clientSecret = "";
                }
            } catch (IllegalArgumentException e) {
                clientId = null;
                clientSecret = null;
            }
        } else {
            clientId = request.getParameter("client_id");
            clientSecret = request.getParameter("client_secret");
        }

        if (StringUtils.hasText(clientId) && StringUtils.hasText(clientSecret)) {
            return new String[]{clientId, clientSecret};
        }
        return null;
    }

    /**
     * HTTP post 请求，基于 JDK HttpClient 实现
     */
    public static String post(String url, Map<String, String> headers, String requestBody) {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofString(requestBody == null ? "" : requestBody, StandardCharsets.UTF_8));
        if (headers != null) {
            headers.forEach((k, v) -> {
                if (k != null && v != null) reqBuilder.header(k, v);
            });
        }
        try {
            HttpResponse<String> response = client.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return response.body();
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("HTTP POST 请求失败", e);
        }
    }

    /**
     * HTTP get 请求，基于 JDK HttpClient 实现
     */
    public static String get(String url, Map<String, String> headers) {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .GET();
        if (headers != null) {
            headers.forEach((k, v) -> {
                if (k != null && v != null) reqBuilder.header(k, v);
            });
        }
        try {
            HttpResponse<String> response = client.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return response.body();
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("HTTP GET 请求失败", e);
        }
    }

}

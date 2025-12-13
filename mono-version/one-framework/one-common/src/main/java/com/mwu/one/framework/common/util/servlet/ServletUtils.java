
        package com.mwu.one.framework.common.util.servlet;

import com.mwu.one.framework.common.util.json.JsonUtils;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 客户端工具类（移除 Hutool 依赖）
 *
 * 作者: mwu
 */
public class ServletUtils {

    /**
     * 返回 JSON 字符串
     *
     * @param response 响应
     * @param object   对象，会序列化成 JSON 字符串
     */
    @SuppressWarnings("deprecation") // 保持与原逻辑兼容，显式设置编码
    public static void writeJSON(HttpServletResponse response, Object object) {
        String content = JsonUtils.toJsonString(object);
        try {
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE + ";charset=" + StandardCharsets.UTF_8.name());
            response.getWriter().write(content);
            response.getWriter().flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * @param request 请求
     * @return ua
     */
    public static String getUserAgent(HttpServletRequest request) {
        String ua = request.getHeader("User-Agent");
        return ua != null ? ua : "";
    }

    /**
     * 获得请求
     *
     * @return HttpServletRequest
     */
    public static HttpServletRequest getRequest() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (!(requestAttributes instanceof ServletRequestAttributes)) {
            return null;
        }
        return ((ServletRequestAttributes) requestAttributes).getRequest();
    }

    public static String getUserAgent() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return null;
        }
        return getUserAgent(request);
    }

    /**
     * 获取客户端 IP（常见代理头处理）
     */
    public static String getClientIP() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return null;
        }
        return getClientIP(request);
    }

    /**
     * 判断是否为 JSON 请求（忽略大小写）
     */
    public static boolean isJsonRequest(ServletRequest request) {
        if (request == null) {
            return false;
        }
        String contentType = request.getContentType();
        if (contentType == null) {
            return false;
        }
        return contentType.toLowerCase(Locale.ROOT).startsWith(MediaType.APPLICATION_JSON_VALUE.toLowerCase(Locale.ROOT));
    }

    /**
     * 获取请求体字符串（仅在 CacheRequestBodyFilter 或可重复读场景下安全）
     */
    public static String getBody(HttpServletRequest request) {
        if (!isJsonRequest(request)) {
            return null;
        }
        byte[] bytes = getBodyBytes(request);
        if (bytes == null) {
            return null;
        }
        String charset = request.getCharacterEncoding();
        return new String(bytes, charset != null ? java.nio.charset.Charset.forName(charset) : StandardCharsets.UTF_8);
    }

    /**
     * 获取请求体字节数组（仅在 CacheRequestBodyFilter 或可重复读场景下安全）
     */
    public static byte[] getBodyBytes(HttpServletRequest request) {
        if (!isJsonRequest(request)) {
            return null;
        }
        try (ServletInputStream in = request.getInputStream()) {
            return in.readAllBytes();
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * 获取参数 Map（取第一个值）
     */
    public static Map<String, String> getParamMap(HttpServletRequest request) {
        if (request == null) {
            return Collections.emptyMap();
        }
        Map<String, String[]> paramMap = request.getParameterMap();
        Map<String, String> result = new HashMap<>(paramMap.size());
        for (Map.Entry<String, String[]> entry : paramMap.entrySet()) {
            String[] vals = entry.getValue();
            result.put(entry.getKey(), (vals != null && vals.length > 0) ? vals[0] : null);
        }
        return result;
    }

    /**
     * 获取请求头 Map
     */
    public static Map<String, String> getHeaderMap(HttpServletRequest request) {
        if (request == null) {
            return Collections.emptyMap();
        }
        Map<String, String> headers = new HashMap<>();
        Enumeration<String> names = request.getHeaderNames();
        if (names == null) {
            return headers;
        }
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            headers.put(name, request.getHeader(name));
        }
        return headers;
    }

    /**
     * 从常见代理头中提取客户端 IP
     */
    public static String getClientIP(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        List<String> headerCandidates = Arrays.asList(
                "X-Forwarded-For",
                "X-Real-IP",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP",
                "HTTP_X_FORWARDED_FOR"
        );
        for (String header : headerCandidates) {
            String ip = request.getHeader(header);
            if (ip != null && ip.length() != 0 && !"unknown".equalsIgnoreCase(ip)) {
                // X-Forwarded-For 可能包含多个 IP，取第一个非 unknown
                if (ip.contains(",")) {
                    for (String part : ip.split(",")) {
                        String trimmed = part.trim();
                        if (trimmed.length() != 0 && !"unknown".equalsIgnoreCase(trimmed)) {
                            return trimmed;
                        }
                    }
                }
                return ip;
            }
        }
        return request.getRemoteAddr();
    }

}

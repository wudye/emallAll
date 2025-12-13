package com.mwu.fileteVsInterCeptor.demo.exam;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;



@Component
@Slf4j
public class AuthenticationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // 1. 预处理
        String token = httpRequest.getHeader("Authorization");
        if (!isValidToken(token)) {
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            httpResponse.getWriter().write("{\"code\":401,\"msg\":\"Unauthorized\"}");
            return; // 阻止请求继续
        }

        // 2. 继续执行后续过滤器或请求
        try {
            chain.doFilter(request, response);
        } finally {
            // 3. 后处理（可选）
           // logRequest(String.valueOf(httpRequest));
        }
    }

    private boolean isValidToken(String token) {
        // 验证逻辑
        return token != null && token.startsWith("Bearer ");
    }
}

package com.mwu.fileteVsInterCeptor.demo.exam;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {

        // 1. 只处理 Controller 方法
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // 2. 检查注解（Spring 特有优势）
//        if (handlerMethod.hasMethodAnnotation(Anonymous.class)) {
//            return true; // 跳过认证
//        }

        // 3. 获取用户信息（支持依赖注入）
        String token = request.getHeader("Authorization");
//        UserContext.setCurrentUser(getUserFromToken(token));

        // 4. 返回 true 继续执行，false 中断请求
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler, ModelAndView modelAndView) throws Exception {
        // Controller 执行完毕，视图渲染之前
        // 可以在这里修改 ModelAndView
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) throws Exception {
        // 请求完全处理完毕（包括视图渲染）
        // 清理 ThreadLocal 资源
//        UserContext.clear();
    }
}

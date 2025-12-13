package com.mwu.autoConfig.demo.webMvcRegistrations;



import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.MethodParameter;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.UUID;

/*
因为 Spring MVC 在处理控制器方法参数时只会使用它自己维护的一组解析器（一个 HandlerMethodArgumentResolver 链）。自定义的解析器必须显式注册到这个链里，否则框架不会调用你的 supportsParameter() / resolveArgument() 方法：
Spring 启动时构建一个解析器集合（HandlerMethodArgumentResolverComposite），只有集合里的解析器会被遍历来处理控制器参数。
未注册的自定义解析器不会被调用，带有自定义注解的参数会被默认解析器处理（常导致 null 或解析失败）。
通过实现 WebMvcConfigurer#addArgumentResolvers(...) 或把解析器以合适的配置类/@Import 注册为 Spring Bean，能把你的解析器加入到框架的解析器链，从而生效。
注意保证你的 @Configuration（如 WebMvcConfig）位于 Spring Boot 的扫描路径下，否则注册不会被应用


 HandlerMethodArgumentResolver 用于在 Spring MVC 中自定义控制器方法参数的解析器。你这个 TraceIdArgumentResolver 的作用简短说明：
什么时候会生效：当控制器方法参数有自定义注解 @TraceId 且类型为 String 时，supportsParameter() 返回 true，框架会调用 resolveArgument()。
resolveArgument() 做什么：从请求头 X-Trace-Id 读取 trace id；如果缺失或为空则生成一个 UUID；把该 id 放入 MDC（方便日志关联）；将 id 回写到响应头 X-Trace-Id；最后把 id 返回，注入到控制器参数里。
为什么需要注册：自定义解析器必须通过 WebMvcConfigurer#addArgumentResolvers(...) 注册到 Spring MVC 的解析器链，否则不会被调用，控制器参数可能会得到 null 或被默认解析器处理。
典型用途：在分布式调用中做请求关联 / correlation id，方便在日志和链路追踪中定位同一次请求。
 */

public class TraceIdArgumentResolver implements HandlerMethodArgumentResolver {
    /*
    X-Trace-Id 不是 HTTP 标准头，而是常用的“Correlation ID / Trace ID”字段，用于把一次请求在日志和分布式调用链中关联起来（便于排查）。
它可以由客户端提供，也可以由服务端在缺失时自动生成。你项目里的 TraceIdArgumentResolver 就是这样做的：先从请求头读 X-Trace-Id，如果为空则用 UUID.randomUUID() 生成并返回（因此在没有客户端传入时会自动生成）。
常见做法：把该 id 放入 MDC 以便日志输出，并在响应头回传给客户端，方便端侧关联。示例客户端发送：curl -H "X-Trace-Id: my-trace-123" http://localhost:8080/api/admin/hello
     */
    private static final String HEADER_NAME = "X-Trace-Id";
    private static final String MDC_KEY = "traceId";

    @Override
    public boolean supportsParameter(@NonNull MethodParameter parameter) {
        return parameter.hasParameterAnnotation(TraceId.class)
                && String.class.isAssignableFrom(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(@NonNull MethodParameter parameter,
                                  ModelAndViewContainer mavContainer,
                                  @NonNull NativeWebRequest webRequest,
                                  WebDataBinderFactory binderFactory) {

        /*

        这行代码通过 webRequest.getNativeRequest(HttpServletRequest.class) 获取了当前请求的原生 HttpServletRequest 对象。
        NativeWebRequest 是 Spring 提供的一个抽象层，封装了对底层 HTTP 请求的访问。通过调用 getNativeRequest 方法并传入目标类型
        （这里是 HttpServletRequest.class），可以获取与当前请求关联的原生 Servlet 请求对象。这样可以直接访问请求头、参数等底层 HTTP 信息。
         */
        HttpServletRequest req = webRequest.getNativeRequest(HttpServletRequest.class);
        HttpServletResponse resp = webRequest.getNativeResponse(HttpServletResponse.class);

        String traceId = null;
        if (req != null) {
            traceId = req.getHeader(HEADER_NAME);
        }

        if (traceId == null || traceId.isBlank()) {
            traceId = UUID.randomUUID().toString();
        }

        // 放入 MDC 便于日志关联
        MDC.put(MDC_KEY, traceId);

        // 把 traceId 回写到响应头，方便客户端关联
        if (resp != null) {
            resp.setHeader(HEADER_NAME, traceId);
        }

        return traceId;
    }
}

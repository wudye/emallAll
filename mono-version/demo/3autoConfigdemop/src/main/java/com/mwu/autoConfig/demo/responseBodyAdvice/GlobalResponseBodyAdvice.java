package com.mwu.autoConfig.demo.responseBodyAdvice;


import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/*
ResponseBodyAdvice 是 Spring 的回调接口，用于在响应体写回客户端之前统一处理或修改响应（例如添加统一包装、记录日志、修改头等）。
常见用法是在 @ControllerAdvice 下实现 supports 决定拦截哪些返回，beforeBodyWrite 对返回值做最终处理。
 */
@ControllerAdvice
public class GlobalResponseBodyAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        // 根据需要限制拦截条件（例如只对 @RestController 或特定包/返回类型拦截）
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body,
                                  MethodParameter returnType,
                                  MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request,
                                  ServerHttpResponse response) {
        // 如果已经是 CommonResult，直接返回；否则包装成 CommonResult.success(...)
        if (body instanceof CommonResult) {
            return body;
        }
        return CommonResult.success(body);
    }
}

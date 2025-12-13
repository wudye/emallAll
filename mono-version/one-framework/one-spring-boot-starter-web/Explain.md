# create a starter-web module with auto-configuration
    library or start module with auto-configuration using conditional annotations.
    in class has Bean creation and configuration.
    register  META-INF/spring.factories 或 META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
    use @ConditionalOnClass, @ConditionalOnMissingBean, @ConditionalOnProperty to ensure safety and replaceability.
## RestTemplate auto-configuration with RestTemplateBuilder
    can use ObjectProvider to inject optional dependencies like RestTemplateBuilder.
    build RestTemplate with builder.build().
    RestTemplate can be customized further by injecting customizers or interceptors if needed.
    WebClient is for reactive applications, while RestTemplate is for traditional blocking calls.
    RestTemplate is to handle HTTP requests and responses in a synchronous manner.
    WebClient supports non-blocking, reactive programming model.
## WebMvcRegistrations for customizing Spring MVC components
    implement WebMvcRegistrations interface to customize core MVC components.
    override getRequestMappingHandlerMapping(), getRequestMappingHandlerAdapter(), getExceptionHandlerExceptionResolver() methods.
    return custom implementations of these components to modify request mapping, handler adapter, or exception handling behavior.
    use this approach when you need fine-grained control over specific MVC components without disabling auto-configuration.



# 方法适用于需要快速创建集合的场景
package com.mwu.one.framework.common.util.collection.SetUtils;
package com.mwu.one.framework.common.pojo.CommonResult;


注册 Servlet 层的过滤器（能拦截静态资源、/error、未匹配请求等）用 FilterRegistrationBean（作为 @Bean 返回）。
注册 Spring MVC 层的拦截器（只作用于 DispatcherServlet 的 Controller 调用）在实现 WebMvcConfigurer 的类里重写 addInterceptors(InterceptorRegistry) 并调用 registry.addInterceptor(...)。
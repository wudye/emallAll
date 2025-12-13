inject bean filter, interceptor, resttemplate, autoconfiguration, ConfigurationProperties
注册 Servlet 层的过滤器（能拦截静态资源、/error、未匹配请求等）用 FilterRegistrationBean（作为 @Bean 返回）。
注册 Spring MVC 层的拦截器（只作用于 DispatcherServlet 的 Controller 调用）在实现 WebMvcConfigurer 的类里重写 addInterceptors(InterceptorRegistry) 并调用 registry.addInterceptor(...)。
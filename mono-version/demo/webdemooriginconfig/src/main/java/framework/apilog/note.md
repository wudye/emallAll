这是一个自动配置类（使用 @AutoConfiguration）并实现了 WebMvcConfigurer，用于同时完成两件事：在 Servlet 层注册一个 Filter（通过返回 FilterRegistrationBean<T> 的 @Bean 方法），以及在 MVC 层注册一个 Interceptor（通过重写 addInterceptors）。
通过 ObjectProvider 对可选依赖做运行时容错，createFilterBean 是一个小工具用于创建并设置过滤器的顺序（setOrder）。
Filter 与 Interceptor 的边界：Filter 作用于整个 Servlet 请求生命周期（包括静态资源、错误页、未匹配请求等），Interceptor 只作用于 Spring MVC 的 Controller 调用（能访问方法参数、认证上下文等）。
添加 Filter 的步骤（使用 WebMvcConfigurer 的配置类）：
实现或提供一个 jakarta.servlet.Filter 的实现类。
在自动配置类中声明一个 @Bean，返回 FilterRegistrationBean<T>：构造 FilterRegistrationBean 时传入你的 Filter 实例，并调用 setOrder(order) 指定执行顺序。
可选：使用 ObjectProvider 获取可选依赖，使用 @ConditionalOnProperty / @ConditionalOnBean 控制是否创建该 Bean。
Spring Boot 在启动时会把 FilterRegistrationBean 注册到内嵌 Servlet 容器，从而激活该过滤器。
添加 Interceptor 的步骤（在同一 WebMvcConfigurer 中）：
实现 org.springframework.web.servlet.HandlerInterceptor（或继承 HandlerInterceptorAdapter 的替代方式）。
在实现了 WebMvcConfigurer 的配置类中重写 addInterceptors(InterceptorRegistry registry)，调用 registry.addInterceptor(new YourInterceptor())（或注入已经声明为 Bean 的拦截器实例）。
如果需要控制拦截器顺序，可使用 registry.addInterceptor(...).order(int)（Spring 5.3+ 支持）或按注册顺序管理。
拦截器仅影响 MVC Dispatcher 的处理链，不会拦截静态资源等在 Filter 层之前/之外的请求（除非资源被 DispatcherServlet 处理）。

WebMvcConfigurer 的职责范围

// WebMvcConfigurer 主要负责 MVC 层的配置
public interface WebMvcConfigurer {
// MVC 核心功能
void addInterceptors(InterceptorRegistry registry);
void configurePathMatch(PathMatchConfigurer configurer);
void configureContentNegotiation(ContentNegotiationConfigurer configurer);
void configureMessageConverters(List<HttpMessageConverter<?>> converters);
void addResourceHandlers(ResourceHandlerRegistry registry);
void configureDefaultServletHandling(DefaultServletHandlerConfigurer configurer);

    // 注意：没有 Filter 相关方法！
}
关键区别
MVC 配置：WebMvcConfigurer 专门处理 Spring MVC 相关的配置
Bean 注册：任何 @Configuration 类都可以注册 Bean，包括 FilterRegistrationB


. 单一职责原则
Java
插入
复制
新建文件
保存
应用代码
@Configuration  // 通用配置类
public class OneApiLogAutoConfiguration implements WebMvcConfigurer {

    // 职责1: MVC 配置 (作为 WebMvcConfigurer)
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new ApiAccessLogInterceptor());
    }
    
    // 职责2: Bean 注册 (作为 @Configuration)
    @Bean
    public FilterRegistrationBean<ApiAccessLogFilter> apiAccessLogFilter() {
        // 注册 Filter Bean
    }
}


设计优势：

职责清晰：MVC 配置和 Bean 注册分离
复用性强：一个类可以同时承担多种配置角色
逻辑内聚：相关的功能组织在同一个类中

Java
插入
复制
新建文件
保存
应用代码
// 过滤器：Servlet 容器级别
@Bean
public FilterRegistrationBean<ApiAccessLogFilter> filterRegistration() {
// 注册到 Servlet 容器的过滤器链
// 在 DispatcherServlet 之前执行
}

// 拦截器：Spring MVC 级别  
@Override
public void addInterceptors(InterceptorRegistry registry) {
// 注册到 Spring MVC 的拦截器链
// 在 DispatcherServlet 内部执行
}

💡 实际执行流程
启动时序
![启动时序](bean.png)


📊 配置类型对比表
配置类型	定义位置	作用范围	生命周期	配置方式
Interceptor	WebMvcConfigurer.addInterceptors	MVC Controller 层	Spring 容器	MVC 配置
Filter	@Bean FilterRegistrationBean	整个 Web 应用	Servlet 容器	Bean 配置
MessageConverter	WebMvcConfigurer.configureMessageConverters	HTTP 消息处理	Spring 容器	MVC 配置
ResourceHandler	WebMvcConfigurer.addResourceHandlers	静态资源访问	Spring 容器	MVC 配置
🎯 总结
核心原则：

职责分离：WebMvcConfigurer 专注 MVC 层，Bean 注册是通用功能
架构清晰：Filter 属于 Servlet 容器，Interceptor 属于 MVC 框架
设计合理：一个配置类可以有多种角色，但功能边界要清晰
设计智慧：

灵活性：允许在同一个类中组织相关功能
一致性：保持各层配置的独立性
可维护性：相关功能集中管理，便于维护

这种设计体现了 Spring Boot "约定优于配置" 和 "功能内聚，职责清晰" 的设计哲学，既保证了架构的清晰性，又提供了配置的灵活性。
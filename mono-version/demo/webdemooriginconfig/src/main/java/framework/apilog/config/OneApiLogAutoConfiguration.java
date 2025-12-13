package framework.apilog.config;

import com.mwu.one.framework.hutoolcommon.biz.infra.logger.ApiAccessLogCommonApi;
import com.mwu.one.framework.hutoolcommon.enums.WebFilterOrderEnum;
import framework.apilog.filter.ApiAccessLogFilter;
import framework.apilog.interceptor.ApiAccessLogInterceptor;
import framework.web.config.OneWebAutoConfiguration;
import framework.web.config.WebProperties;
import jakarta.servlet.Filter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


/*
配置类型	定义位置	作用范围	生命周期	配置方式
Interceptor	WebMvcConfigurer.addInterceptors	MVC Controller 层	Spring 容器	MVC 配置
Filter	@Bean FilterRegistrationBean	整个 Web 应用	Servlet 容器	Bean 配置
MessageConverter	WebMvcConfigurer.configureMessageConverters	HTTP 消息处理	Spring 容器	MVC 配置
ResourceHandler	WebMvcConfigurer.addResourceHandlers	静态资源访问	Spring 容器	MVC 配置
核心原则：

职责分离：WebMvcConfigurer 专注 MVC 层，Bean 注册是通用功能
架构清晰：Filter 属于 Servlet 容器，Interceptor 属于 MVC 框架

概念：WebMvcConfigurer 是 Spring MVC 提供的一个配置回调接口（SPI），用于在不替换 Spring Boot 默认 MVC 配置的前提下，按需定制 MVC 行为（拦截器、资源处理、消息转换、CORS 等）。
特性：该接口自 Java 8 起提供了很多 default 方法，意味着实现类只需覆盖关心的方法（例如添加拦截器、配置跨域、静态资源等），不需要实现所有方法，因此不会报错。
Spring 的使用方式：Spring Boot 会自动检测容器中类型为 WebMvcConfigurer 的 bean，并把它们合并到全局 MVC 配置中。注意这不同于使用 @EnableWebMvc 或继承 WebMvcConfigurationSupport（那样会接管全部 MVC 配置并覆盖自动配置）。
在你项目里的含义：你的自动配置类实现了 WebMvcConfigurer 并重写了需要的方法（比如添加拦截器），因此只是扩展默认行为，而不是替换 Spring Boot 的 MVC 配置。
 */
@AutoConfiguration(after = OneWebAutoConfiguration.class)
public class OneApiLogAutoConfiguration  implements WebMvcConfigurer {

      /*

    Filter vs Interceptor 的区别
    1. 作用范围不同
    Filter (Http 请求)
    // 拦截所有 HTTP 请求
    public FilterRegistrationBean<ApiAccessLogFilter> apiAccessLogFilter() {
        // 作用范围：整个 HTTP 请求生命周期
        // 记录：HTTP 协议层面的信息
    }
Filter 记录内容：
{
    "httpMethod": "GET",
    "requestUrl": "/api/users/1",
    "queryString": "name=张三",
    "requestHeaders": {...},
    "remoteAddr": "192.168.1.100",
    "requestTime": "2024-01-01T10:00:00.000Z",
    "responseStatus": 200,
    "responseTime": 150,  // 总响应时间
    "responseSize": 1024
}
2. Filter 的独特价值
    // Filter 能拦截到，但 Interceptor 拦截不到的场景
    1. 静态资源请求：/static/js/app.js
    2. 错误页面请求：/error
    3. 健康检查：/actuator/health
    4. 未匹配 Controller 的请求：/api/not-exist
    5. 跨域预检请求：OPTIONS /api/users


     */

    /**
     * 创建 ApiAccessLogFilter Bean，记录 API 请求日志
     */

    /*
        // 职责2: Bean 注册 (作为 @Configuration)

    MVC 配置：WebMvcConfigurer 专门处理 Spring MVC 相关的配置
Bean 注册：任何 @Configuration 类都可以注册 Bean，包括 FilterRegistrationBean

    为什么在实现 WebMvcConfigurer 的类里能注册 Filter：实现 WebMvcConfigurer 的类本身是一个 Spring 配置类（@Configuration/自动配置），任何配置类都可以声明 @Bean，
    通过返回 FilterRegistrationBean<T> 将 Filter 注册到 Servlet 容器。也就是说“在 MVC 配置类中声明 Filter”只是把 Filter 的 Bean 放在同一个配置文件里，二者运行层面和责任仍然不同。
     */


    /*
    ObjectProvider 是 Spring 提供的一个注入辅助接口（位于 org.springframework.beans.factory.ObjectProvider），用于更灵活、安全地访问容器中的 Bean。主要用途和特性：
可选依赖：避免在容器中找不到 Bean 时导致启动失败（与直接注入相比更容错）。
延迟/按需获取：不会在注入时立即解析 Bean，适合解决循环依赖或延迟初始化场景。
提供便利方法：getIfAvailable()、getIfUnique()、ifAvailable(Consumer)、stream() / orderedStream()、iterator() 等，支持默认值和流式操作。
与 @ConditionalOnBean 搭配使用能在编排自动配置时提供更安全的双重保护：条件检查 + 运行时容错。
     */
    @Bean
    @ConditionalOnProperty(prefix = "one.access-log", value = "enable", matchIfMissing = true)
    @ConditionalOnBean(ApiAccessLogCommonApi.class) // 只有当实现存在时才创建此 Bean
    public FilterRegistrationBean<ApiAccessLogFilter> apiAccessLogFilter(WebProperties webProperties,
                                                                         @Value("${spring.application.name}") String applicationName,
                                                                         ObjectProvider<ApiAccessLogCommonApi> apiAccessLogApiProvider) {
        ApiAccessLogCommonApi apiAccessLogApi = apiAccessLogApiProvider.getIfAvailable();
        if (apiAccessLogApi == null) {
            // 防御性返回，理论上 @ConditionalOnBean 已保证不会走到这里
            return null;
        }
        ApiAccessLogFilter filter = new ApiAccessLogFilter(webProperties, applicationName, apiAccessLogApi);
        return createFilterBean(filter, WebFilterOrderEnum.API_ACCESS_LOG_FILTER);
    }

     /*

     这两种写法的主要区别在于依赖注入的容错性和条件检查的时机：

        主要区别
        1. 依赖注入方式
        版本1（安全写法）：

        Java
        插入
        复制
        新建文件
        保存
        应用代码
        ObjectProvider<ApiAccessLogCommonApi> apiAccessLogApiProvider
        ApiAccessLogCommonApi apiAccessLogApi = apiAccessLogApiProvider.getIfAvailable();
        版本2（直接注入）：

        Java
        插入
        复制
        新建文件
        保存
        应用代码
        ApiAccessLogCommonApi apiAccessLogApi
        2. 容错能力
        场景	版本1 (ObjectProvider)	版本2 (直接注入)
        Bean存在	✅ 正常工作	✅ 正常工作
        Bean不存在	✅ 返回null，可处理	❌ 启动失败
        循环依赖	✅ 延迟解析	❌ 启动失败
        3. 条件检查时机
        版本1：

        @ConditionalOnBean 在容器启动前检查
        ObjectProvider.getIfAvailable() 在运行时检查
        双重保护，更安全
        版本2：

        仅依赖Spring的依赖注入机制
        如果Bean不存在，直接启动失败
        推荐使用版本1的原因
        更安全的依赖处理：避免因缺失Bean导致整个应用启动失败
        更清晰的意图表达： @ConditionalOnBean 明确表达了对依赖的要求
        更好的调试体验：可以通过日志明确知道Bean是否存在
        符合防御性编程原则：处理所有可能的异常情况
        实际影响
        在你的项目中，如果 ApiAccessLogCommonApi 的实现类缺失：

        版本1：会跳过这个Filter的创建，应用继续启动
        版本2：整个应用启动失败，报依赖注入错误
    @Bean
    @ConditionalOnProperty(prefix = "one.access-log", value = "enable", matchIfMissing = true) // 允许使用 one.access-log.enable=false 禁用访问日志
    public FilterRegistrationBean<ApiAccessLogFilter> apiAccessLogFilter(WebProperties webProperties,
                                                                         @Value("${spring.application.name}") String applicationName,
                                                                         ApiAccessLogCommonApi apiAccessLogApi) {
        ApiAccessLogFilter filter = new ApiAccessLogFilter(webProperties, applicationName, apiAccessLogApi);
        return createFilterBean(filter, WebFilterOrderEnum.API_ACCESS_LOG_FILTER);
    }

      */


    /*
    该方法 createFilterBean 是一个通用的工具方法，用于创建并配置 FilterRegistrationBean 对象。FilterRegistrationBean 是 Spring 提供的一个类，用于将 Filter 注册到 Servlet 容器中，并允许对其进行额外的配置，例如设置执行顺序
     */

    private static <T extends Filter> FilterRegistrationBean<T> createFilterBean(T filter, Integer order) {
        FilterRegistrationBean<T> bean = new FilterRegistrationBean<>(filter);
        bean.setOrder(order);
        return bean;
    }



    /*

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new ApiAccessLogInterceptor());
        // 作用范围：Spring MVC Controller 方法调用
        // 记录：业务方法层面的信息
    }
    Interceptor 记录内容：
    {
        "controllerClass": "UserController",
            "methodName": "getUserById",
            "methodParameters": [1L],
        "returnValue": {"id": 1, "name": "张三"},
        "userId": "admin",           // 当前操作用户
            "tenantId": 1,               // 租户信息
            "executionTime": 120,        // 方法执行时间
            "exception": null
    }
3. Interceptor 的独特价值
// Interceptor 能获取到，但 Filter 难以获取的信息
    1. 当前登录用户信息
    2. 租户上下文信息
    3. Controller 方法的参数类型
    4. 方法执行的具体时间
    5. 业务异常的详细信息


    // 职责1: MVC 配置 (作为 WebMvcConfigurer)
     */

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new ApiAccessLogInterceptor());
    }
}

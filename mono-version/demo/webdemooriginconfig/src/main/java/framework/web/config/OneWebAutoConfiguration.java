package framework.web.config;

import com.google.common.collect.Maps;

import com.mwu.one.framework.hutoolcommon.biz.infra.logger.ApiErrorLogCommonApi;
import com.mwu.one.framework.hutoolcommon.enums.WebFilterOrderEnum;
import framework.web.core.filter.CacheRequestBodyFilter;
import framework.web.core.filter.DemoFilter;
import framework.web.core.handler.GlobalExceptionHandler;
import framework.web.core.handler.GlobalResponseBodyHandler;
import framework.web.core.util.WebFrameworkUtils;
import jakarta.servlet.Filter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.web.servlet.WebMvcRegistrations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.Map;
import java.util.function.Predicate;

/*

判断“属于哪一层/是否是 Web MVC 基础设施”：看类型与注解。实现/返回类型为 WebMvcRegistrations、RequestMappingHandlerMapping、HandlerMapping、WebMvcConfigurer 等，或类带有 @ControllerAdvice/ResponseBodyAdvice/@RestControllerAdvice，就是 WebMVC 相关的基础设施/拦截器；RestTemplate 则是客户端 bean，不属于 DispatcherServlet 的 MVC 层。
Bean 初始化顺序不是“随机”，而是由依赖关系、容器对配置类的处理顺序、以及可选的注解控制：
自动配置顺序（AutoConfiguration）可用 @AutoConfigureBefore / @AutoConfigureAfter 控制，Spring Boot 的自动配置按这些约定和加载列表决定先后。
同类型拦截器/Advice（如多个 ResponseBodyAdvice、多个 ControllerAdvice）的执行顺序用 @Order 或实现 Ordered 控制。
普通 bean 的创建顺序由依赖关系决定；若需要强制先/后创建，使用 @DependsOn、在 @Bean 方法参数注入所依赖的 bean，或实现 SmartInitializingSingleton 做“所有单例初始化后”的逻辑。
 */
@AutoConfiguration
@EnableConfigurationProperties({WebProperties.class})

public class OneWebAutoConfiguration {

    @Value("${spring.application.name:one-service}")
    private String applicationName;


    /*

    控制器上直接写 @RequestMapping("/app-api/v1")：把前缀写死在类上，简单直接，适合少量控制器、前缀固定不变的场景。
        配置类（通过 PathMatchConfigurer.registerPathPrefix 或自定义 HandlerMapping）统一注册前缀：把「哪个包/哪些控制器应用哪个前缀」的规则集中到配置里，从配置文件读取，支持按包名、注解等规则自动加前缀。适合需要分组（admin/app）、运行时可配置、避免手工在每个控制器重复写前缀、或需要隐藏/隔离某些接口（如 Swagger/Actuator）的场景。
        为什么需要配置类（要点）
        可维护性：修改前缀只改一处配置，不改控制器代码。
        自动化：按包或注解自动分配前缀，减少重复和出错。
        安全/隔离：可以避免把内部接口暴露到外部（通过统一前缀和网关转发控制）。
        多分组/版本：支持多组 API（admin/app）和版本控制策略。
        灵活性：可以基于属性文件、环境来开启/关闭或变更规则。
        何时用哪种方式（简短）
        少量控制器、前缀固定：直接在控制器上用 @RequestMapping，更简单。
        需要分组、可配置或大项目：用配置类统一注册前缀。
     */
     @Bean
     public WebMvcRegistrations webMvcRegistrations(WebProperties webProperties) {
        return new WebMvcRegistrations() {
            @Override
            public RequestMappingHandlerMapping getRequestMappingHandlerMapping() {
                RequestMappingHandlerMapping mapping = new RequestMappingHandlerMapping();
                // TODO 根据 webProperties 自定义配置 mapping
                mapping.setPathPrefixes(buildPathPrefixes(webProperties));
                return mapping;
            }
            /**
             * 构建 prefix → 匹配条件的映射
             */
            private Map<String, Predicate<Class<?>>> buildPathPrefixes(WebProperties webProperties) {
                //创建了一个 AntPathMatcher 实例，并指定 . 作为路径分隔符。AntPathMatcher 是 Spring 提供的工具类
                // ，用于基于通配符模式匹配路径。这里的 . 分隔符可能是为了支持以点号分隔的包名匹配（例如 com.example.controller）。
                AntPathMatcher antPathMatcher = new AntPathMatcher(".");
                // 代码使用 Guava 的 Maps.newLinkedHashMapWithExpectedSize(2) 方法创建了一个 LinkedHashMap，并预设了初始容量为 2。
                // LinkedHashMap 保证了插入顺序，适合需要按顺序处理前缀匹配的场景。
                // Map<String, Predicate<Class<?>>> pathPrefixes = new LinkedHashMap<>(); // 避免额外依赖
                Map<String, Predicate<Class<?>>> pathPrefixes = Maps.newLinkedHashMapWithExpectedSize(2);
                putPathPrefix(pathPrefixes, webProperties.getAdminApi(), antPathMatcher);
                putPathPrefix(pathPrefixes, webProperties.getAppApi(), antPathMatcher);
                return pathPrefixes;
            }

            /**
             * 设置 API 前缀，仅仅匹配 controller 包下的
             */
            private void putPathPrefix(Map<String, Predicate<Class<?>>> pathPrefixes, WebProperties.Api api, AntPathMatcher matcher) {
                if (api == null || api.getPrefix() == null || api.getPrefix().isEmpty()) {
                    return;
                }
                pathPrefixes.put(api.getPrefix(), // api 前缀
                        //检查注解：
                        //clazz.isAnnotationPresent(RestController.class) 判断类是否被 @RestController 注解标记。只有标记为控制器的类才会被认为符合条件
                        clazz -> clazz.isAnnotationPresent(RestController.class)
                                //matcher.match(api.getController(), clazz.getPackage().getName()) 使用 AntPathMatcher 检查类的包名是否符合配置的控制器包规则（如 com.example.admin.**）。
                                // api.getController() 是配置的包名模式，clazz.getPackage().getName() 是类的实际包名。
                                && matcher.match(api.getController(), clazz.getPackage().getName()));
            }
        };

     }
    @Bean
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public GlobalExceptionHandler globalExceptionHandler(ApiErrorLogCommonApi apiErrorLogApi) {
        return new GlobalExceptionHandler(applicationName, apiErrorLogApi);
    }



    @Bean
    public GlobalResponseBodyHandler globalResponseBodyHandler() {
        return new GlobalResponseBodyHandler();
    }

    /*
  webFrameworkUtils 方法注册了一个 WebFrameworkUtils 工具类实例，方便在其他地方使用 WebProperties。
  注册该 Bean 后，WebFrameworkUtils 可以在其他组件中通过依赖注入使用，例如：
  @Autowired
private WebFrameworkUtils webFrameworkUtils;
   */
    @Bean
    @SuppressWarnings("InstantiationOfUtilityClass")
    public WebFrameworkUtils webFrameworkUtils(WebProperties webProperties) {
        // 由于 WebFrameworkUtils 需要使用到 webProperties 属性，所以注册为一个 Bean
        return new WebFrameworkUtils(webProperties);
    }


    // ========== Filter 相关 ==========

    /**
     *
     *
     * 创建 CorsFilter Bean，解决跨域问题
     * 类中定义了多个过滤器的注册逻辑，使用 FilterRegistrationBean 包装过滤器实例，并设置其执行顺序。
     * 例如，corsFilterBean 方法创建了一个 CorsFilter，用于解决跨域问题：
     */
    /*
    使用的 org.springframework.web.filter.CorsFilter 并通过 FilterRegistrationBean 注册，属于标准 Servlet 过滤器链——在 DispatcherServlet 之前就会运行，处理预检请求并添加 CORS 头。
它不是 Tomcat 容器级的 CORS Valve（那是服务器/容器层面的设置），而是 Spring 提供的过滤器，适用于任何遵循 Servlet 规范的容器（Tomcat、Jetty 等）。
与之对比，WebMvcConfigurer#addCorsMappings 是 Spring MVC 层的 CORS 支持，只有在请求被 Spring MVC 匹配到控制器时才生效；而 CorsFilter 在更早的过滤器链就能拦截预检并处理静态资源等非控制器请求。
提供一个 CorsConfigurationSource @Bean（或在 HttpSecurity.cors().configurationSource(...) 中直接配置）。Spring Security 会在安全过滤链内应用该配置，能正确处理带凭证的预检请求。
     */
    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilterBean() {
        // 创建 CorsConfiguration 对象
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.addAllowedOriginPattern("*"); // 设置访问源地址
        config.addAllowedHeader("*"); // 设置访问源请求头
        config.addAllowedMethod("*"); // 设置访问源请求方法
        // 创建 UrlBasedCorsConfigurationSource 对象
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config); // 对接口配置跨域设置
        return createFilterBean(new CorsFilter(source), WebFilterOrderEnum.CORS_FILTER);
    }

    /**
     * 创建 RequestBodyCacheFilter Bean，可重复读取请求内容
     */
    @Bean
    public FilterRegistrationBean<CacheRequestBodyFilter> requestBodyCacheFilter() {
        return createFilterBean(new CacheRequestBodyFilter(), WebFilterOrderEnum.REQUEST_BODY_CACHE_FILTER);
    }

    /**
     * 创建 DemoFilter Bean，演示模式
     */
    @Bean
    @ConditionalOnProperty(value = "one.demo", havingValue = "true")
    public FilterRegistrationBean<DemoFilter> demoFilter() {
        return createFilterBean(new DemoFilter(), WebFilterOrderEnum.DEMO_FILTER);
    }

    public static <T extends Filter> FilterRegistrationBean<T> createFilterBean(T filter, Integer order) {
        FilterRegistrationBean<T> bean = new FilterRegistrationBean<>(filter);
        bean.setOrder(order);
        return bean;
    }
    /**
     * 使用 Spring 注入的 RestTemplateBuilder 构建 RestTemplate，会应用 Spring Boot 的自动化定制（消息转换器、拦截器、工厂、属性配置等）。
     * @param restTemplateBuilderProvider
     * @return
     */
    @Bean
    @ConditionalOnMissingBean
    public RestTemplate restTemplate(ObjectProvider<RestTemplateBuilder> restTemplateBuilderProvider) {
        RestTemplateBuilder builder = restTemplateBuilderProvider.getIfAvailable(RestTemplateBuilder::new);
        return builder.build();
    }
    /*
    ObjectProvider<RestTemplateBuilder>：是可选依赖，调用 getIfAvailable(RestTemplateBuilder::new) 在缺少 RestTemplateBuilder 时回退到 new RestTemplateBuilder()，不会导致容器启动失败。
直接注入 RestTemplateBuilder restTemplateBuilder：是必需依赖，容器中没有该 Bean 时会导致注入失败并使上下文启动报错。
    @Bean
    @ConditionalOnMissingBean
    public RestTemplate restTemplate(RestTemplateBuilder restTemplateBuilder) {
        return restTemplateBuilder.build();
    }

     */

    /*
public RestTemplate restTemplate(RestTemplateBuilder restTemplateBuilder)
使用 Spring 注入的 RestTemplateBuilder 构建 RestTemplate，会应用 Spring Boot 的自动化定制（消息转换器、拦截器、工厂、属性配置等）。如果容器中没有 RestTemplateBuilder，则注入会失败（IDE/运行时报“Could not autowire”）。
public RestTemplate restTemplate()
直接 new 一个默认的 RestTemplate，没有任何 Spring Boot 的自动定制，始终可用但功能较少
    @Bean
    @ConditionalOnMissingBean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }


     */
}

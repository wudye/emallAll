@EnableWebSecurity vs @EnableMethodSecurity
@EnableWebSecurity
启用 Spring Security 的 Web 安全功能，用于配置 HTTP 请求级别的安全：
URL 路径的访问控制（如 /admin/** 需要认证）
过滤器链配置（SecurityFilterChain）
CSRF、CORS、Session 管理等
@EnableWebSecurity
public class SecurityConfig {
@Bean
SecurityFilterChain filterChain(HttpSecurity http) {
http.authorizeHttpRequests(c -> c.requestMatchers("/api/**").authenticated());
return http.build();
}
}
@EnableMethodSecurity(securedEnabled = true)
启用 方法级别的安全注解，用于控制单个方法的访问权限：
@PreAuthorize("hasRole('ADMIN')")
public void deleteUser() { }

@Secured("ROLE_USER")  // securedEnabled = true 启用此注解
public void viewProfile() { }

@PostAuthorize("returnObject.owner == authentication.name")
public Document getDocument() { }
对比
特性
@EnableWebSecurity
@EnableMethodSecurity
控制粒度
URL 路径级别
方法级别
配置方式
HttpSecurity 链式配置
注解在方法/类上
常用注解
无
@PreAuthorize, @Secured, @PostAuthorize
使用场景
全局 URL 规则
细粒度业务方法控制
你的代码中
简化版（OneWebSecurityConfigurerAdapter.java）同时使用两者，但无具体配置
完整版定义了 SecurityFilterChain，只用 @EnableMethodSecurity
通常两者配合使用：@EnableWebSecurity 处理全局 URL 规则，@EnableMethodSecurity 处理业务方法权限。



@AutoConfigureOrder(-1) 相同值的原因
两个类使用相同的 @AutoConfigureOrder(-1) 不会冲突，原因如下：
1. @AutoConfigureOrder 的作用
   这个注解只影响 Spring Boot 自动配置类之间 的加载顺序，值越小优先级越高。-1 表示要在默认的自动配置类（如 SecurityAutoConfiguration）之前加载。
2. 为什么两个都设为 -1
   // 两个类都需要在 Spring Security 默认配置之前初始化
   @AutoConfigureOrder(-1) // 先于 org.springframework.boot.autoconfigure.security.*
   目的是让 自定义的安全配置 先于 Spring Boot 内置的 SecurityAutoConfiguration 生效，避免被覆盖。
3. 相同值时的加载顺序
   当多个类有相同的 @AutoConfigureOrder 值时，Spring 会根据：
   Bean 依赖关系 自动推断顺序
   类名字母顺序 作为兜底
   在你的场景中，OneWebSecurityConfigurerAdapter 通过 @Resource 依赖 OneSecurityAutoConfiguration 中的 Bean：
   // OneWebSecurityConfigurerAdapter.java
   @Resource
   private AuthenticationEntryPoint authenticationEntryPoint; // 来自 OneSecurityAutoConfiguration
   @Resource
   private AccessDeniedHandler accessDeniedHandler;           // 来自 OneSecurityAutoConfiguration
   @Resource
   private TokenAuthenticationFilter authenticationTokenFilter; // 来自 OneSecurityAutoConfiguration
   Spring 会自动先初始化被依赖的 Bean，所以实际顺序是：
1. OneSecurityAutoConfiguration (创建 Bean)
   ↓
2. OneWebSecurityConfigurerAdapter (注入 Bean，配置 SecurityFilterChain)
   ↓
3. Spring Security 默认配置 (被自定义配置覆盖)
4. 如果想显式控制顺序
   可以使用不同的值：
   // 先加载
   @AutoConfigureOrder(-2)
   public class OneSecurityAutoConfiguration { }

// 后加载
@AutoConfigureOrder(-1)
public class OneWebSecurityConfigurerAdapter { }
但通常 不需要，因为 Spring 的依赖注入机制已经保证了正确的初始化顺序。
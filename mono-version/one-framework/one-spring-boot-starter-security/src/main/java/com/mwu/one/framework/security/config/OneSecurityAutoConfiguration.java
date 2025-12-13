package com.mwu.one.framework.security.config;

import com.mwu.one.framework.hutoolcommon.biz.system.oauth2.OAuth2TokenCommonApi;
import com.mwu.one.framework.security.core.context.contextMicrometer.SecurityContextThreadLocalAccessor;
import com.mwu.one.framework.security.core.context.contextMicrometer.TransmittableThreadLocalSecurityContextHolderStrategy;
import com.mwu.one.framework.security.core.context.virtual.VittualTransmittableThreadLocalSecurityContextHolderStrategy;
import com.mwu.one.framework.security.core.filter.TokenAuthenticationFilter;
import com.mwu.one.framework.security.core.handler.AccessDeniedHandlerImpl;
import com.mwu.one.framework.security.core.handler.AuthenticationEntryPointImpl;
import com.mwu.one.framework.web.core.handler.GlobalExceptionHandler;
import io.micrometer.context.ContextRegistry;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.config.MethodInvokingFactoryBean;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.core.task.support.TaskExecutorAdapter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.util.concurrent.Executors;

@AutoConfiguration
@EnableConfigurationProperties(SecurityProperties.class)
@AutoConfigureOrder(-1)
public class OneSecurityAutoConfiguration {

    @Resource
    private SecurityProperties securityProperties;

    /**
     * 认证失败处理类 Bean
     */
    /*
    在 AuthenticationEntryPointImpl 中，当认证失败时，它通过 ServletUtils.writeJSON
    直接向响应写入 JSON 错误信息（包含 UNAUTHORIZED 错误码），不会抛出异常。这是 Spring Security 的标准处理方式，用于返回 HTTP 401 状态码和错误详情
    AuthenticationEntryPoint 的默认值是 Http403ForbiddenEntryPoint，它会发送 HTTP 403 Forbidden 响应。。
如果不自定义，则使用默认的 403
     */
    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return new AuthenticationEntryPointImpl();
    }

    /**
     * 权限不够处理器 Bean
     * default AccessDeniedHandlerImpl 会返回 HTTP 403 Forbidden 响应
     */
    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return new AccessDeniedHandlerImpl();
    }

    /**
     * Spring Security 加密器
     * 考虑到安全性，这里采用 BCryptPasswordEncoder 加密器
     *
     * @see <a href="http://stackabuse.com/password-encoding-with-spring-security/">Password Encoding with Spring Security</a>
     */
    /*
    BCryptPasswordEncoder（基于 BCrypt 算法）是推荐的默认选择，因为它设计用于密码：慢速、加盐、适应性强，能有效抵抗攻击。
    你的代码中使用了 BCryptPasswordEncoder，这是标准的做法。
    BCryptPasswordEncoder 的构造函数可以接受一个整数参数，表示加密强度（strength），默认值为 10。这个值控制哈希计算的轮数（log rounds）
    ，范围通常为 4 到 31。更高的值会使加密更慢、更安全，但也增加计算成本。通过 securityProperties.getPasswordEncoderLength() 配置此值
    ，可以根据项目需求调整安全性与性能的平衡。
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(securityProperties.getPasswordEncoderLength());
    }


    /**
     * Token 认证过滤器 Bean
     */

    @Bean
    public TokenAuthenticationFilter authenticationTokenFilter(GlobalExceptionHandler globalExceptionHandler,
                                                               OAuth2TokenCommonApi oauth2TokenApi) {
        return new TokenAuthenticationFilter(securityProperties, globalExceptionHandler, oauth2TokenApi);
    }
/*
    @Bean("ss") // 使用 Spring Security 的缩写，方便使用
    public SecurityFrameworkService securityFrameworkService(PermissionCommonApi permissionApi) {
        return new SecurityFrameworkServiceImpl(permissionApi);
    }

     */


    @Bean
    @ConditionalOnMissingBean
    public SecurityContextThreadLocalAccessor securityContextThreadLocalAccessor() {
        SecurityContextThreadLocalAccessor accessor = new SecurityContextThreadLocalAccessor();
        ContextRegistry.getInstance().registerThreadLocalAccessor(accessor);
        return accessor;
    }


    /**
     * 基于 Micrometer Context Propagation 的 Security Context 策略
     * 配合 SecurityContextThreadLocalAccessor 实现线程池场景的上下文传播
     */
    /*
    作用：

        ✅ 创建策略实例
        ✅ 可以被其他 Bean 注入使用
        ✅ Spring 容器管理生命周期
        ❌ 但不会自动被 Spring Security 使用
     */
    @Bean
    @ConditionalOnMissingBean
    public TransmittableThreadLocalSecurityContextHolderStrategy micrometerSecurityContextHolderStrategy() {
        return new TransmittableThreadLocalSecurityContextHolderStrategy();
    }

    /**
     * 声明调用 {@link SecurityContextHolder#setStrategyName(String)} 方法，
     * 设置使用 {@link TransmittableThreadLocalSecurityContextHolderStrategy} 作为 Security 的上下文策略
     */
    /*
    作用：

        ✅ 告诉 Spring Security 使用哪个策略
        ✅ 调用 SecurityContextHolder.setStrategyName()
        ✅ 全局生效的配置
        ❌ 不创建实例，只做配置#

        1. micrometerSecurityContextHolderStrategy() Bean
   ↓
2. 创建 TransmittableThreadLocalSecurityContextHolderStrategy 实例
   ↓
3. securityContextHolderMethodInvokingFactoryBean() Bean
   ↓
4. 调用 SecurityContextHolder.setStrategyName("完整类名")
   ↓
5. Spring Security 内部反射创建策略实例
   ↓
6. 后续所有 SecurityContextHolder.getContext() 都使用新策略
     */
    @Bean
    public MethodInvokingFactoryBean securityContextHolderMethodInvokingFactoryBean() {
        MethodInvokingFactoryBean methodInvokingFactoryBean = new MethodInvokingFactoryBean();
        methodInvokingFactoryBean.setTargetClass(SecurityContextHolder.class);
        methodInvokingFactoryBean.setTargetMethod("setStrategyName");
        methodInvokingFactoryBean.setArguments(TransmittableThreadLocalSecurityContextHolderStrategy.class.getName());
        return methodInvokingFactoryBean;
    }
    /**
     * 配置异步任务执行器（可选）
     * 如果不配置，Spring Boot 会使用默认的线程池
     * Micrometer Context Propagation 会自动工作，无需特殊配置
     */
    /*
    @Bean
    public AsyncTaskExecutor applicationTaskExecutor() {
        return new TaskExecutorAdapter(Executors.newVirtualThreadPerTaskExecutor());
    }

     */




    /*

    With Default Spring Boot ThreadPool:

        @Service
        public class AsyncService {

            @Async  // Uses Spring's default thread pool
            public void processData() {
                // ✅ SecurityContext 自动传播！
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                System.out.println("User: " + auth.getName());
            }
        }
     */


    /*
    With Custom ThreadPool:

    @Configuration
public class AsyncConfig {

    @Bean(name = "customExecutor")
    public Executor customExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(50);
        executor.setQueueCapacity(100);
        executor.initialize();
        return executor;
    }
}

@Service
public class AsyncService {

    @Async("customExecutor")  // Uses custom thread pool
    public void processData() {
        // ✅ SecurityContext 仍然自动传播！
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    }
}


     */


    /*

    With Virtual Threads (Optional):

    @Configuration
public class VirtualThreadConfig {

    @Bean
    @Primary  // 设为主要执行器
    public AsyncTaskExecutor virtualThreadExecutor() {
        return new TaskExecutorAdapter(Executors.newVirtualThreadPerTaskExecutor());
    }
}

@Service
public class AsyncService {

    @Async  // 自动使用虚拟线程
    public void processData() {
        // ✅ SecurityContext 也能正常传播
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    }
}

     */


    /**
     * 配置虚拟线程专用的 Security Context 策略（可选）
     * 基于InheritableThreadLocal，配合虚拟线程使用
     * 注意：与 micrometerSecurityContextHolderStrategy 不能同时启用
     */
    /*
    @Bean
    @ConditionalOnMissingBean
    public VittualTransmittableThreadLocalSecurityContextHolderStrategy virtualThreadSecurityContextHolderStrategy() {
        return new VittualTransmittableThreadLocalSecurityContextHolderStrategy();
    }

    @Bean
    public MethodInvokingFactoryBean virtualThreadSecurityContextHolderMethodInvokingFactoryBean() {
        MethodInvokingFactoryBean methodInvokingFactoryBean = new MethodInvokingFactoryBean();
        methodInvokingFactoryBean.setTargetClass(SecurityContextHolder.class);
        methodInvokingFactoryBean.setTargetMethod("setStrategyName");
        methodInvokingFactoryBean.setArguments(VittualTransmittableThreadLocalSecurityContextHolderStrategy.class.getName());
        return methodInvokingFactoryBean;
    }
    */



}

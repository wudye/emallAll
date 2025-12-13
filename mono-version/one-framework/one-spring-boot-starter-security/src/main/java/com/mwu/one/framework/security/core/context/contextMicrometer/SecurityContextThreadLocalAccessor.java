package com.mwu.one.framework.security.core.context.contextMicrometer;

import io.micrometer.context.ThreadLocalAccessor;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

/*
SecurityContextThreadLocalAccessor 的静态块会在类加载时自动注册访问器，@Component 确保它作为
 Bean 被 Spring 管理，无需额外注入。如果移除 @Component，可在 OneSecurityAutoConfiguration 中添加一个 @PostConstruct 方法手动注册：


 在 Spring Boot Starter 模块中，为避免 @Component 导致意外扫描注册，建议移除 @Component，并在 OneSecurityAutoConfiguration
 中使用 @Bean 方法进行条件注册。这样仅在应用需要时注册访问器
 */

public class SecurityContextThreadLocalAccessor implements ThreadLocalAccessor<SecurityContext> {

    @Override
    public Object key() {
        return SecurityContext.class;
    }

    @Override
    public SecurityContext getValue() {
        return SecurityContextHolder.getContext();
    }

    @Override
    public void setValue(SecurityContext value) {
        SecurityContextHolder.setContext(value);
    }

    @Override
    public void reset() {
        SecurityContextHolder.clearContext();
    }
}

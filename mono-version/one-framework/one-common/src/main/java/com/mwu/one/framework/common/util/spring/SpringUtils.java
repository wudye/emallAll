// java
package com.mwu.one.framework.common.util.spring;

import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.web.context.ContextLoader;

import java.util.Objects;

/**
 * Spring 工具类（替代 Hutool SpringUtil）
 */
public final class SpringUtils {

    private SpringUtils() {}

    /**
     * 获取当前 Spring 应用上下文（基于 Web 应用上下文）
     *
     * @return ApplicationContext 或 null
     */
    public static ApplicationContext getApplicationContext() {
        return ContextLoader.getCurrentWebApplicationContext();
    }

    /**
     * 获取第一个激活的环境配置（如果没有激活配置，则返回默认配置中的第一个；都没有则返回 null）
     *
     * @return 活动环境名或 null
     */
    public static String getActiveProfile() {
        ApplicationContext ctx = getApplicationContext();
        if (ctx == null) {
            return null;
        }
        Environment env = ctx.getEnvironment();
        String[] active = env.getActiveProfiles();
        if (active != null && active.length > 0) {
            return active[0];
        }
        String[] defaults = env.getDefaultProfiles();
        if (defaults != null && defaults.length > 0) {
            return defaults[0];
        }
        return null;
    }

    /**
     * 是否为生产环境
     */
    public static boolean isProd() {
        String activeProfile = getActiveProfile();
        return Objects.equals("prod", activeProfile);
    }

    /**
     * 通过类型获取 Bean，找不到或上下文为 null 时返回 null
     */
    public static <T> T getBean(Class<T> requiredType) {
        ApplicationContext ctx = getApplicationContext();
        if (ctx == null) {
            return null;
        }
        return ctx.getBean(requiredType);
    }

    /**
     * 通过名称获取 Bean，找不到或上下文为 null 时返回 null
     */
    public static Object getBean(String name) {
        ApplicationContext ctx = getApplicationContext();
        if (ctx == null) {
            return null;
        }
        return ctx.getBean(name);
    }

    /**
     * 从 Environment 获取配置值
     */
    public static String getProperty(String key) {
        ApplicationContext ctx = getApplicationContext();
        if (ctx == null) {
            return null;
        }
        Environment env = ctx.getEnvironment();
        return env.getProperty(key);
    }
}

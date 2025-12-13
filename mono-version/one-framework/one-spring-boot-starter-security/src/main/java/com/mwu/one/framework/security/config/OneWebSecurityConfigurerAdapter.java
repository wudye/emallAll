package com.mwu.one.framework.security.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@AutoConfiguration
@AutoConfigureOrder(-1)
/*
在 Spring Boot 项目中，@EnableWebSecurity 不需要手动添加，因为：
Spring Boot 自动配置 - SecurityAutoConfiguration 会自动启用 Web Security
@AutoConfiguration - 当前类已经是自动配置类，会被 Spring Boot 自动扫描并应用
 */
// @EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
public class OneWebSecurityConfigurerAdapter {

    /*
    @Resource
    private WebProperties webProperties;
    @Resource
    private SecurityProperties securityProperties;

     */
}

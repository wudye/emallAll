package com.mwu.one.framework.security.config;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.List;

@ConfigurationProperties(prefix = "one.security")
@Validated
@Data
public class SecurityProperties {
    /**
     * HTTP 请求时，访问令牌的请求 Header
     */
    @NotEmpty(message = "Token Header 不能为空")
    private String tokenHeader = "Authorization";
    /**
     * HTTP 请求时，访问令牌的请求参数
     *
     * 初始目的：解决 WebSocket 无法通过 header 传参，只能通过 token 参数拼接
     */
    @NotEmpty(message = "Token Parameter 不能为空")
    private String tokenParameter = "token";

    /**
     * mock 模式的开关
     * Mock 模式
     * Mock 模式是一种用于开发和测试的安全绕过机制，允许开发者在不经过正常认证流程的情况下模拟登录用户。
     * 启用条件：当 mockEnable = true 时激活
     * 密钥验证：请求需携带正确的 mockSecret 才能生效
     * 绕过认证：通过密钥验证后，可以直接模拟指定用户身份，无需真实
     */
    @NotNull(message = "mock 模式的开关不能为空")
    private Boolean mockEnable = false;
    /**
     * 生产环境必须禁用（mockEnable = false）
     * 即使启用，也要配置复杂的 mockSecret，防止被滥用
     * mock 模式的密钥
     * 一定要配置密钥，保证安全性
     */
    @NotEmpty(message = "mock 模式的密钥不能为空") // 这里设置了一个默认值，因为实际上只有 mockEnable 为 true 时才需要配置。
    private String mockSecret = "test";

    /**
     * 免登录的 URL 列表
     */
    private List<String> permitAllUrls = Collections.emptyList();

    /**
     * PasswordEncoder 加密复杂度，增加计算开销，导致性能下降
     */
    private Integer passwordEncoderLength = 4;


}

package com.mwu.one.module.system.controller.admin.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/system/auth")
// 所有接口都需要进行参数校验。
@Validated
@Slf4j
// 在控制器类上使用 @Tag，并在方法上配合 @Operation 显示具体接口信息。运行后在 swagger-ui 或 doc.html 中会看到分组为 "管理后台 - 认证" 的接口列表。
@Tag(name = "management-authentication",  description = "management authentication apis login register etc")
public class AuthController {

    @PostMapping("/login")
    @PermitAll
    @Operation(summary = "use username and password to login", description = "use username and password to login")
    public String login() {
        return "login success";
    }
}

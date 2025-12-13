package com.mwu.one.framework.security.core.filter;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.mwu.one.framework.hutoolcommon.biz.system.oauth2.OAuth2TokenCommonApi;
import com.mwu.one.framework.hutoolcommon.biz.system.oauth2.dto.OAuth2AccessTokenCheckRespDTO;
import com.mwu.one.framework.hutoolcommon.exception.ServiceException;
import com.mwu.one.framework.hutoolcommon.pojo.CommonResult;
import com.mwu.one.framework.hutoolcommon.util.servlet.ServletUtils;
import com.mwu.one.framework.security.config.SecurityProperties;
import com.mwu.one.framework.security.core.LoginUser;
import com.mwu.one.framework.security.core.util.SecurityFrameworkUtils;
import com.mwu.one.framework.web.core.handler.GlobalExceptionHandler;
import com.mwu.one.framework.web.core.util.WebFrameworkUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Token 过滤器，验证 token 的有效性
 * 验证通过后，获得 {@link LoginUser} 信息，并加入到 Spring Security 上下文
 *
 * @author mwu
 * @date 2025/12/13
 */
/*

this token filter recieve  the token from request header or request parameter,
then check the token valid or not by calling oauth2TokenApi.checkAccessToken(token)
oauth2TokenApi.checkAccessToken(token) will check the token in redis or mysql and expire or not
if valid, build LoginUser object and set it to SecurityContextHolder, else if token is invalid
, return error response using globalExceptionHandler.
 */
@RequiredArgsConstructor
public class TokenAuthenticationFilter extends OncePerRequestFilter {

    private final SecurityProperties securityProperties;

    private final GlobalExceptionHandler globalExceptionHandler;

    private final OAuth2TokenCommonApi oauth2TokenApi;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // get authroization token from request.header or request.parameter
        String token = SecurityFrameworkUtils.obtainAuthorization(request, securityProperties.getTokenHeader(),
                securityProperties.getTokenParameter());

        if (StrUtil.isNotEmpty(token) ){
            // get userType from request  in UserTypeEnum
           // MEMBER(1, "会员"), // 面向 c 端，普通用户
             //        ADMIN(2, "管理员"); // 面向 b 端，管理后台
            Integer userType = WebFrameworkUtils.getLoginUserType(request);

            try {
                // 1.1 基于 token 构建登录用户
                LoginUser loginUser = buildLoginUserByToken(token, userType);
                // 1.2 模拟 Login 功能，方便日常开发调试
                if (loginUser == null) {
                    loginUser = mockLoginUser(request, token, userType);
                }

                // 2. 设置当前用户
                if (loginUser != null) {
                    SecurityFrameworkUtils.setLoginUser(loginUser, request);
                }
            } catch (Throwable ex) {
                /*
                是的，在 TokenAuthenticationFilter 的 doFilterInternal 方法中，当捕获到异常时，
                会通过 globalExceptionHandler.allExceptionHandler 处理异常，生成包含错误码和消息的 CommonResult，
                然后使用 ServletUtils.writeJSON 将其写入 HTTP 响应，不会抛出异常（即不会在终端或日志中抛出未处理的异常，
                而是优雅地返回错误响应）。这避免了异常传播，确保请求处理继续。
                 */
                CommonResult<?> result = globalExceptionHandler.allExceptionHandler(request, ex);
                ServletUtils.writeJSON(response, result);
                return;
            }

        }
        filterChain.doFilter(request, response);

    }

    private LoginUser buildLoginUserByToken(String token, Integer userType) {
        try {
            OAuth2AccessTokenCheckRespDTO accessToken = oauth2TokenApi.checkAccessToken(token);
            if (accessToken == null) {
                return null;
            }
            // 用户类型不匹配，无权限
            // 注意：只有 /admin-api/* 和 /app-api/* 有 userType，才需要比对用户类型
            // 类似 WebSocket 的 /ws/* 连接地址，是不需要比对用户类型的
            if (userType != null
                    && ObjectUtil.notEqual(accessToken.getUserType(), userType)) {
                throw new AccessDeniedException("错误的用户类型");
            }
            // 构建登录用户
            return new LoginUser().setId(accessToken.getUserId()).setUserType(accessToken.getUserType())
                    .setInfo(accessToken.getUserInfo()) // 额外的用户信息
                    .setTenantId(accessToken.getTenantId()).setScopes(accessToken.getScopes())
                    .setExpiresTime(accessToken.getExpiresTime());
        } catch (ServiceException serviceException) {
            // 校验 Token 不通过时，考虑到一些接口是无需登录的，所以直接返回 null 即可
            return null;
        }

    }

    /**
     * 模拟登录用户，方便日常开发调试
     *
     * 注意，在线上环境下，一定要关闭该功能！！！
     *
     * @param request 请求
     * @param token 模拟的 token，格式为 {@link SecurityProperties#getMockSecret()} + 用户编号
     * @param userType 用户类型
     * @return 模拟的 LoginUser
     */
    private LoginUser mockLoginUser(HttpServletRequest request,String token, Integer userType) {

        if (!securityProperties.getMockEnable()) {
            return null;
        }

        // 必须以 mockSecret 开头
        if (!token.startsWith(securityProperties.getMockSecret())) {
            return null;
        }

        // 构建模拟用户
        Long userId = Long.valueOf(token.substring(securityProperties.getMockSecret().length()));
        return new LoginUser().setId(userId).setUserType(userType)
                .setTenantId(WebFrameworkUtils.getTenantId(request));
    }
}

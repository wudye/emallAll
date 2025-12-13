package com.mwu.one.framework.security.core.handler;

import com.mwu.one.framework.hutoolcommon.pojo.CommonResult;
import com.mwu.one.framework.hutoolcommon.util.servlet.ServletUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.ExceptionTranslationFilter;

import java.io.IOException;

import static com.mwu.one.framework.hutoolcommon.exception.enums.GlobalErrorCodeConstants.UNAUTHORIZED;

/**
 * 访问一个需要认证的 URL 资源，但是此时自己尚未认证（登录）的情况下，返回 {@link GlobalErrorCodeConstants#UNAUTHORIZED} 错误码，从而使前端重定向到登录页
 *
 * 补充：Spring Security 通过 {@link ExceptionTranslationFilter#sendStartAuthentication(HttpServletRequest, HttpServletResponse, FilterChain, AuthenticationException)} 方法，调用当前类
 *
 * @author mwu
 *
 */
@Slf4j
// 当 Javadoc 注释中引用了不存在、无法访问或未导入的类/方法时，IDE 会产生警告 抑制 Javadoc 中引用无效 的警告：
@SuppressWarnings("JavadocReference") // 忽略文档引用报错
public class AuthenticationEntryPointImpl implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response, AuthenticationException authException)
            throws IOException, ServletException {
        log.debug("[commence][need UR({}), not login]", request.getRequestURI(), authException);
       /*
        这行代码使用 ServletUtils.writeJSON 将 CommonResult.error(UNAUTHORIZED) 生成的 JSON 对象写入 HTTP 响应体。例如，响应体可能为：
        {
          "code": 401,
          "msg": "未授权"
        }

                这样，当前端收到这个响应时，就可以根据 code 字段的值（401）来判断用户未登录，从而进行相应的处理，比如重定向到登录页面。
        */
        ServletUtils.writeJSON(response, CommonResult.error(UNAUTHORIZED));

    }
}

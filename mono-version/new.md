# `one-spring-boot-starter-security` 是基于 Spring Security 封装的安全框架 Starter，
提供认证、授权、Token 校验、操作日志等核心安全能力。业务项目引入即可获得统一的安全防护机制。
1. AuthenticationEntryPoint and AccessDeniedHandler
2. PasswordEncoder configuration
3. TokenAuthenticationFilter for JWT token validation
   implements OncePerRequestFilter, extracts the token from the Authorization header,
    validates it with the token saved in redis or mydsql, if not in redis but in mysql, refreshes the redis cache.
    if valid, sets the Authentication in SecurityContextHolder,  额外设置到 request 中，用于 ApiAccessLogFilter 可以获取到用户编号；
    原因是，Spring Security 的 Filter 在 ApiAccessLogFilter 后面，在它记录访问日志时，线上上下文已经没有用户编号等信息
    to build a new login user context for each request
    and a mock user object is created for each request test.

4. do OAuth2TokenCommonApi
5. GlobalExceptionHandler
6. OneWebAutoConfiguration
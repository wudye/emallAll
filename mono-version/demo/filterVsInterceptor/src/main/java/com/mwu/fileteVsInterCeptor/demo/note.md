Filter vs Interceptor 详细对比

Filter 和 Interceptor 是 Spring Web 中两个不同层次的拦截机制，它们有本质的区别。让我从多个维度来详细分析：

🎯 核心概念对比
Filter（过滤器）
    Servlet 规范：Java EE 标准，由 Servlet 容器管理
    作用范围：整个 Web 应用，包括静态资源
    执行位置：DispatcherServlet 之前
Interceptor（拦截器）
    Spring 框架：Spring MVC 专用机制
    作用范围：仅 Controller 层的请求
    执行位置：DispatcherServlet 内部
🏗️ 架构层级对比
    ![架构层级对比](vs.png)

对比维度	Filter	Interceptor
规范标准	Servlet 规范	Spring 框架
作用范围	整个 Web 应用	仅 Controller 层
执行时机	DispatcherServlet 之前	DispatcherServlet 内部
API 类型	javax.servlet.Filter	org.springframework.web.servlet.HandlerInterceptor
依赖注入	不支持 Spring 依赖注入	完全支持 Spring 特性
异常处理	需要手动处理	可利用 Spring 异常体系
性能影响	更早拦截，影响较大	范围更精确，影响较小
配置方式	@WebFilter 或 FilterRegistrationBean	实现 WebMvcConfigurer 或 @Component
📋 选择决策树
需要处理静态资源？
├── 是 → 使用 Filter
└── 否 → 需要 Spring 特性？
├── 是 → 使用 Interceptor
└── 否 → 考虑使用 Filter

需要访问 Spring Bean？
├── 是 → 使用 Interceptor
└── 否 → 两种都可以

需要在 DispatcherServlet 之前执行？
├── 是 → 使用 Filter
└── 否 → 使用 Interceptor

需要处理所有请求（包括非 Controller）？
├── 是 → 使用 Filter
└── 否 → 使用 Interceptor
🛡️ 最佳实践
1. 分层使用原则
   Filter Chain (基础设施层):
   ├── CORS 处理
   ├── 字符编码
   ├── 请求日志
   ├── 请求体缓存
   └── 安全过滤

Interceptor Chain (业务层):
├── 认证拦截
├── 权限校验
├── 参数预处理
├── 统一响应处理
└── 资源清理


🎯 总结
选择 Filter 的场景：

处理静态资源
需要 Servlet 规范级别的拦截
不需要 Spring 特性支持
性能要求极高
选择 Interceptor 的场景：

仅处理 Controller 请求
需要访问 Spring Bean
需要细粒度的权限控制
需要 Spring 异常处理机制
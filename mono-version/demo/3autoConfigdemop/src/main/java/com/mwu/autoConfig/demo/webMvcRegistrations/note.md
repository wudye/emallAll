WebMvcConfigurer（例如 WebMvcConfig implements WebMvcConfigurer）
用来“增量”定制 Spring MVC：添加参数解析器（addArgumentResolvers）、拦截器、消息转换器等。
由 Spring 在标准 MVC 配置流程中调用，能和 Spring Boot 的默认实现平滑合并（保留默认解析器/转换器并在其基础上添加自定义的）。
WebMvcRegistrations（例如你写的 CustomWebMvcRegistrations 返回一个 WebMvcRegistrations）
用来替换或提供 MVC 的核心实现类：RequestMappingHandlerMapping、RequestMappingHandlerAdapter、ExceptionHandlerExceptionResolver。
更具侵入性：你返回的实例会被用于构建内核组件，等同于“换掉”框架默认的实现。必须小心初始化这些对象（可能缺少框架原本注入的依赖/默认解析器等）。


增加路径前缀（基于包名）由 HandlerMapping 完成；添加自定义方法参数解析由 HandlerAdapter 完成；异常处理可由自定义解析器或 @ControllerAdvice 完成。

WebMvcRegistrations 详解
📋 什么是 WebMvcRegistrations？
WebMvcRegistrations 是 Spring Boot 提供的接口，用于在不完全禁用自动配置的情况下，自定义 Spring MVC 的核心组件。它提供了细粒度的控制，同时仍然受益于 Spring Boot 的自动配置。

🎯 核心目的
主要功能
自定义 MVC 组件，而不禁用自动配置
覆盖特定的 MVC Bean，同时保持其他组件的自动配置
提供选择性定制 的 Spring MVC 基础设施
使用场景
当你需要只自定义特定的 MVC 组件时
当你想保持 Spring Boot 的自动配置但修改部分功能时
当需要集成自定义的请求映射或处理器时

🏗️ 可以自定义的关键组件
1. RequestMappingHandlerMapping（请求映射处理器）
   Java
   插入
   复制
   新建文件
   保存
   应用代码
   @Override
   public RequestMappingHandlerMapping getRequestMappingHandlerMapping() {
   // 自定义处理器映射逻辑
   return new CustomRequestMappingHandlerMapping();
   }
2. RequestMappingHandlerAdapter（请求处理适配器）
   Java
   插入
   复制
   新建文件
   保存
   应用代码
   @Override
   public RequestMappingHandlerAdapter getRequestMappingHandlerAdapter() {
   // 自定义处理器适配器，增加额外功能
   return new CustomRequestMappingHandlerAdapter();
   }
3. ExceptionHandlerExceptionResolver（异常处理器）
   Java
   插入
   复制
   新建文件
   保存
   应用代码
   @Override
   public ExceptionHandlerExceptionResolver getExceptionHandlerExceptionResolver() {
   // 自定义异常处理
   return new CustomExceptionHandlerExceptionResolver();
   }
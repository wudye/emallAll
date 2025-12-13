// 1. 虚拟线程执行器用于 @Async 任务
@Async
public void asyncMethod() {
// 这里会自动使用虚拟线程
// Security Context 通过 InheritableThreadLocal 自动传递
SecurityContext context = SecurityContextHolder.getContext();
// 可以访问用户认证信息
}

// 2. 在 Controller 中
@GetMapping("/api/data")
public ResponseEntity<?> getData() {
// 主线程设置 Security Context
User user = SecurityContextHolder.getContext().getAuthentication();

    // 异步调用，上下文会自动传递
    asyncService.processUserRequest(user);
    
    return ResponseEntity.ok().build();
}


# application.yml
spring:
threads:
virtual:
enabled: true  # 启用虚拟线程

# 自定义安全配置
one:
security:
password-encoder-length: 10

in OneSecurityAutoConfiguration class:


//    /**
//     * 配置虚拟线程执行器，用于 @Async 异步任务
//     * 虚拟线程每次都是新建的，InheritableThreadLocal 可以正常传递上下文
//     */
//    
//    @Bean
//    public AsyncTaskExecutor applicationTaskExecutor() {
//        return new TaskExecutorAdapter(Executors.newVirtualThreadPerTaskExecutor());
//    }
//
//    /**
//     * 配置虚拟线程专用的 Security Context 策略
//     * 基于InheritableThreadLocal，配合虚拟线程使用
//     */
//    @Bean
//    @ConditionalOnMissingBean
//    public VittualTransmittableThreadLocalSecurityContextHolderStrategy virtualThreadSecurityContextHolderStrategy() {
//        return new VittualTransmittableThreadLocalSecurityContextHolderStrategy();
//    }
//
//    /**
//     * 声明调用 {@link SecurityContextHolder#setStrategyName(String)} 方法，
//     * 设置使用 {@link VittualTransmittableThreadLocalSecurityContextHolderStrategy} 作为 Security 的上下文策略
//     */
//    @Bean
//    public MethodInvokingFactoryBean virtualThreadSecurityContextHolderMethodInvokingFactoryBean() {
//        MethodInvokingFactoryBean methodInvokingFactoryBean = new MethodInvokingFactoryBean();
//        methodInvokingFactoryBean.setTargetClass(SecurityContextHolder.class);
//        methodInvokingFactoryBean.setTargetMethod("setStrategyName");
//        methodInvokingFactoryBean.setArguments(VittualTransmittableThreadLocalSecurityContextHolderStrategy.class.getName());
//        return methodInvokingFactoryBean;
//    }



Feature	Micrometer Context Propagation	Virtual Threads
适用场景	传统线程池	虚拟线程
传播机制	ThreadLocalAccessor + ContextRegistry	InheritableThreadLocal
线程复用	✅ 支持	❌ 每次新建
性能开销	中等	极低
兼容性	Java 8+	Java 21+


使用 VirtualInheritTransmittableThreadLocalSecurityContextHolderStrategy 当：
✅ 主要使用虚拟线程
✅ 简单的父子线程场景
✅ 不依赖线程池
✅ 追求最低性能开销
使用 TransmittableThreadLocalSecurityContextHolderStrategy 当：
✅ 使用 @Async 注解
✅ 使用 Spring 线程池
✅ 需要复杂异步场景
✅ 兼容传统线程池
📊 性能对比
指标	InheritableThreadLocal	Micrometer Context Propagation
内存开销	极低	中等
CPU 开销	最低	中等
传播速度	极快	快
兼容性	有限	极好
💡 总结
VirtualInheritTransmittableThreadLocalSecurityContextHolderStrategy = 简单高效 + 局限性大

适合：虚拟线程 + 简单场景
不适合：线程池 + 复杂异步
TransmittableThreadLocalSecurityContextHolderStrategy = 复杂 + 通用性强

适合：所有异步场景
缺点：需要 Micrometer 依赖 + 配置
建议： 在企业级应用中，推荐使用 Micrometer Context Propagation，因为它能处理所有异步场景，更加可靠和通用。


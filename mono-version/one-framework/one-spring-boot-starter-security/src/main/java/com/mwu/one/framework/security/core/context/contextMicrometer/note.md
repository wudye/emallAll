两个 Bean 的职责对比
Bean	主要职责	核心组件	作用范围
SecurityContextThreadLocalAccessor	上下文捕获与恢复	Micrometer ContextRegistry	线程间传播
TransmittableThreadLocalSecurityContextHolderStrategy	上下文存储与管理	Spring Security	当前线程存储

协作关系详解
完整的工作流程：
1. 主线程: 设置 SecurityContext
   ↓
2. TransmittableThreadLocalSecurityContextHolderStrategy.setContext()
   ↓
3. SecurityContext 存储到 ThreadLocal<SecurityContext>
   ↓
4. 线程切换: SecurityContextThreadLocalAccessor.getValue()
   ↓
5. Micrometer ContextRegistry 捕获并保存上下文
   ↓
6. 新线程: SecurityContextThreadLocalAccessor.setValue()  
   ↓
7. 新线程的 ThreadLocal 被设置
   ↓
8. TransmittableThreadLocalSecurityContextHolderStrategy.getContext()
   ↓
9. 新线程正确获取传播的上下文
   
Bean 1: SecurityContextThreadLocalAccessor
关键作用：

创建访问器 - 实现了 ThreadLocalAccessor<SecurityContext>
注册到 Micrometer - ContextRegistry.getInstance().registerThreadLocalAccessor(accessor)
提供 4 个核心方法：
    getValue() - 从当前线程捕获 SecurityContext
    setValue() - 在新线程恢复 SecurityContext
    key() - 标识访问器（用于去重）
    reset() - 清理上下文


Bean 2: TransmittableThreadLocalSecurityContextHolderStrategy
关键作用：

存储机制 - 使用 ThreadLocal<SecurityContext> 存储
Spring Security 集成 - 实现 SecurityContextHolderStrategy
提供 4 个核心方法：
    setContext() - 设置上下文到当前线程
    getContext() - 从当前线程获取上下文
    clearContext() - 清理当前线程上下文
    createEmptyContext() - 创建空上下文
🚀 实际协作示例
场景：@Async 异步调用
@Service
public class OrderService {

    // 1. 主线程（Controller 调用）
    public void createOrder(Order order) {
        // SecurityContextHolder.setContext() 被调用
        // ↓ TransmittableThreadLocalSecurityContextHolderStrategy.setContext()
        // ↓ ThreadLocal<SecurityContext> 存储
        SecurityContext context = SecurityContextHolder.getContext();
        
        // 2. 异步调用
        asyncService.processOrder(order);  // 这里会切换线程
    }
}

@Service  
public class AsyncService {

    @Async  // 线程切换发生在这里
    public void processOrder(Order order) {
        // 3. 线程切换前的捕获
        // ↓ SecurityContextThreadLocalAccessor.getValue() 被 Micrometer 调用
        // ↓ 从主线程的 ThreadLocal 获取 SecurityContext
        
        // 4. 线程切换后的恢复
        // ↓ SecurityContextThreadLocalAccessor.setValue() 被 Micrometer 调用  
        // ↓ 设置到新线程的 ThreadLocal
        
        // 5. 在新线程中使用
        SecurityContext context = SecurityContextHolder.getContext();
        // ↓ TransmittableThreadLocalSecurityContextHolderStrategy.getContext()
        // ↓ 从新线程的 ThreadLocal 获取
        
        Authentication auth = context.getAuthentication();  // ✅ 正常获取！
        String username = auth.getName();  // 主线程的用户名
    }
}

🔍 内部机制深度解析
Micrometer Context Propagation 的拦截点：
// Micrometer 会在以下时机调用 ThreadLocalAccessor：

// 1. 线程切换前（捕获）
public void beforeThreadSwitch() {
// 遍历所有注册的 ThreadLocalAccessor
for (ThreadLocalAccessor accessor : ContextRegistry.getAccessors()) {
Object value = accessor.getValue();  // 调用我们的 SecurityContextThreadLocalAccessor.getValue()
// 保存到 Micrometer 的传播上下文中
}
}

// 2. 线程切换后（恢复）
public void afterThreadSwitch() {
// 遍历所有注册的 ThreadLocalAccessor
for (ThreadLocalAccessor accessor : ContextRegistry.getAccessors()) {
accessor.setValue(savedValue);  // 调用我们的 SecurityContextThreadLocalAccessor.setValue()
// 恢复到新线程的 ThreadLocal 中
}
}
两个 Bean 的依赖关系图：
SecurityContextThreadLocalAccessor (Bean 1)
↓ 注册到
ContextRegistry (Micrometer 全局单例)
↓ 协调
Thread 切换机制 (Micrometer 内部)
↓ 调用
TransmittableThreadLocalSecurityContextHolderStrategy (Bean 2)
↓ 使用
ThreadLocal<SecurityContext> (线程局部存储)


// Bean 1: 桥接器 - 连接 Spring Security 和 Micrometer
SecurityContextThreadLocalAccessor {
getValue()    // 桥接：ThreadLocal → Micrometer
setValue()    // 桥接：Micrometer → ThreadLocal
}

// Bean 2: 存储器 - Spring Security 的存储机制
TransmittableThreadLocalSecurityContextHolderStrategy {
getContext()  // 存储：ThreadLocal 读写
setContext()  // 存储：ThreadLocal 读写
}
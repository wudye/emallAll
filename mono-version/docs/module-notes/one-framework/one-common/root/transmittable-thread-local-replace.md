com.alibaba:transmittable-thread-local 的常见方案（简短）：

在 Spring 项目中使用 TaskDecorator 或 自己的 Runnable/Callable 包装器，手动捕获/恢复 ThreadLocal（无第三方依赖，推荐用于公共库以减小耦合）。
若只需传递链路追踪/上下文（如 tracing、MDC），使用相应的追踪/日志框架（OpenTelemetry、Brave/Sleuth、Logback MDC）的上下文传播组件。
下面给出一个最常用的替代示例：使用 Spring 的 TaskDecorator 在线程池任务间传播自定义 ThreadLocal（不依赖 TTL）。
说明：MyContextHolder 用来读写需要传递的上下文；ContextCopyingTaskDecorator 捕获提交时的上下文并在执行时恢复；在 ThreadPoolTaskExecutor 上设置该 decorator 即可。

// java
public class MyContextHolder {
private static final ThreadLocal<String> CONTEXT = new InheritableThreadLocal<>();

    public static void set(String val) { CONTEXT.set(val); }
    public static String get() { return CONTEXT.get(); }
    public static void remove() { CONTEXT.remove(); }
}

// java
import org.springframework.core.task.TaskDecorator;

public class ContextCopyingTaskDecorator implements TaskDecorator {
@Override
public Runnable decorate(Runnable runnable) {
String captured = MyContextHolder.get();
return () -> {
String previous = MyContextHolder.get();
if (captured == null) {
MyContextHolder.remove();
} else {
MyContextHolder.set(captured);
}
try {
runnable.run();
} finally {
if (previous == null) {
MyContextHolder.remove();
} else {
MyContextHolder.set(previous);
}
}
};
}
}
// java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class TaskExecutorConfig {
@Bean("taskExecutor")
public ThreadPoolTaskExecutor taskExecutor() {
ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
executor.setCorePoolSize(10);
executor.setMaxPoolSize(50);
executor.setQueueCapacity(200);
executor.setTaskDecorator(new ContextCopyingTaskDecorator());
executor.initialize();
return executor;
}
}


简短结论：若不想引入外部依赖，优先用 Spring 的 TaskDecorator 或自定义包装器；若需要更全面的 ThreadLocal 传播（包括支持各种线程池/第三方框架），继续使用 Alibaba TTL。

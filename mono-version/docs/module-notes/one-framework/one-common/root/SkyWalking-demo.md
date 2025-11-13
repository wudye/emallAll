SkyWalking 是一个开源的分布式应用性能管理（APM）和可观测性平台，用于采集、存储、分析并可视化分布式系统的追踪（traces）、指标（metrics）、日志和服务拓扑。主要要点：
功能：分布式链路追踪、服务拓扑、指标聚合、告警、可视化 UI 和查询。
组件：语言/应用 Agent（如 Java Agent）、OAP（Analysis/Storage）服务器、Web UI、存储后端（如 Elasticsearch）和可扩展插件。
自动与手动埋点：Java 生态有 Java Agent 自动探针；apm-toolkit-trace 是程序化/注解式的手动埋点工具包，用于补充自动探针无法覆盖的场景。
与 AspectJ/aspectjweaver 的关系：只有在需要真正的字节码织入（例如对私有方法、类内部调用生效）时才需要 aspectjweaver；普通 Spring AOP（代理）多数情况下足够。
是否需要 spring-boot-starter-web：不是必须。作为公共/工具类模块，通常把运行时框架依赖标为 provided 或 optional，避免把 web starter 的运行时依赖强制传递到下游工程。
如果只想在编译时引用 SkyWalking 类型但不强制下游依赖，应把 apm-toolkit-trace 或 Spring 相关依赖设为 provided 或 optional；若需要在运行时上报追踪数据，则必须在运行时引入 SkyWalking Agent 或相应运行时依赖。
这是 SkyWalking 的 APM 跟踪工具包（apm-toolkit-trace），用途简要说明：
作用：用于在应用里埋点/上报链路追踪（创建/标记 Span、增加 Tag/Log、传播追踪上下文），方便把自定义代码的调用链和性能数据上报到 SkyWalking 后端。
常见用法：用注解标记关键方法或用程序化 API 在代码中创建/标记 span，以补充自动探针无法覆盖的逻辑（例如框架外的异步/线程边界、复杂业务逻辑等）。
是否必须：如果只是写公共工具类且不想强制下游项目依赖 SkyWalking，可以把该依赖设置为 provided 或 optional，这样只在编译时可见，最终应用需要时再自行引入运行时依赖；如果需要在运行时实际上报追踪数据，则不能设为 provided。

<dependency>
            <groupId>org.apache.skywalking</groupId>
            <artifactId>apm-toolkit-trace</artifactId>
        </dependency>
// Java
import org.apache.skywalking.apm.toolkit.trace.Trace;
import org.apache.skywalking.apm.toolkit.trace.ActiveSpan;

public class MyService {
@Trace(operationName = "MyService.doWork")
public void doWork() {
ActiveSpan.tag("userId", "123");
ActiveSpan.log("enter doWork");
// 业务逻辑...
}
}

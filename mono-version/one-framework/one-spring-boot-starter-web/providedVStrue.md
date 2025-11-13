区别简短说明：
<scope>provided</scope>
表示本模块编译时可见、测试可用，但不会被打包到产物中（运行时由容器/上游提供）。
控制的是编译/运行时与打包行为（常用于 servlet-api、容器库、JDK/容器提供的类）。
通常不会在运行时随产物一并提供给最终部署环境。
<optional>true</optional>
表示“可选依赖”，只影响传递性：下游依赖你的模块时不会自动继承这个依赖。
不改变本模块自己对该依赖的编译/打包行为（仍受 scope 控制）。
适合库中非必须或仅用于编译/增强（annotation processor、可选集成）的依赖，避免强制下游引入。
要点汇总：
provided 侧重于“谁在运行时提供”；optional 侧重于“是否把这个依赖传递给使用者”。
两者可同时使用（例如：<scope>provided</scope> + <optional>true</optional>），表示既由运行环境提供又不希望传递给下游
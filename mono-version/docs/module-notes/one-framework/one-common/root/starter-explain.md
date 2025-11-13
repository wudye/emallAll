what is starter like  spring-boot-starter-validation in springboot, what is the difference with  this public module

什么是 spring-boot-starter-*：Starter 是 Spring Boot 提供的“聚合依赖”（convenience starter），把一组常用的库、实现和自动配置一并声明为一个依赖，方便应用直接引入。Starter 通常带有运行时实现（transitive runtime deps）和 Spring Boot 的自动配置支持，面向最终应用。
什么是公共模块（one-common）：
公共模块是库/组件，目的是给下游项目编译时使用其 API/工具类，不应强制带入具体运行时实现。
因此常把像 jakarta.validation-api、slf4j-api、guava 等标为 provided 或 optional，仅保证编译期可见、阻断传递，使最终应用自行提供运行时实现（比如通过 starter）。
关键区别（要点）：
依赖传递性：Starter 会传递实现依赖（会被下游自动拉入）；公共库用 provided/optional 阻断传递。
是否包含实现：Starter 通常包含实现（例如 hibernate-validator、logback）；公共模块只依赖 API 类型，不包含实现。
目标对象：Starter 面向最终应用；公共模块面向被其他模块依赖的库。
自动配置：Starter 可能触发 Spring Boot 自动配置；公共库通常不包含自动配置，避免影响宿主应用。
版本/冲突控制：公共库用 provided/optional 可减少对下游依赖版本的强制，降低冲突风险。
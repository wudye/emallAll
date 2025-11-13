MapStruct：编译期生成映射代码，性能最好，推荐用于库（零反射开销）。

Spring BeanUtils / 手写转换：无第三方依赖，最可控，适合公共库以减小耦合。

简短建议：若追求性能和在库中减小运行时依赖，优先选 MapStruct；若追求快速开发和少量配置，可选 ModelMapper 或 Orika；若想避免第三方依赖，使用 Spring BeanUtils 或手写转换。
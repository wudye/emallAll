包级别的描述文件通常指 Java 的 package-info.java。作用简要说明：
用途：为整个包提供文档（Javadoc）和包级注解；便于在生成的文档中看到包的说明。
常见用法：放置包级注解（例如 @ParametersAreNonnullByDefault、Spring 的 @NonNullApi、JAXB 的 @XmlSchema 等），或放包级的约束/默认策略。
运行影响：只有注释本身不会改变运行行为；如果包含被框架或编译器识别的注解，才会影响校验/序列化/空性检查等行为。
是否必须：不是必须，只是提供说明和集中设置包级配置的地方。
示例说明：下面示例展示在 package-info.java 放 Javadoc 和一个包级注解（仅示例，需按项目依赖选择注解）。
简短示例代码：

java
/**
* 本包用于实现参数校验相关工具与约束说明。
  */
  @javax.annotation.ParametersAreNonnullByDefault
  package cn.iocoder.yudao.framework.common.validation;

import javax.annotation.ParametersAreNonnullByDefault;

用 MapStruct + 字典服务（已在项目中有 MapStruct，推荐）
使用 ModelMapper 或 Dozer，配合自定义转换器
用 Jackson 自定义序列化/后处理添加 `*Text` 字段
自行实现注解 + AOP/返回值处理器（等价替代 easy-trans-anno）
使用 `cn.hutool:hutool-core` 的字典/转换工具作为辅助  

<dependency>
                    <groupId>com.fhs-opensource</groupId> <!-- VO 数据翻译 -->
                    <artifactId>easy-trans-spring-boot-starter</artifactId>
                    <version>${easy-trans.version}</version>
                    <exclusions>
                        <exclusion>
                            <groupId>org.springframework</groupId>
                            <artifactId>spring-context</artifactId>
                        </exclusion>
                        <exclusion>
                            <groupId>org.springframework.cloud</groupId>
                            <artifactId>spring-cloud-commons</artifactId>
                        </exclusion>
                    </exclusions>
                </dependency>
                <dependency>
                    <groupId>com.fhs-opensource</groupId>
                    <artifactId>easy-trans-mybatis-plus-extend</artifactId>
                    <version>${easy-trans.version}</version>
                </dependency>
                <dependency>
                    <groupId>com.fhs-opensource</groupId>
                    <artifactId>easy-trans-anno</artifactId>
                    <version>${easy-trans.version}</version>
                </dependency>

com.fhs-opensource/easy-trans-anno 是一个用于 数据翻译 的 Java 依赖库，主要用于简化数据转换和翻译的场景。以下是它的核心功能和用途：

主要功能：
注解驱动的数据翻译：

通过 @Trans 等注解标记需要翻译的字段，自动完成数据转换。
减少手动编写转换逻辑的代码量。
支持多种数据源：

可以从数据库、枚举或自定义数据源中获取翻译内容。
适用于国际化（i18n）或动态数据映射。
与框架无缝集成：

兼容 Spring 等主流 Java 框架。
常用于需要将原始数据转换为用户友好格式的场景。
轻量级设计：

对性能影响小，适合高并发或性能敏感的应用。
典型应用场景：
枚举翻译：将枚举值转换为可读文本（如 USER_ROLE.ADMIN → "管理员"）。
数据库字段翻译：将存储的 ID 或状态码转换为描述性文字（如 status: 1 → "启用"）。
API 数据转换：在返回给前端时动态翻译数据字段。
在项目中的用途：
在你的 pom.xml 中， easy-trans-anno 被默认引入，主要是为了方便 xxx-module-api 包使用数据翻译功能。如果项目中不需要此功能，可以移除该依赖；否则，它会显著简化数据转换的逻辑实现。

配置文件格式
lombok.config 文件在 编译时 被读取和执行，而不是运行时。具体来说：
Java 编译阶段 - 当你使用 javac 或通过 IDE/Maven 编译项目时，Lombok 作为注解处理器（Annotation Processor）被触发
IDE 实时编译 - IntelliJ IDEA 在你编写代码时会实时读取该配置
执行方式
Lombok 通过以下流程处理配置：
源代码编译 → Lombok 注解处理器启动 → 查找 lombok.config → 应用配置 → 生成代码
配置文件查找规则
Lombok 从源文件所在目录开始，向上递归查找 lombok.config 文件：
src/main/java/com/example/MyClass.java
↓ 查找
src/main/java/com/example/lombok.config
src/main/java/lombok.config
src/lombok.config
lombok.config  ← 通常放在项目根目录
由于你配置了 config.stopBubbling = true，查找会在当前配置文件所在目录停止。
如何验证配置生效
Maven 编译：
mvn clean compile
查看生成的字节码：在 IntelliJ 中使用 View → Show Bytecode 或反编译 .class 文件，确认 toString()、equals() 等方法是否调用了 super。
注意事项
修改 lombok.config 后需要 重新编译 项目才能生效
在 IntelliJ 中可能需要 Build → Rebuild Project
配置文件必须命名为 lombok.config，不能是其他名称

# 这行配置表示 Lombok 的配置文件搜索将停止向上级目录冒泡。默认情况下，Lombok 会从当前目录开始向上查找 lombok.config 文件，
# 直到找到根目录或配置了 config.stopBubbling = true 的文件为止。这种设置可以确保当前目录的配置文件是唯一生效的
config.stopBubbling = true
# 该配置影响 Lombok 自动生成的 toString 方法行为。设置为 CALL 表示在生成的 toString 方法中会调用父类的 toString 方法。
# 在继承场景下非常有用，可以确保父类的字段也包含在 toString 输出中
lombok.tostring.callsuper=CALL
# 这行配置控制 Lombok 自动生成的 equals 和 hashCode 方法是否调用父类的实现。设置为 CALL 表示生成的 equals 和 hashCode
# 方法会包含父类字段的比较逻辑。这对于继承关系中的对象比较和哈希计算非常重要。
lombok.equalsandhashcode.callsuper=CALL
# 该配置启用链式访问器（chainable accessors）。当使用 Lombok 的 @Accessors(chain = true) 注解时
# ，生成的 setter 方法会返回当前对象实例，从而支持链式调用。例如：
# MyClass obj = new MyClass().setField1(value1).setField2(value2);
lombok.accessors.chain=true

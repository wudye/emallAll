package com.mwu.one.server;


import org.springframework.boot.autoconfigure.SpringBootApplication;

/*

抑制 IDE 警告：IDEA 无法识别 ${one.info.base-package} 这样的动态表达式
避免误报：防止 IDE 提示"找不到包"的错误提示
开发体验：让开发者专注于业务逻辑，不被 IDE 警告干扰
 */
@SuppressWarnings("SpringComponentScan") // 忽略 IDEA 无法识别 ${one.info.base-package}
/*
Spring 配置解析流程：
1. Spring Boot 读取 application.yml
   ↓
2. 解析 ${one.info.base-package} → "com.mwu.one"
   ↓
3. 替换扫描路径：
   - "com.mwu.one.server"
   - "com.mwu.one.module"
   ↓
4. 执行组件扫描，注册所有 @Controller, @Service, @Component
IDEA 分析时：
├── 看到 ${one.info.base-package}
├── 无法在编译时解析这个表达式
├── 认为这可能是一个无效的包路径
└── 显示黄色警告："Package does not exist"
 */
@SpringBootApplication(scanBasePackages = {"${one.info.base-package}.server", "${one.info.base-package}.module"})
/*
如果删除 scanBasePackages ，Spring Boot 不会扫描所有文件，而是有特定的默认扫描规则。
Spring Boot 只会扫描：

✅ com.mwu.one.server 包及其子包
❌ com.mwu.one.module 不会被扫描
❌ com.mwu.one.framework 不会被扫描
📍 默认扫描规则详解
Spring Boot 的默认行为：
启动类位置：com.mwu.one.server.OneServerApplication
                    ↓
默认扫描范围：com.mwu.one.server 包及其所有子包
 */
public class OneServerApplication {
    public static void main(String[] args) {
        org.springframework.boot.SpringApplication.run(OneServerApplication.class, args);
    }
}

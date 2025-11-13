
// java
package com.mwu.example;

import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.util.Assert;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

public class SpringCoreExample {

    public static void main(String[] args) {
        try {
            // 1) 使用 DefaultResourceLoader 加载类路径资源（spring-core 提供的 Resource 抽象）
            DefaultResourceLoader loader = new DefaultResourceLoader();
            Resource res = loader.getResource("classpath:sample.txt");

            // 2) Assert 用于快速校验（spring-core 提供的断言工具）
            Assert.isTrue(res.exists(), "`sample.txt` must exist on classpath");

            // 读取并打印资源内容
            try (InputStream is = res.getInputStream();
                 BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                System.out.println("----- sample.txt 内容 start -----");
                while ((line = br.readLine()) != null) {
                    System.out.println(line);
                }
                System.out.println("----- sample.txt 内容 end -----");
            }

            // 3) ClassUtils: 在运行时解析类名并获取类对象
            ClassLoader cl = ClassUtils.getDefaultClassLoader();
            Class<?> listClass = ClassUtils.forName("java.util.ArrayList", cl);
            System.out.println("解析到类: " + listClass.getName());

            // 4) ReflectionUtils: 遍历类的方法并打印（spring-core 提供的反射工具）
            System.out.println("ArrayList 的部分方法：");
            ReflectionUtils.doWithMethods(listClass, (Method m) -> System.out.println("  - " + m.getName()));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

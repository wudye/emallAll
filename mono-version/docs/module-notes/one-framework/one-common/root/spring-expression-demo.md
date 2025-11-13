含义：spring-expression 提供 Spring Expression Language (SpEL) 的实现，用于在运行时解析/求值表达式（属性访问、方法调用、集合操作、逻辑/算术运算等）。
在 pom.xml 中标为 provided 的含义：编译时可见、不会被打包到产物中。适用于公共/ starter 模块只需要类型和编译期检查，但不想强制把 SpEL 的运行时实现传递给最终应用（最终应用自行引入运行时依赖）。
常见使用场景：@Value 表达式、缓存/条件注解的 condition、Spring Security 表达式、动态 bean 配置或在程序中动态求值表达式。


// java
package com.example;

import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

public class SpelDemo {
public static void main(String[] args) {
ExpressionParser parser = new SpelExpressionParser();
StandardEvaluationContext ctx = new StandardEvaluationContext();
ctx.setVariable("x", 10);

        Expression exp1 = parser.parseExpression("#x * 2 + T(java.lang.Math).max(3, 5)");
        Integer result = exp1.getValue(ctx, Integer.class);
        System.out.println("result = " + result); // 输出 result = 25

        Expression exp2 = parser.parseExpression("'Hello '.concat('SpEL')");
        System.out.println(exp2.getValue(String.class)); // 输出 Hello SpEL
    }
}

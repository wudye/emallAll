package com.mwu.one.framework.common.enums;

/**
 * Web 过滤器顺序的枚举类，保证过滤器按照符合我们的预期
 *
 *  考虑到每个 starter 都需要用到该工具类，所以放到 common 模块下的 enums 包下
 *
 * @author mwu
 */

/*

interface 用来声明常量是允许的，不会报错。原因与建议如下：
原因（为什么不需要实现）：Java 中接口里的字段隐式为 public static final，因此把一组常量放在接口里只是把常量暴露为静态字段，容器/编译器不会要求实现类来“实现”这些常量，使用时直接 WebFilterOrderEnum.CORS_FILTER 即可，所以不会导致运行或编译错误。
不足（为什么很多人不推荐）：把常量放在接口里会把接口当作“常量容器”，这违背接口用于定义类型/行为的语义（称为 constant interface anti-pattern，见 Joshua Bloch 建议）。如果将来需要扩展行为或附加元数据，接口常量不够表达。
更好的替代：
若只是纯常量，推荐用 public final 的工具类并加上私有构造器，语义更清晰且不会被用作类型。
若常量需要附带行为或元数据（例如每个过滤器可以带方法或属性），使用 enum 更合适：类型安全并支持方法/字段。
 */
public interface WebFilterOrderEnum {

    int CORS_FILTER = Integer.MIN_VALUE;

    int TRACE_FILTER = CORS_FILTER + 1;

    int REQUEST_BODY_CACHE_FILTER = Integer.MIN_VALUE + 500;

    int API_ENCRYPT_FILTER = REQUEST_BODY_CACHE_FILTER + 1;

    // OrderedRequestContextFilter 默认为 -105，用于国际化上下文等等

    int TENANT_CONTEXT_FILTER = - 104; // 需要保证在 ApiAccessLogFilter 前面

    int API_ACCESS_LOG_FILTER = -103; // 需要保证在 RequestBodyCacheFilter 后面

    int XSS_FILTER = -102;  // 需要保证在 RequestBodyCacheFilter 后面

    // Spring Security Filter 默认为 -100，可见 org.springframework.boot.autoconfigure.security.SecurityProperties 配置属性类

    int TENANT_SECURITY_FILTER = -99; // 需要保证在 Spring Security 过滤器后面

    int FLOWABLE_FILTER = -98; // 需要保证在 Spring Security 过滤后面

    int DEMO_FILTER = Integer.MAX_VALUE;

}
/*

public final class WebFilterOrderConstants {

    private WebFilterOrderConstants() { * prevent instantiation * }

public static final int CORS_FILTER = Integer.MIN_VALUE;
public static final int TRACE_FILTER = CORS_FILTER + 1;
public static final int REQUEST_BODY_CACHE_FILTER = Integer.MIN_VALUE + 500;
public static final int API_ENCRYPT_FILTER = REQUEST_BODY_CACHE_FILTER + 1;
public static final int TENANT_CONTEXT_FILTER = -104;
public static final int API_ACCESS_LOG_FILTER = -103;
public static final int XSS_FILTER = -102;
public static final int TENANT_SECURITY_FILTER = -99;
public static final int FLOWABLE_FILTER = -98;
public static final int DEMO_FILTER = Integer.MAX_VALUE;
}

 */

/**
 * 当你需要把顺序和其它元数据/方法绑定在一起时，使用 enum。
 */
/*
public enum WebFilterOrder {
    CORS(Integer.MIN_VALUE),
    TRACE(Integer.MIN_VALUE + 1),
    REQUEST_BODY_CACHE(Integer.MIN_VALUE + 500),
    API_ENCRYPT(Integer.MIN_VALUE + 501),
    TENANT_CONTEXT(-104),
    API_ACCESS_LOG(-103),
    XSS(-102),
    TENANT_SECURITY(-99),
    FLOWABLE(-98),
    DEMO(Integer.MAX_VALUE);

    private final int order;

    WebFilterOrder(int order) { this.order = order; }

    public int getOrder() { return order; }
}

 */
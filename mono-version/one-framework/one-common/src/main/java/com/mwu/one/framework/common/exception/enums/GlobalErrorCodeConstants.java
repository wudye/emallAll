package com.mwu.one.framework.common.exception.enums;


import com.mwu.one.framework.common.exception.ErrorCode;

/**
 * 这是一个精心设计的错误码封装类，体现了企业级应用中错误管理的最佳实践
 * 全局错误码枚举
 * 0-999 系统异常编码保留
 *
 * 一般情况下，使用 HTTP 响应状态码 https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status
 * 虽然说，HTTP 响应状态码作为业务使用表达能力偏弱，但是使用在系统层面还是非常不错的
 * 比较特殊的是，因为之前一直使用 0 作为成功，就不使用 200 啦。
 *
 * @author mwu
 */


/*

rrorCode 类详细解析
这是一个精心设计的错误码封装类，体现了企业级应用中错误管理的最佳实践。让我从设计理念到具体实现来深入分析：

🎯 核心设计目标
主要用途：统一错误码管理，为系统提供结构化的错误信息载体。

设计理念：

类型安全：用对象替代原始类型，避免魔法数字
扩展性：为国际化（i18n）预留设计空间
标准化：统一错误码的格式和访问方式
分层管理：区分全局错误码和业务错误码
🏗️ 整体架构设计
错误码分类体系
错误码范围划分：
├── 全局错误码：[0, 999]
│   ├── 系统级错误
│   ├── HTTP 协议错误
│   └── 通用业务错误
└── 业务错误码：[1,000,000,000, +∞)
    ├── 用户模块错误
    ├── 订单模块错误
    └── 支付模块错误

 这里的 GlobalErrorCodeConstants 本质上是一个“常量容器”（interface 常量），而不是 Java 的 enum。Javadoc 里写的“枚举”是语义上的「一组枚举式常量」，不是语言层面的 enum。原因与取舍如下（简短）：
为什么用 interface（常量容器）：
interface 中的字段隐式为 public static final，适合集中定义共享常量。
可以在不同模块或类中按需扩展、合并常量，不会像 enum 那样在编译时固定全部成员。
写法简单，不需要实现额外方法或转换逻辑，便于旧项目兼容（例如项目历史上使用 0 表示成功）。
interface 的缺点：
每个常量是 new ErrorCode(...) 的实例，无法保证单例身份（不同地方不能用 == 比较）。
不利于枚举式的行为（例如 values()、switch 或统一实现接口方法）。
可读性/类型安全不如 enum（无法用类型限制仅为某几种值）。
 */
public interface GlobalErrorCodeConstants {

    ErrorCode SUCCESS = new ErrorCode(0, "成功");

    // ========== 客户端错误段 ==========

    ErrorCode BAD_REQUEST = new ErrorCode(400, "请求参数不正确");
    ErrorCode UNAUTHORIZED = new ErrorCode(401, "账号未登录");
    ErrorCode FORBIDDEN = new ErrorCode(403, "没有该操作权限");
    ErrorCode NOT_FOUND = new ErrorCode(404, "请求未找到");
    ErrorCode METHOD_NOT_ALLOWED = new ErrorCode(405, "请求方法不正确");
    ErrorCode LOCKED = new ErrorCode(423, "请求失败，请稍后重试"); // 并发请求，不允许
    ErrorCode TOO_MANY_REQUESTS = new ErrorCode(429, "请求过于频繁，请稍后重试");

    // ========== 服务端错误段 ==========

    ErrorCode INTERNAL_SERVER_ERROR = new ErrorCode(500, "系统异常");
    ErrorCode NOT_IMPLEMENTED = new ErrorCode(501, "功能未实现/未开启");
    ErrorCode ERROR_CONFIGURATION = new ErrorCode(502, "错误的配置项");

    // ========== 自定义错误段 ==========
    ErrorCode REPEATED_REQUESTS = new ErrorCode(900, "重复请求，请稍后重试"); // 重复请求
    ErrorCode DEMO_DENY = new ErrorCode(901, "演示模式，禁止写操作");

    ErrorCode UNKNOWN = new ErrorCode(999, "未知错误");

}

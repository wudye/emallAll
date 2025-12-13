package com.mwu.one.framework.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文档地址
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum DocumentEnum {

    // TODO 修改为自己的文档地址

    REDIS_INSTALL("https://github.com/wudye?tab=repositories", "Redis 安装文档"),
    TENANT("https://github.com/wudye?tab=repositories", "SaaS 多租户文档");

    private final String url;
    private final String memo;

}

package com.mwu.one.framework.operatelog.config;

import com.mwu.one.framework.operatelog.core.service.LogRecordServiceImpl;
import com.mzt.logapi.service.ILogRecordService;
import com.mzt.logapi.starter.annotation.EnableLogRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * handle the operate log configuration
 *
 * @author mwu
 */
// @EnableLogRecord(tenant = "") 注解启用了操作日志记录功能
@EnableLogRecord(tenant = "") // seemingly don't need tenant, so just give it an empty string
@AutoConfiguration
@Slf4j
public class OneOperateLogConfiguration {

    /*
    @LogRecord 注解
        需要一个 ILogRecordService 的实现类，用于记录日志

     */
    @Bean
    @Primary
    public ILogRecordService iLogRecordServiceImpl() {
        return new LogRecordServiceImpl();
    }

}

package com.mwu.one.framework.operatelog.core.service;


import com.mwu.one.framework.hutoolcommon.biz.system.logger.OperateLogCommonApi;
import com.mwu.one.framework.hutoolcommon.biz.system.logger.dto.OperateLogCreateReqDTO;
import com.mwu.one.framework.hutoolcommon.util.monitor.TracerUtils;
import com.mwu.one.framework.hutoolcommon.util.servlet.ServletUtils;

import com.mzt.logapi.beans.LogRecord;
import com.mzt.logapi.service.ILogRecordService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 操作日志 ILogRecordService 实现类
 *
 * 基于 {@link OperateLogCommonApi} 实现，记录操作日志
 *
 * @author HUIHUI
 */
@Slf4j
public class LogRecordServiceImpl implements ILogRecordService {


    @Override
    public void record(LogRecord logRecord) {

    }

    @Override
    public List<LogRecord> queryLog(String bizNo, String type) {
        return List.of();
    }

    @Override
    public List<LogRecord> queryLogByBizNo(String bizNo, String type, String subType) {
        return List.of();
    }
}
package com.mwu.autoConfig.demo.asyncError;


import com.mwu.one.framework.hutoolcommon.biz.infra.logger.ApiErrorLogCommonApi;
import com.mwu.one.framework.hutoolcommon.biz.infra.logger.dto.ApiErrorLogCreateReqDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class ApiErrorLogServiceImpl implements ApiErrorLogCommonApi {
    private static final Logger log = LoggerFactory.getLogger(ApiErrorLogServiceImpl.class);

    // 同步的记录逻辑（实现接口的同步方法）
    @Override
    public void createApiErrorLog(ApiErrorLogCreateReqDTO createDTO) {
        // 这里为同步保存逻辑，例如写 DB、调用另一个服务等
        log.info("同步保存错误日志: userId={}, url={}, message={}",
                createDTO.getUserId(), createDTO.getRequestUrl(), createDTO.getExceptionMessage());
    }

    // 可选：在实现类上定义带指定线程池的异步方法，直接复用同步逻辑
    @Async("apiErrorLogExecutor")
    public void createApiErrorLogAsyncUsingExecutor(ApiErrorLogCreateReqDTO createDTO) {
        createApiErrorLog(createDTO);
    }
}
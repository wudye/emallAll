package com.mwu.one.module.infra.api.logger;

import com.mwu.one.framework.hutoolcommon.biz.infra.logger.ApiAccessLogCommonApi;
import com.mwu.one.framework.hutoolcommon.biz.infra.logger.dto.ApiAccessLogCreateReqDTO;
import com.mwu.one.module.infra.service.logger.ApiAccessLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * API 访问日志的 API 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class ApiAccessLogApiImpl implements ApiAccessLogCommonApi {

    @Resource
    private ApiAccessLogService apiAccessLogService;

    @Override
    public void createApiAccessLog(ApiAccessLogCreateReqDTO createDTO) {
        apiAccessLogService.createApiAccessLog(createDTO);
    }

}

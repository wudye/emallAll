package com.mwu.autoConfig.demo.asyncError;
import com.mwu.one.framework.hutoolcommon.biz.infra.logger.ApiErrorLogCommonApi;
import com.mwu.one.framework.hutoolcommon.biz.infra.logger.dto.ApiErrorLogCreateReqDTO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {
    private final ApiErrorLogCommonApi apiErrorLogApi;

    public DemoController(ApiErrorLogCommonApi apiErrorLogApi) {
        this.apiErrorLogApi = apiErrorLogApi;
    }

    @PostMapping("/demo/error")
    public String triggerErrorLog(@RequestBody ApiErrorLogCreateReqDTO dto) {
        // 1) 使用接口中已有的默认异步方法（含 @Async），或
        apiErrorLogApi.createApiErrorLogAsync(dto); // 立即返回，日志在后台线程执行

        // 2) 或者调用实现类上带线程池的异步方法（如果需要指定线程池）
        // ((ApiErrorLogServiceImpl) apiErrorLogApi).createApiErrorLogAsyncUsingExecutor(dto);

        return "ok";
    }
}
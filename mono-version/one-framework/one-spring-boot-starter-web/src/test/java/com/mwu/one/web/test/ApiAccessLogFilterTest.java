package com.mwu.one.web.test;


import com.mwu.one.framework.apilog.filter.ApiAccessLogFilter;
import com.mwu.one.framework.hutoolcommon.biz.infra.logger.ApiAccessLogCommonApi;
import com.mwu.one.framework.hutoolcommon.biz.infra.logger.dto.ApiAccessLogCreateReqDTO;
import com.mwu.one.framework.web.config.WebProperties;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import jakarta.servlet.FilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ApiAccessLogFilterTest {

    @Test
    void testDoFilter_recordsLog_and_callsApi() throws Exception {
        // 准备
        ApiAccessLogCommonApi apiMock = mock(ApiAccessLogCommonApi.class);
        WebProperties webProperties = new WebProperties();
        ApiAccessLogFilter filter = new ApiAccessLogFilter(webProperties, "test-app", apiMock);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod("POST");
        request.setRequestURI("/test");
        request.setContentType("application/json");
        request.setContent("{\"username\":\"u\",\"password\":\"p\"}".getBytes());
        request.addParameter("q", "v");

        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        doAnswer(invocation -> {
            // 模拟 Controller 正常执行
            return null;
        }).when(chain).doFilter(any(), any());

        // 执行
        filter.doFilter(request, response, chain);

        // 等待并验证异步调用已发生，捕获具体 DTO
        ArgumentCaptor<ApiAccessLogCreateReqDTO> captor = ArgumentCaptor.forClass(ApiAccessLogCreateReqDTO.class);
        verify(apiMock, timeout(2000).times(1)).createApiAccessLogAsync(captor.capture());

        ApiAccessLogCreateReqDTO dto = captor.getValue();
        assertNotNull(dto);
        // 根据 DTO 的 getter 可进一步断言字段，例如：
        // assertEquals("/test", dto.getRequestUrl());
    }
}

package com.mwu.autoConfig.demo.webMvcRegistrations.admin;


import com.mwu.autoConfig.demo.webMvcRegistrations.TraceId;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class AdminController {

    // 实际访问路径会被前缀为 /api/admin（由自定义 HandlerMapping 添加）
    @GetMapping("/hello")
    public Map<String, Object> hello(@TraceId String traceId) {
        Map<String, Object> result = new HashMap<>();
        result.put("who", "admin");
        result.put("message", "hello admin");
        result.put("traceId", traceId);

        System.out.println("AdminController.hello called with traceId: " + traceId);
//        return Map.of(
//                "who", "admin",
//                "message", "hello admin",
//                "traceId", traceId
//        );
        return result;
    }

    @GetMapping("/hello2")
    public String hello2(@TraceId String traceId) {
        System.out.println("AdminController.hello2 called with traceId: " + traceId);
        return "hello2 admin, traceId: " + traceId;
    }

    @GetMapping("/throw")
    public void throwError() {
        throw new RuntimeException("admin error");
    }
}

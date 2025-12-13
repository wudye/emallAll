package com.mwu.autoConfig.demo.webMvcRegistrations.app;

import com.mwu.autoConfig.demo.webMvcRegistrations.TraceId;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class AppController {

    // 实际访问路径会被前缀为 /api/app
    @GetMapping("/hello")
    public Map<String, Object> hello(@TraceId String traceId) {
        System.out.println("AppController hello traceId: " + traceId);
        Map<String, Object> response = new HashMap<>();
        response.put("who", "app");
        response.put("message", "hello app");
        response.put("traceId", traceId);
//        return Map.of(
//                "who", "app",
//                "message", "hello app",
//                "traceId", traceId
//        );
        return response;
    }
}

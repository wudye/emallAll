package com.mwu.autoConfig.demo.webMvcRegistrations;



import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class PublicController {

    // 不在 admin/app 包下，所以不被前缀，路径为 /hello
    @GetMapping("/hello")
    public Map<String, Object> hello() {
        return Map.of("who", "public", "message", "hello public");
    }
}

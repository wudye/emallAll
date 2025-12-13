package com.mwu.one.server.controller.app;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/v1")
public class AppController {

    @GetMapping("/hello")
    public String hello() {
        return "hello from app";
    }

    @GetMapping("/users/{id}")
    public Map<String, Object> getUser(@PathVariable String id) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", id);
        m.put("role", "app-user");
        return m;
    }
}

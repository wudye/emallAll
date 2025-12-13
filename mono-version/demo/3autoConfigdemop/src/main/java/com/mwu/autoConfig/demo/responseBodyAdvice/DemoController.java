package com.mwu.autoConfig.demo.responseBodyAdvice;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

    @GetMapping("/raw")
    public String raw() {
        return "plain string";
    }

    @GetMapping("/wrapped")
    public CommonResult<String> wrapped() {
        return CommonResult.success("already wrapped");
    }
}

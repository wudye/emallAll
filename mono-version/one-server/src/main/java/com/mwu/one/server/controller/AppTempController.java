package com.mwu.one.server.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/app/temp")
public class AppTempController {

    @GetMapping
    public String getTemp() {
        return "This is a temporary response from AppTempController.";
    }
}

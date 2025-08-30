package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/")
    public String home() {
        return "Spring Boot đã chạy thành công!";
    }

    @GetMapping("/hello")
    public String hello() {
        return "Xin chào từ Spring Boot!";
    }
}
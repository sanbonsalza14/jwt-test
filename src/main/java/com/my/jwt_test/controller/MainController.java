package com.my.jwt_test.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MainController {
    @GetMapping("/")
    public String home() { return "home"; }

    // [POSTMAN] GET http://localhost:8080/api/me
    // Headers: Authorization: Bearer <accessToken>
    @GetMapping("/api/me")
    public String me(Authentication authentication) {
        return "hello " + authentication.getName();
    }
}

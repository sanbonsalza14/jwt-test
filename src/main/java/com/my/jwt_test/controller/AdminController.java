package com.my.jwt_test.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminController {

    // [POSTMAN] GET http://localhost:8080/api/admin
    // Headers: Authorization: Bearer <accessToken>
    @GetMapping("/api/admin")
    public String adminOnly() { return "ADMIN OK"; }
}

package com.rahim.resourceserver.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api")
public class ApiController {

    @GetMapping("public/hello")
    public Map<String, Object> publicEndPoint() {
        return Map.of("message", "This is public -  no token needed");
    }

    @GetMapping("user/profile")
    public Map<String, Object> userProfile(Authentication authentication) {
        return Map.of(
                "message", "User profile",
                "username", authentication.getName(),
                "authorities", authentication.getAuthorities());
    }

    @GetMapping("/admin/dashboard")
    public Map<String, String> adminDashboard(Authentication authentication) {
        return Map.of(
                "message", "Admin Dashboard",
                "user", authentication.getName());
    }

}

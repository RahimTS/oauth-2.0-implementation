package com.rahim.client.controllers;

import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class ClientController {

    private final WebClient webClient;

    public ClientController(WebClient webClient) {
        this.webClient = webClient;
    }

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/dashboard")
    @ResponseBody
    public Map<String, Object> dashboard(@AuthenticationPrincipal OAuth2User principal) {
        return Map.of(
                "user", principal.getName(),
                "attributes", principal.getAttributes());
    }

    @GetMapping("/call-api")
    @ResponseBody
    public String callProtectedApi() {
        return webClient.get()
                .uri("/api/user/profile")
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

}

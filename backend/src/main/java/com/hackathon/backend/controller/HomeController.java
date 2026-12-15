package com.hackathon.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/home")
public class HomeController {

    @GetMapping
    public Map<String, Object> getHome() {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("appName", "SMART AI HACKATHON");
        response.put("title", "HACKATHON 2026");
        response.put("tagline", "Innovate • Build • Compete");
        response.put("status", "ONLINE");

        return response;
    }

    @GetMapping("/status")
    public Map<String, String> getStatus() {

        Map<String, String> response = new LinkedHashMap<>();

        response.put("status", "ONLINE");
        response.put(
                "message",
                "Smart AI Hackathon backend is running"
        );

        return response;
    }
}
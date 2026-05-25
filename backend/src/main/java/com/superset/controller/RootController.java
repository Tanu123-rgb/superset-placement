package com.superset.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class RootController {

    @GetMapping("/")
    public ResponseEntity<?> root() {
        return ResponseEntity.ok(Map.of(
            "status", "✅ Superset Placement Portal API is running!",
            "version", "1.0.0",
            "endpoints", Map.of(
                "auth", "/api/auth/login  |  /api/auth/register",
                "students", "/api/students/{id}",
                "companies", "/api/companies",
                "eligibility", "/api/companies/eligible/{studentId}",
                "chat", "/api/chat/{studentId}",
                "h2-console", "/h2-console"
            )
        ));
    }
}

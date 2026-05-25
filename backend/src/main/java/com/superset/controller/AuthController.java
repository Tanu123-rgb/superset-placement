package com.superset.controller;

import com.superset.model.Student;
import com.superset.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private StudentRepository studentRepository;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Student student) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already registered"));
        }
        if (student.getSkills() == null) student.setSkills(new ArrayList<>());
        if (student.getProjects() == null) student.setProjects(new ArrayList<>());
        if (student.getBacklogs() == null) student.setBacklogs(0);
        Student saved = studentRepository.save(student);
        saved.setPassword(null); // don't return password
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> creds) {
        String email = creds.get("email");
        String password = creds.get("password");
        Optional<Student> studentOpt = studentRepository.findByEmail(email);
        if (studentOpt.isEmpty() || !studentOpt.get().getPassword().equals(password)) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid email or password"));
        }
        Student s = studentOpt.get();
        s.setPassword(null);
        return ResponseEntity.ok(s);
    }
}

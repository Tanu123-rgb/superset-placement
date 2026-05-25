package com.superset.controller;

import com.superset.model.Student;
import com.superset.repository.StudentRepository;
import com.superset.service.ResumeParserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ResumeParserService resumeParserService;

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudent(@PathVariable Long id) {
        return studentRepository.findById(id)
            .map(s -> { s.setPassword(null); return ResponseEntity.ok(s); })
            .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student updated) {
        return studentRepository.findById(id).map(student -> {
            if (updated.getName() != null) student.setName(updated.getName());
            if (updated.getPhone() != null) student.setPhone(updated.getPhone());
            if (updated.getBranch() != null) student.setBranch(updated.getBranch());
            if (updated.getCgpa() != null) student.setCgpa(updated.getCgpa());
            if (updated.getGraduationYear() != null) student.setGraduationYear(updated.getGraduationYear());
            if (updated.getSkills() != null) student.setSkills(updated.getSkills());
            if (updated.getProjects() != null) student.setProjects(updated.getProjects());
            if (updated.getLinkedinUrl() != null) student.setLinkedinUrl(updated.getLinkedinUrl());
            if (updated.getGithubUrl() != null) student.setGithubUrl(updated.getGithubUrl());
            if (updated.getBacklogs() != null) student.setBacklogs(updated.getBacklogs());
            if (updated.getCollege() != null) student.setCollege(updated.getCollege());
            Student saved = studentRepository.save(student);
            saved.setPassword(null);
            return ResponseEntity.ok(saved);
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/resume")
    public ResponseEntity<?> uploadResume(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String resumeText = body.get("resumeText");
        return studentRepository.findById(id).map(student -> {
            student.setResumeText(resumeText);
            // Auto-extract skills from resume
            List<String> extractedSkills = resumeParserService.extractSkills(resumeText);
            // Merge with existing skills
            Set<String> allSkills = new LinkedHashSet<>();
            if (student.getSkills() != null) allSkills.addAll(student.getSkills());
            allSkills.addAll(extractedSkills);
            student.setSkills(new ArrayList<>(allSkills));
            // Try to extract CGPA if not set
            if (student.getCgpa() == null) {
                Double cgpa = resumeParserService.extractCgpa(resumeText);
                if (cgpa != null) student.setCgpa(cgpa);
            }
            studentRepository.save(student);
            List<String> suggestions = resumeParserService.generateSuggestions(resumeText, student.getSkills());
            return ResponseEntity.ok(Map.of(
                "extractedSkills", extractedSkills,
                "suggestions", suggestions,
                "totalSkills", student.getSkills().size()
            ));
        }).orElse(ResponseEntity.notFound().build());
    }
}

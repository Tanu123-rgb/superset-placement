package com.superset.controller;

import com.superset.model.Company;
import com.superset.model.Student;
import com.superset.repository.CompanyRepository;
import com.superset.repository.StudentRepository;
import com.superset.service.EligibilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/companies")
@CrossOrigin(origins = "*")
public class CompanyController {

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private EligibilityService eligibilityService;

    @GetMapping
    public List<Company> getAllCompanies() {
        return companyRepository.findByActiveTrue();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Company> getCompany(@PathVariable Long id) {
        return companyRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Company createCompany(@RequestBody Company company) {
        return companyRepository.save(company);
    }

    @GetMapping("/eligible/{studentId}")
    public ResponseEntity<?> getEligibleCompanies(@PathVariable Long studentId) {
        Optional<Student> studentOpt = studentRepository.findById(studentId);
        if (studentOpt.isEmpty()) return ResponseEntity.notFound().build();

        Student student = studentOpt.get();
        List<Company> companies = companyRepository.findByActiveTrue();

        List<Map<String, Object>> result = companies.stream().map(company -> {
            EligibilityService.EligibilityResult er = eligibilityService.checkEligibility(student, company);
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("company", company);
            entry.put("eligible", er.eligible());
            entry.put("missingSkills", er.missingSkills());
            entry.put("reasons", er.reasons());
            entry.put("matchScore", er.matchScore());
            return entry;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }
}

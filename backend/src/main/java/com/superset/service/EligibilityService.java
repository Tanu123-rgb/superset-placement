package com.superset.service;

import com.superset.model.Company;
import com.superset.model.Student;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EligibilityService {

    public record EligibilityResult(boolean eligible, List<String> missingSkills, List<String> reasons, int matchScore) {}

    public EligibilityResult checkEligibility(Student student, Company company) {
        List<String> reasons = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();
        int score = 0;
        int maxScore = 100;

        // CGPA check
        if (company.getMinCgpa() != null && student.getCgpa() != null) {
            if (student.getCgpa() < company.getMinCgpa()) {
                reasons.add(String.format("CGPA %.1f is below required %.1f", student.getCgpa(), company.getMinCgpa()));
            } else {
                score += 20;
            }
        }

        // Backlog check
        if (company.getMaxBacklogs() != null && student.getBacklogs() != null) {
            if (student.getBacklogs() > company.getMaxBacklogs()) {
                reasons.add(String.format("You have %d backlogs, company allows max %d", student.getBacklogs(), company.getMaxBacklogs()));
            } else {
                score += 10;
            }
        }

        // Branch check
        if (company.getEligibleBranches() != null && !company.getEligibleBranches().isEmpty()) {
            List<String> lowerBranches = company.getEligibleBranches().stream()
                .map(String::toLowerCase).collect(Collectors.toList());
            if (student.getBranch() != null && !lowerBranches.contains(student.getBranch().toLowerCase())) {
                reasons.add("Your branch (" + student.getBranch() + ") is not eligible for this drive.");
            } else {
                score += 10;
            }
        }

        // Skills check
        if (company.getRequiredSkills() != null && !company.getRequiredSkills().isEmpty()) {
            List<String> studentSkillsLower = student.getSkills() == null ? List.of() :
                student.getSkills().stream().map(String::toLowerCase).collect(Collectors.toList());

            int matchedSkills = 0;
            for (String reqSkill : company.getRequiredSkills()) {
                if (studentSkillsLower.contains(reqSkill.toLowerCase())) {
                    matchedSkills++;
                } else {
                    missingSkills.add(reqSkill);
                }
            }
            int skillScore = (int) ((double) matchedSkills / company.getRequiredSkills().size() * 60);
            score += skillScore;

            if (matchedSkills < company.getRequiredSkills().size() / 2) {
                reasons.add("You match only " + matchedSkills + " of " + company.getRequiredSkills().size() + " required skills.");
            }
        } else {
            score += 60;
        }

        boolean eligible = reasons.isEmpty();
        return new EligibilityResult(eligible, missingSkills, reasons, Math.min(score, 100));
    }

    public List<Company> getEligibleCompanies(Student student, List<Company> companies) {
        return companies.stream()
            .filter(c -> checkEligibility(student, c).eligible())
            .collect(Collectors.toList());
    }
}

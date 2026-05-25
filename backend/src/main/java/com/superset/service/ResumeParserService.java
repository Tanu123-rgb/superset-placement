package com.superset.service;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.*;

@Service
public class ResumeParserService {

    private static final List<String> ALL_SKILLS = Arrays.asList(
        "Java", "Python", "JavaScript", "TypeScript", "C", "C++", "Go", "Rust", "Kotlin", "Swift",
        "Spring Boot", "Spring MVC", "Hibernate", "JPA", "Django", "Flask", "FastAPI", "Node.js",
        "React", "Angular", "Vue.js", "Next.js", "Redux", "HTML", "CSS", "Tailwind CSS", "Bootstrap",
        "MySQL", "PostgreSQL", "MongoDB", "Redis", "Elasticsearch", "Cassandra", "Oracle", "SQLite",
        "AWS", "Azure", "GCP", "Docker", "Kubernetes", "Jenkins", "GitHub Actions", "Terraform",
        "Machine Learning", "Deep Learning", "TensorFlow", "PyTorch", "Scikit-learn", "NLP",
        "Data Structures", "Algorithms", "System Design", "Microservices", "REST API", "GraphQL",
        "Git", "Linux", "Bash", "DevOps", "CI/CD", "Agile", "Scrum",
        "Android", "iOS", "React Native", "Flutter",
        "Pandas", "NumPy", "Matplotlib", "Spark", "Hadoop", "Kafka",
        "Computer Networks", "Operating Systems", "DBMS", "OOP"
    );

    public List<String> extractSkills(String resumeText) {
        List<String> found = new ArrayList<>();
        String lower = resumeText.toLowerCase();
        for (String skill : ALL_SKILLS) {
            if (lower.contains(skill.toLowerCase())) {
                found.add(skill);
            }
        }
        return found;
    }

    public Double extractCgpa(String resumeText) {
        Pattern pattern = Pattern.compile("(?i)(?:cgpa|gpa|cpi)[:\\s]*([0-9]\\.[0-9]{1,2})");
        Matcher matcher = pattern.matcher(resumeText);
        if (matcher.find()) {
            try {
                return Double.parseDouble(matcher.group(1));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    public Map<String, String> parseSections(String resumeText) {
        Map<String, String> sections = new LinkedHashMap<>();
        boolean hasObjective = resumeText.toLowerCase().contains("objective") || resumeText.toLowerCase().contains("summary");
        boolean hasExperience = resumeText.toLowerCase().contains("experience") || resumeText.toLowerCase().contains("internship");
        boolean hasProjects = resumeText.toLowerCase().contains("project");
        boolean hasEducation = resumeText.toLowerCase().contains("education") || resumeText.toLowerCase().contains("university") || resumeText.toLowerCase().contains("college");
        boolean hasAchievements = resumeText.toLowerCase().contains("achievement") || resumeText.toLowerCase().contains("award") || resumeText.toLowerCase().contains("certification");

        sections.put("hasObjective", String.valueOf(hasObjective));
        sections.put("hasExperience", String.valueOf(hasExperience));
        sections.put("hasProjects", String.valueOf(hasProjects));
        sections.put("hasEducation", String.valueOf(hasEducation));
        sections.put("hasAchievements", String.valueOf(hasAchievements));
        return sections;
    }

    public List<String> generateSuggestions(String resumeText, List<String> studentSkills) {
        List<String> suggestions = new ArrayList<>();
        Map<String, String> sections = parseSections(resumeText);

        if (!Boolean.parseBoolean(sections.get("hasObjective"))) {
            suggestions.add("Add a professional summary or objective statement at the top of your resume.");
        }
        if (!Boolean.parseBoolean(sections.get("hasExperience"))) {
            suggestions.add("Add internship or work experience. Even short-term internships significantly boost your profile.");
        }
        if (!Boolean.parseBoolean(sections.get("hasProjects"))) {
            suggestions.add("Add at least 2-3 projects with GitHub links, tech stack used, and impact metrics.");
        }
        if (!Boolean.parseBoolean(sections.get("hasAchievements"))) {
            suggestions.add("Add certifications, hackathon wins, or competitive programming achievements.");
        }
        if (resumeText.length() < 500) {
            suggestions.add("Your resume seems too short. Add more detail to projects and experiences.");
        }
        if (!resumeText.toLowerCase().contains("github")) {
            suggestions.add("Add your GitHub profile link — recruiters check it frequently.");
        }
        if (!resumeText.toLowerCase().contains("linkedin")) {
            suggestions.add("Include your LinkedIn profile URL for better visibility.");
        }
        if (studentSkills.size() < 5) {
            suggestions.add("List more technical skills. Aim for at least 8-10 relevant technologies.");
        }
        if (!resumeText.matches(".*\\d+%.*") && !resumeText.matches(".*\\d+ users.*") && !resumeText.matches(".*\\d+ hours.*")) {
            suggestions.add("Quantify your achievements — use numbers and metrics (e.g., 'Reduced latency by 30%', 'Served 1000+ users').");
        }
        if (resumeText.split("\\s+").length > 800) {
            suggestions.add("Your resume may be too lengthy. Keep it to 1 page for freshers.");
        }

        suggestions.add("Use action verbs like 'Built', 'Designed', 'Optimized', 'Led' to start bullet points.");
        suggestions.add("Tailor your resume keywords to match job descriptions you're applying for.");

        return suggestions;
    }
}

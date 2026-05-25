package com.superset.service;

import com.superset.model.Company;
import com.superset.model.Student;
import com.superset.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChatbotService {

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private EligibilityService eligibilityService;

    @Autowired
    private ResumeParserService resumeParserService;

    private static final Map<String, String[]> SKILL_ROADMAPS = new HashMap<>();

    static {
        SKILL_ROADMAPS.put("react", new String[]{
            "1. Master HTML, CSS, JavaScript fundamentals",
            "2. Learn ES6+ features (arrow functions, destructuring, modules)",
            "3. Understand React basics — components, props, state, lifecycle",
            "4. Study React Hooks — useState, useEffect, useContext, useMemo",
            "5. Learn state management — Redux or Zustand",
            "6. Build 3 projects: Todo app → E-commerce clone → Real-time chat",
            "7. Learn React Router for navigation",
            "8. Explore Next.js for SSR/SSG"
        });
        SKILL_ROADMAPS.put("spring boot", new String[]{
            "1. Solid Java OOP + Java 8+ features (Streams, Lambdas)",
            "2. Maven/Gradle build tools",
            "3. Spring Core — DI, IoC, Beans",
            "4. Spring MVC — REST APIs, Controllers",
            "5. Spring Data JPA + Hibernate + MySQL",
            "6. Spring Security — JWT authentication",
            "7. Build: Student Portal → Blog API → E-commerce Backend",
            "8. Learn Docker containerization",
            "9. Explore Microservices architecture"
        });
        SKILL_ROADMAPS.put("machine learning", new String[]{
            "1. Python proficiency (NumPy, Pandas, Matplotlib)",
            "2. Statistics & Linear Algebra fundamentals",
            "3. Scikit-learn — regression, classification, clustering",
            "4. Data preprocessing and feature engineering",
            "5. Deep Learning — Neural networks with TensorFlow/PyTorch",
            "6. Work on Kaggle datasets to build portfolio",
            "7. Learn model deployment with Flask/FastAPI",
            "8. Explore NLP — BERT, GPT, transformers"
        });
        SKILL_ROADMAPS.put("dsa", new String[]{
            "1. Arrays, Strings, Linked Lists",
            "2. Stacks, Queues, Trees, Graphs",
            "3. Sorting & Searching algorithms",
            "4. Dynamic Programming (most important for interviews)",
            "5. Practice 150+ LeetCode problems",
            "6. Target: Easy 60 + Medium 80 + Hard 20 problems",
            "7. Participate in Codeforces/CodeChef contests"
        });
        SKILL_ROADMAPS.put("system design", new String[]{
            "1. Computer Networking basics (HTTP, TCP/IP, DNS)",
            "2. Database Design — SQL vs NoSQL, indexing, sharding",
            "3. Caching — Redis, CDN",
            "4. Load balancing and horizontal scaling",
            "5. Microservices vs Monolith",
            "6. Message queues — Kafka, RabbitMQ",
            "7. Study real designs: URL Shortener, Twitter, Netflix",
            "8. Read: Designing Data-Intensive Applications (Kleppmann)"
        });
    }

    public String generateResponse(Student student, String userMessage) {
        String msg = userMessage.toLowerCase().trim();

        // Greeting
        if (msg.contains("hello") || msg.contains("hi") || msg.contains("hey") || msg.equals("start")) {
            return String.format(
                "👋 Hey %s! I'm SuperBot, your personal placement advisor.\n\n" +
                "I can help you with:\n" +
                "• 📊 **Check your eligibility** for companies\n" +
                "• 🎯 **Find skill gaps** you need to fill\n" +
                "• 🗺️ **Get learning roadmaps** for specific skills\n" +
                "• 💡 **Resume tips** to improve your profile\n" +
                "• 🏢 **Company info** and upcoming drives\n\n" +
                "What would you like to explore today?",
                student.getName() != null ? student.getName().split(" ")[0] : "there"
            );
        }

        // Eligible companies
        if (msg.contains("eligible") || msg.contains("which companies") || msg.contains("can i apply") || msg.contains("qualifying")) {
            List<Company> allCompanies = companyRepository.findByActiveTrue();
            List<Company> eligible = eligibilityService.getEligibleCompanies(student, allCompanies);

            if (eligible.isEmpty()) {
                return "😕 Currently, your profile doesn't fully match any active company requirements.\n\n" +
                       "Here's what you can do:\n" +
                       "• Improve your CGPA if possible\n" +
                       "• Build more skills — type 'skill gaps' to see what you need\n" +
                       "• Clear any active backlogs\n\n" +
                       "Don't lose hope — new companies are added regularly! 💪";
            }

            StringBuilder sb = new StringBuilder();
            sb.append(String.format("🎉 Great news! You're eligible for **%d companies**:\n\n", eligible.size()));
            for (Company c : eligible) {
                sb.append(String.format("✅ **%s** — %s | %s LPA\n", c.getName(), c.getRole(), c.getPackage_lpa()));
            }
            sb.append("\nType a company name to know more, or 'skill gaps' to see what to improve!");
            return sb.toString();
        }

        // Skill gaps
        if (msg.contains("skill gap") || msg.contains("what skills") || msg.contains("missing") || msg.contains("lack")) {
            return getSkillGapAnalysis(student);
        }

        // Resume tips
        if (msg.contains("resume") || msg.contains("cv")) {
            if (student.getResumeText() == null || student.getResumeText().isEmpty()) {
                return "📄 You haven't uploaded your resume yet!\n\nGo to **My Profile → Upload Resume** and I'll analyze it and give you personalized suggestions. 🚀";
            }
            List<String> suggestions = resumeParserService.generateSuggestions(student.getResumeText(), student.getSkills());
            StringBuilder sb = new StringBuilder("📄 Here are my resume improvement suggestions:\n\n");
            for (int i = 0; i < suggestions.size(); i++) {
                sb.append(String.format("%d. %s\n", i + 1, suggestions.get(i)));
            }
            return sb.toString();
        }

        // Roadmap requests
        for (String skill : SKILL_ROADMAPS.keySet()) {
            if (msg.contains(skill)) {
                return getRoadmap(skill);
            }
        }

        if (msg.contains("roadmap") || msg.contains("how to learn") || msg.contains("prepare")) {
            return "🗺️ I can give you learning roadmaps for:\n\n" +
                   "• **React** — Frontend development\n" +
                   "• **Spring Boot** — Backend Java development\n" +
                   "• **Machine Learning** — AI/ML\n" +
                   "• **DSA** — Data Structures & Algorithms (crucial for interviews!)\n" +
                   "• **System Design** — Senior-level interviews\n\n" +
                   "Just type the skill name and I'll guide you! 🎯";
        }

        // CGPA related
        if (msg.contains("cgpa") || msg.contains("percentage") || msg.contains("marks")) {
            double cgpa = student.getCgpa() != null ? student.getCgpa() : 0;
            if (cgpa >= 8.0) {
                return String.format("📊 Your CGPA is **%.1f** — Excellent! You're eligible for almost all companies including top product-based MNCs. Keep it up! 🌟", cgpa);
            } else if (cgpa >= 7.0) {
                return String.format("📊 Your CGPA is **%.1f** — Good. You're eligible for most companies. Focus on skills to compensate and stand out.", cgpa);
            } else {
                return String.format("📊 Your CGPA is **%.1f** — Some companies may not shortlist you based on this. Focus on building a strong project portfolio, DSA skills, and internship experience to compensate. Many companies care more about skills than CGPA!", cgpa);
            }
        }

        // Interview prep
        if (msg.contains("interview") || msg.contains("prepare") || msg.contains("crack")) {
            return "🎯 **Interview Preparation Guide:**\n\n" +
                   "**Phase 1 — Technical (2-3 months):**\n" +
                   "• Solve 150+ LeetCode problems (Easy→Medium→Hard)\n" +
                   "• Revise core CS subjects: OS, DBMS, Networks, OOP\n" +
                   "• Build 2-3 solid projects you can talk about deeply\n\n" +
                   "**Phase 2 — Company Specific (1 month):**\n" +
                   "• Research company culture and tech stack\n" +
                   "• Study system design for product companies\n" +
                   "• Prepare behavioral questions (STAR format)\n\n" +
                   "**Phase 3 — Final Week:**\n" +
                   "• Mock interviews on Pramp or Interviewing.io\n" +
                   "• Review your projects thoroughly\n" +
                   "• Prepare smart questions to ask the interviewer\n\n" +
                   "Want a roadmap for any specific skill? Just ask! 💪";
        }

        // Internship advice
        if (msg.contains("internship") || msg.contains("experience")) {
            return "💼 **Getting Internships as a Student:**\n\n" +
                   "**Platforms to apply:**\n" +
                   "• Internshala — Best for Indian students\n" +
                   "• LinkedIn — Direct company applications\n" +
                   "• GitHub — Contribute to open source\n" +
                   "• AngelList — Startups\n\n" +
                   "**Strategy:**\n" +
                   "1. Build 1-2 projects first to have something to show\n" +
                   "2. Connect with seniors on LinkedIn who are now working\n" +
                   "3. Participate in hackathons — many lead to PPOs\n" +
                   "4. Cold email engineers at companies you love\n\n" +
                   "Even a 1-month internship changes your resume drastically! 🚀";
        }

        // Default response
        return "🤔 I'm not sure about that specific query, but I'm here to help with:\n\n" +
               "• Type **'eligible'** → See companies you can apply to\n" +
               "• Type **'skill gaps'** → Know what skills to build\n" +
               "• Type **'resume'** → Get resume improvement tips\n" +
               "• Type **'roadmap'** → Get learning paths for skills\n" +
               "• Type **'interview'** → Interview preparation guide\n" +
               "• Type **'internship'** → How to get internships\n\n" +
               "What would you like help with? 😊";
    }

    private String getSkillGapAnalysis(Student student) {
        List<Company> allCompanies = companyRepository.findByActiveTrue();
        Map<String, Integer> skillDemand = new LinkedHashMap<>();

        for (Company company : allCompanies) {
            EligibilityService.EligibilityResult result = eligibilityService.checkEligibility(student, company);
            for (String skill : result.missingSkills()) {
                skillDemand.merge(skill, 1, Integer::sum);
            }
        }

        if (skillDemand.isEmpty()) {
            return "🎉 Amazing! Your skills match all the active companies. Keep learning to stay ahead and explore advanced topics like System Design and Cloud!";
        }

        List<Map.Entry<String, Integer>> sorted = skillDemand.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(8)
            .collect(Collectors.toList());

        StringBuilder sb = new StringBuilder();
        sb.append("🎯 **Your Top Skill Gaps** (based on active company requirements):\n\n");

        int rank = 1;
        for (Map.Entry<String, Integer> entry : sorted) {
            String priority = entry.getValue() >= 3 ? "🔴 High Priority" : entry.getValue() >= 2 ? "🟡 Medium" : "🟢 Good to have";
            sb.append(String.format("%d. **%s** — needed by %d companies | %s\n",
                rank++, entry.getKey(), entry.getValue(), priority));
        }

        sb.append("\n💡 **My recommendation:** Start with the 🔴 High Priority skills first — they'll unlock the most opportunities.\n");
        sb.append("\nType the skill name (e.g., 'React', 'Spring Boot', 'DSA') to get a detailed learning roadmap!");

        return sb.toString();
    }

    private String getRoadmap(String skill) {
        String[] steps = SKILL_ROADMAPS.get(skill.toLowerCase());
        if (steps == null) return "I don't have a roadmap for that skill yet. Try: React, Spring Boot, Machine Learning, DSA, or System Design.";

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("🗺️ **Learning Roadmap: %s**\n\n", capitalize(skill)));
        for (String step : steps) {
            sb.append(step).append("\n");
        }
        sb.append("\n⏱️ Estimated time: 2-4 months with consistent daily practice (2-3 hrs/day)\n");
        sb.append("📚 Resources: YouTube (free) → Build Projects → Deploy → Add to Resume\n");
        sb.append("\nNeed guidance on anything specific? Just ask! 🚀");
        return sb.toString();
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}

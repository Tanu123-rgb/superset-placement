package com.superset.config;

import com.superset.model.Company;
import com.superset.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CompanyRepository companyRepository;

    @Override
    public void run(String... args) {
        if (companyRepository.count() > 0) return;

        List<Company> companies = Arrays.asList(
            createCompany("Google", "Software Engineer", "45 LPA", 8.0, 0,
                Arrays.asList("Data Structures", "Algorithms", "System Design", "Java", "Python"),
                Arrays.asList("CSE", "IT", "ECE"), "PRODUCT",
                "Build scalable systems at Google. Work on Search, Maps, or Android.",
                "Bangalore", "Jan 15, 2026", 5),

            createCompany("Microsoft", "SDE I", "40 LPA", 7.5, 0,
                Arrays.asList("Data Structures", "Algorithms", "Java", "C++", "System Design"),
                Arrays.asList("CSE", "IT", "ECE", "EEE"), "PRODUCT",
                "Join Microsoft's engineering teams working on Azure, Office 365, or Teams.",
                "Hyderabad", "Jan 20, 2026", 8),

            createCompany("Amazon", "SDE I", "38 LPA", 7.0, 0,
                Arrays.asList("Data Structures", "Algorithms", "Java", "Python", "AWS"),
                Arrays.asList("CSE", "IT", "ECE"), "PRODUCT",
                "Work on Amazon's world-class infrastructure, retail, or AWS services.",
                "Bangalore", "Feb 5, 2026", 12),

            createCompany("Flipkart", "SDE I", "32 LPA", 7.0, 0,
                Arrays.asList("Data Structures", "Algorithms", "Java", "Spring Boot", "MySQL"),
                Arrays.asList("CSE", "IT"), "PRODUCT",
                "Build India's largest e-commerce platform. Work on payments, search, or logistics.",
                "Bangalore", "Feb 10, 2026", 6),

            createCompany("Infosys", "Systems Engineer", "6.5 LPA", 6.0, 2,
                Arrays.asList("Java", "Python", "MySQL", "HTML", "CSS"),
                Arrays.asList("CSE", "IT", "ECE", "EEE", "Mechanical", "Civil"), "SERVICE",
                "Work on large-scale enterprise digital transformation projects globally.",
                "Pune, Chennai, Bangalore", "Feb 28, 2026", 500),

            createCompany("TCS", "Systems Engineer", "7 LPA", 6.0, 2,
                Arrays.asList("Java", "Python", "SQL", "HTML"),
                Arrays.asList("CSE", "IT", "ECE", "EEE", "Mechanical", "Civil"), "SERVICE",
                "India's largest IT company. Training provided, work on global client projects.",
                "Pan India", "Mar 5, 2026", 1000),

            createCompany("Razorpay", "SDE I", "28 LPA", 7.5, 0,
                Arrays.asList("JavaScript", "Node.js", "React", "MySQL", "Redis", "REST API"),
                Arrays.asList("CSE", "IT"), "STARTUP",
                "Work on India's leading payments gateway. High ownership, fast growth.",
                "Bangalore", "Jan 25, 2026", 4),

            createCompany("Zomato", "Software Engineer", "26 LPA", 7.0, 0,
                Arrays.asList("Python", "Django", "React", "MySQL", "Redis", "Kafka"),
                Arrays.asList("CSE", "IT", "ECE"), "STARTUP",
                "Power India's food delivery experience. Fast-paced, high impact engineering.",
                "Gurugram", "Feb 15, 2026", 6),

            createCompany("Wipro", "Project Engineer", "6.5 LPA", 6.0, 2,
                Arrays.asList("Java", "Python", "SQL", "HTML", "CSS"),
                Arrays.asList("CSE", "IT", "ECE", "EEE", "Mechanical"), "SERVICE",
                "Global IT services with projects across finance, healthcare, and retail sectors.",
                "Pan India", "Mar 10, 2026", 300),

            createCompany("Meesho", "SDE I", "22 LPA", 7.0, 0,
                Arrays.asList("Java", "Spring Boot", "React", "MySQL", "AWS"),
                Arrays.asList("CSE", "IT"), "STARTUP",
                "Build the future of social commerce in India. Very high ownership for engineers.",
                "Bangalore", "Feb 20, 2026", 8),

            createCompany("Accenture", "Associate Software Engineer", "8 LPA", 6.0, 2,
                Arrays.asList("Java", "Python", "SQL", "HTML"),
                Arrays.asList("CSE", "IT", "ECE", "EEE", "Mechanical", "Civil"), "SERVICE",
                "Work with Fortune 500 clients on cutting-edge digital transformation projects.",
                "Pan India", "Mar 15, 2026", 400),

            createCompany("Juspay", "Software Development Engineer", "24 LPA", 7.5, 0,
                Arrays.asList("Algorithms", "Data Structures", "Haskell", "Java", "System Design"),
                Arrays.asList("CSE", "IT"), "STARTUP",
                "Power payments for Swiggy, Amazon, Uber. Deep-tech fintech startup.",
                "Bangalore", "Jan 30, 2026", 3)
        );

        companyRepository.saveAll(companies);
        System.out.println("✅ Seeded " + companies.size() + " companies!");
    }

    private Company createCompany(String name, String role, String pkg, double minCgpa, int maxBacklogs,
                                   List<String> skills, List<String> branches, String category,
                                   String desc, String location, String driveDate, int openings) {
        Company c = new Company();
        c.setName(name);
        c.setRole(role);
        c.setPackage_lpa(pkg);
        c.setMinCgpa(minCgpa);
        c.setMaxBacklogs(maxBacklogs);
        c.setRequiredSkills(skills);
        c.setEligibleBranches(branches);
        c.setCategory(category);
        c.setDescription(desc);
        c.setLocation(location);
        c.setDriveDate(driveDate);
        c.setOpenings(openings);
        c.setActive(true);
        return c;
    }
}

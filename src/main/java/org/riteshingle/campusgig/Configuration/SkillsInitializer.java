package org.riteshingle.campusgig.Configuration;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.riteshingle.campusgig.Enum.SkillStatus;
import org.riteshingle.campusgig.Model.Skills;
import org.riteshingle.campusgig.Repository.SkillsRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SkillsInitializer implements CommandLineRunner {
    private final SkillsRepository skillsRepository;

    @Override
    public void run(String @NonNull ... args) {

        List<String> predefinedSkills = List.of(
                "Java",
                "Spring Boot",
                "Spring Security",
                "Hibernate",
                "MySQL",
                "PostgreSQL",
                "MongoDB",
                "Redis",
                "Docker",
                "Kubernetes",
                "HTML",
                "CSS",
                "JavaScript",
                "React",
                "Angular",
                "Node.js",
                "Python",
                "C",
                "C++",
                "Git",
                "GitHub",
                "REST API",
                "Microservices",
                "AWS"
        );

        for (String skill : predefinedSkills) {

            if (!skillsRepository.existsBySkill(skill)) {

                Skills newSkill = Skills.builder()
                        .skill(skill)
                        .skillStatus(SkillStatus.APPROVED)
                        .build();

                skillsRepository.save(newSkill);
            }
        }
    }
}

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

                // DEVELOPMENT
                "FRONTEND-DEVELOPMENT",
                "BACKEND-DEVELOPMENT",
                "FULL-STACK-DEVELOPMENT",
                "WEB-DEVELOPMENT",
                "MOBILE-APP-DEVELOPMENT",
                "ANDROID-DEVELOPMENT",
                "IOS-DEVELOPMENT",
                "SOFTWARE-DEVELOPMENT",
                "API-DEVELOPMENT",
                "MICROSERVICES-DEVELOPMENT",

                // PROGRAMMING LANGUAGES
                "JAVA",
                "PYTHON",
                "JAVASCRIPT",
                "TYPESCRIPT",
                "C",
                "CPP",
                "CSHARP",
                "PHP",
                "GO",
                "KOTLIN",
                "SWIFT",

                // JAVA TECHNOLOGIES
                "SPRING-BOOT",
                "SPRING-SECURITY",
                "HIBERNATE",
                "SPRING-DATA-JPA",
                "MICROSERVICES",
                "REST-API",
                "GRAPHQL",
                "WEBSOCKET",
                "JWT",
                "OAUTH2",

                // FRONTEND TECHNOLOGIES
                "HTML",
                "CSS",
                "REACT",
                "NEXT-JS",
                "ANGULAR",
                "VUE-JS",
                "TAILWIND-CSS",
                "BOOTSTRAP",
                "REDUX",

                // DATABASE
                "MYSQL",
                "POSTGRESQL",
                "MONGODB",
                "ORACLE-DATABASE",
                "SQL-SERVER",
                "REDIS",
                "ELASTICSEARCH",
                "DATABASE-DESIGN",
                "SQL",

                // DEVOPS AND CLOUD
                "DOCKER",
                "KUBERNETES",
                "JENKINS",
                "AWS",
                "AZURE",
                "GOOGLE-CLOUD",
                "LINUX",
                "GIT",
                "GITHUB",
                "GITLAB",
                "CI-CD",
                "TERRAFORM",

                // DESIGN
                "UI-DESIGN",
                "UX-DESIGN",
                "UI-UX-DESIGN",
                "GRAPHIC-DESIGN",
                "LOGO-DESIGN",
                "WEB-DESIGN",
                "FIGMA",
                "ADOBE-PHOTOSHOP",
                "ADOBE-ILLUSTRATOR",
                "CANVA",

                // VIDEO AND AUDIO
                "VIDEO-EDITING",
                "MOTION-GRAPHICS",
                "VIDEO-PRODUCTION",
                "VIDEO-ANIMATION",
                "2D-ANIMATION",
                "3D-ANIMATION",
                "AFTER-EFFECTS",
                "PREMIERE-PRO",
                "DAVINCI-RESOLVE",
                "AUDIO-EDITING",
                "PODCAST-EDITING",

                // DIGITAL MARKETING
                "DIGITAL-MARKETING",
                "SEO",
                "SOCIAL-MEDIA-MARKETING",
                "CONTENT-MARKETING",
                "EMAIL-MARKETING",
                "GOOGLE-ADS",
                "FACEBOOK-ADS",
                "COPYWRITING",
                "CONTENT-WRITING",

                // AI AND DATA
                "ARTIFICIAL-INTELLIGENCE",
                "MACHINE-LEARNING",
                "DEEP-LEARNING",
                "GENERATIVE-AI",
                "PROMPT-ENGINEERING",
                "DATA-SCIENCE",
                "DATA-ANALYSIS",
                "POWER-BI",
                "TABLEAU",

                // TESTING
                "SOFTWARE-TESTING",
                "MANUAL-TESTING",
                "AUTOMATION-TESTING",
                "SELENIUM",
                "JUNIT",
                "MOCKITO",
                "POSTMAN",

                // OTHER SKILLS
                "CONTENT-CREATION",
                "TECHNICAL-WRITING",
                "BLOG-WRITING",
                "TRANSLATION",
                "DATA-ENTRY",
                "VIRTUAL-ASSISTANT",
                "WORDPRESS-DEVELOPMENT",
                "E-COMMERCE-DEVELOPMENT",
                "GAME-DEVELOPMENT",
                "BLOCKCHAIN-DEVELOPMENT"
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

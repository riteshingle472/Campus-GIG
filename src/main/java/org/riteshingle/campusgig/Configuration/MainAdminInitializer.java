package org.riteshingle.campusgig.Configuration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.riteshingle.campusgig.Enum.AdminAccessStatus;
import org.riteshingle.campusgig.Enum.AdminStatus;
import org.riteshingle.campusgig.Enum.Roles;
import org.riteshingle.campusgig.Model.Admin;
import org.riteshingle.campusgig.Repository.AdminRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class MainAdminInitializer {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${main.admin.email}")
    private String email;

    @Value("${main.admin.password}")
    private String password;

    @Value("${main.admin.name}")
    private String fullName;

    @Value("${main.admin.contact}")
    private String contactNo;

    @Bean
    public CommandLineRunner createMainAdmin() {
        return args -> {

            if (adminRepository.findByEmail(email).isPresent()) {
                return;
            }

            Admin admin = Admin.builder()
                    .email(email)
                    .password(passwordEncoder.encode(password))
                    .fullName(fullName)
                    .contactNo(contactNo)
                    .roles(Set.of(Roles.ADMIN))
                    .adminAccessStatus(AdminAccessStatus.ALLOWED)
                    .adminStatus(AdminStatus.ACTIVE)
                    .build();

            adminRepository.save(admin);

            log.info("Main Admin created successfully!");
        };
    }
}

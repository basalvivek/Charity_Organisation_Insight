package com.temple.trust.config;

import com.temple.trust.entity.Organisation;
import com.temple.trust.entity.Role;
import com.temple.trust.entity.User;
import com.temple.trust.repository.OrganisationRepository;
import com.temple.trust.repository.RoleRepository;
import com.temple.trust.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final OrganisationRepository orgRepository;
    private final PasswordEncoder passwordEncoder;

    private static final List<String> ROLE_NAMES =
        List.of("ADMIN", "TRUSTEE", "MEMBER", "EC_MEMBER", "VOLUNTEER");

    @Override
    public void run(String... args) {
        // Seed roles
        for (String name : ROLE_NAMES) {
            if (roleRepository.findByName(name).isEmpty()) {
                Role role = new Role();
                role.setName(name);
                roleRepository.save(role);
            }
        }

        // Seed organisation (single record — upsert approach)
        Organisation org = orgRepository.findById(1L).orElse(new Organisation());
        // Load logo from logo/ folder if not already stored
        if (!org.hasLogo()) {
            File logoFile = new File("logo/logo.jpeg");
            if (!logoFile.exists()) logoFile = new File("logo/logo.png");
            if (!logoFile.exists()) logoFile = new File("logo/logo.jpg");
            if (logoFile.exists()) {
                try {
                    org.setLogoData(Files.readAllBytes(logoFile.toPath()));
                    String ext = logoFile.getName().endsWith(".png") ? "image/png" : "image/jpeg";
                    org.setLogoContentType(ext);
                    log.info("Organisation logo loaded: {} ({} bytes)", logoFile.getName(), logoFile.length());
                } catch (Exception e) {
                    log.warn("Could not load logo: {}", e.getMessage());
                }
            }
        }
        orgRepository.save(org);
        log.info("Organisation record ready: {}", org.getOrgName());

        // Seed default admin
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFullName("System Administrator");
            admin.setEmail("admin@temple.local");
            Role adminRole = roleRepository.findByName("ADMIN").orElseThrow();
            admin.setRoles(Set.of(adminRole));
            userRepository.save(admin);
            log.info("Default admin user created — username: admin / password: admin123");
        }
    }
}

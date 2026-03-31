package com.ucm.config;

import com.ucm.model.User;
import com.ucm.model.enums.Role;
import com.ucm.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        createUserIfNotExists("admin", "admin@qshield.ai", "admin123", "System Administrator", Role.SUPER_ADMIN);
        createUserIfNotExists("dpo", "dpo@qshield.ai", "dpo123", "Data Protection Officer", Role.DPO);
        createUserIfNotExists("regulator", "regulator@qshield.ai", "reg123", "DPDP Board Inspector", Role.REGULATOR);
        createUserIfNotExists("citizen", "citizen@example.com", "citizen123", "Rajesh Kumar", Role.DATA_PRINCIPAL);
        createUserIfNotExists("auditor", "auditor@qshield.ai", "audit123", "Compliance Auditor", Role.AUDITOR);
        createUserIfNotExists("operator", "operator@qshield.ai", "ops123", "Platform Operator", Role.OPERATOR);
    }

    private void createUserIfNotExists(String username, String email, String password, String fullName, Role role) {
        if (!userRepository.existsByUsername(username)) {
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPasswordHash(encoder.encode(password));
            user.setFullName(fullName);
            user.setRole(role);
            user.setActive(1);
            user.setCreatedAt(java.time.LocalDateTime.now().toString());
            user.setUpdatedAt(java.time.LocalDateTime.now().toString());
            userRepository.save(user);
            System.out.println("QS-IDAM: Created user '" + username + "' with role " + role);
        }
    }
}

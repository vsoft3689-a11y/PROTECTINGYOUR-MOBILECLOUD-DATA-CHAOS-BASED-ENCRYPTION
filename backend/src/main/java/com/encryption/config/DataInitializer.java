package com.encryption.config;

import com.encryption.entity.User;
import com.encryption.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${admin.default.username:admin}")
    private String defaultAdminUsername;

    @Value("${admin.default.password:admin123}")
    private String defaultAdminPassword;

    @Value("${admin.default.email:admin@example.com}")
    private String defaultAdminEmail;

    @Value("${admin.auto-create:true}")
    private boolean autoCreateAdmin;

    @Override
    public void run(String... args) throws Exception {
        if (autoCreateAdmin) {
            createDefaultAdminIfNotExists();
        }
    }

    private void createDefaultAdminIfNotExists() {
        if (!userRepository.existsByUsername(defaultAdminUsername)) {
            User admin = new User();
            admin.setUsername(defaultAdminUsername);
            admin.setPassword(passwordEncoder.encode(defaultAdminPassword));
            admin.setEmail(defaultAdminEmail);
            admin.setRole(User.Role.ADMIN);
            admin.setFailedLoginAttempts(0);

            userRepository.save(admin);
            System.out.println("========================================");
            System.out.println("Default Admin User Created!");
            System.out.println("Username: " + defaultAdminUsername);
            System.out.println("Password: " + defaultAdminPassword);
            System.out.println("Email: " + defaultAdminEmail);
            System.out.println("========================================");
            System.out.println("⚠️  IMPORTANT: Change the default password after first login!");
            System.out.println("========================================");
        }
    }
}

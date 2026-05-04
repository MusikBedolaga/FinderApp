package com.finder.auth.bootstrap;

import com.finder.auth.domain.Gender;
import com.finder.auth.domain.UserEntity;
import com.finder.auth.domain.UserRole;
import com.finder.auth.domain.UserStatus;
import com.finder.auth.repo.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminSeeder implements CommandLineRunner {

    @Value("${finder.bootstrap.admin.email:admin@finder.local}")
    private String adminEmail;

    @Value("${finder.bootstrap.admin.password:Admin123!}")
    private String adminPassword;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.findByEmailIgnoreCase(adminEmail).isPresent()) {
            return;
        }
        var u = new UserEntity();
        u.setEmail(adminEmail.toLowerCase());
        u.setPasswordHash(passwordEncoder.encode(adminPassword));
        u.setFirstName("Admin");
        u.setLastName("Finder");
        u.setAge(30);
        u.setGender(Gender.PREFER_NOT_TO_SAY);
        u.setRole(UserRole.ADMIN);
        u.setStatus(UserStatus.ACTIVE);
        u.setEmailVerified(true);
        userRepository.save(u);
    }
}

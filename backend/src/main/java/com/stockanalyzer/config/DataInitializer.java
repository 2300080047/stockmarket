package com.stockanalyzer.config;

import com.stockanalyzer.dao.UserDao;
import com.stockanalyzer.model.Role;
import com.stockanalyzer.model.User;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserDao userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    CommandLineRunner initDefaultUsers() {
        return args -> {
            if (userDao.count() == 0) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setEmail("admin@stockanalyzer.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setFirstName("System");
                admin.setLastName("Admin");
                admin.setRole(Role.ROLE_ADMIN);
                admin.setEnabled(true);
                admin.setCreatedAt(LocalDateTime.now());
                userDao.save(admin);

                User analyst = new User();
                analyst.setUsername("analyst");
                analyst.setEmail("analyst@stockanalyzer.com");
                analyst.setPassword(passwordEncoder.encode("analyst123"));
                analyst.setFirstName("Stock");
                analyst.setLastName("Analyst");
                analyst.setRole(Role.ROLE_USER);
                analyst.setEnabled(true);
                analyst.setCreatedAt(LocalDateTime.now());
                userDao.save(analyst);
            }
        };
    }
}

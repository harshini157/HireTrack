
package com.hiretrack;

import com.hiretrack.model.AppUser;
import com.hiretrack.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeUsers(
            UserRepository users,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (!users.existsByEmail("hr@hiretrack.com")) {

                AppUser hr = new AppUser();

                hr.setFullName("HR Admin");
                hr.setEmail("hr@hiretrack.com");
                hr.setPassword(
                        passwordEncoder.encode("Hr@12345"));
                hr.setRole("HR");

                users.save(hr);
            }
        };
    }
}


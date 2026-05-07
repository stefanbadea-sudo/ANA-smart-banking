package com.ipr.anasmartbanking.config;

import com.ipr.anasmartbanking.controller.auth.RegisterRequest;
import com.ipr.anasmartbanking.model.Role;
import com.ipr.anasmartbanking.repository.UserRepository;
import com.ipr.anasmartbanking.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AuthenticationService authService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("admin@ana.ro").isEmpty()) {
            var request = new RegisterRequest();
            request.setEmail("admin@ana.ro");
            request.setPassword("password");
            request.setRole(Role.ADMIN);
            authService.register(request);
        } else {
            var user = userRepository.findByEmail("admin@ana.ro").get();
            user.setPassword(passwordEncoder.encode("password"));
            userRepository.save(user);
        }
        
        if (userRepository.findByEmail("client@ana.ro").isEmpty()) {
            var request = new RegisterRequest();
            request.setEmail("client@ana.ro");
            request.setPassword("password");
            request.setRole(Role.USER);
            authService.register(request);
        } else {
            var user = userRepository.findByEmail("client@ana.ro").get();
            user.setPassword(passwordEncoder.encode("password"));
            userRepository.save(user);
        }
    }
}

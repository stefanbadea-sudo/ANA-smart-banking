package com.ipr.anasmartbanking.service;

import com.ipr.anasmartbanking.controller.auth.AuthenticationRequest;
import com.ipr.anasmartbanking.controller.auth.AuthenticationResponse;
import com.ipr.anasmartbanking.controller.auth.RegisterRequest;
import com.ipr.anasmartbanking.model.Role;
import com.ipr.anasmartbanking.model.User;
import com.ipr.anasmartbanking.model.Customer;
import com.ipr.anasmartbanking.repository.UserRepository;
import com.ipr.anasmartbanking.repository.CustomerRepository;
import com.ipr.anasmartbanking.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository repository;
    private final CustomerRepository customerRepository;
    private final CustomerSegmentationService segmentationService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthenticationResponse register(RegisterRequest request) {
        var user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole() != null ? request.getRole() : Role.USER)
                .build();
        repository.save(user);

        if (user.getRole() == Role.USER) {
            Customer customer = Customer.builder()
                    .user(user)
                    .surname(request.getSurname() != null ? request.getSurname() : request.getEmail().split("@")[0])
                    .age(request.getAge())
                    .geography(request.getGeography())
                    .gender(request.getGender())
                    .estimatedSalary(request.getEstimatedSalary())
                    .balance(request.getBalance() != null ? request.getBalance() : BigDecimal.ZERO)
                    .isActiveMember(true)
                    .isExited(false)
                    .build();
            
            String assignedSegment = segmentationService.classifyCustomer(customer);
            customer.setSegment(assignedSegment);
            
            customerRepository.save(customer);
        }

        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        var user = repository.findByEmail(request.getEmail())
                .orElseThrow();
        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }
}

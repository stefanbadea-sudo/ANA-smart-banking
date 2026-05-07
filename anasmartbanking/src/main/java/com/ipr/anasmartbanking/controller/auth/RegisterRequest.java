package com.ipr.anasmartbanking.controller.auth;

import com.ipr.anasmartbanking.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {
    private String email;
    private String password;
    private Role role;
    
    // Additional fields for onboarding clustering
    private String surname;
    private Integer age;
    private String geography;
    private String gender;
    private BigDecimal estimatedSalary;
    private BigDecimal balance;
}

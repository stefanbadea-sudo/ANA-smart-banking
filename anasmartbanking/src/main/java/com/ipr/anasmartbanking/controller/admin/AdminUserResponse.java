package com.ipr.anasmartbanking.controller.admin;

import com.ipr.anasmartbanking.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminUserResponse {
    private Long userId;
    private String email;
    private Role role;

    private Long customerId;
    private String surname;
    private Integer age;
    private String geography;
    private String segment;
    private BigDecimal balance;
    private Boolean isActiveMember;
    private Boolean hasCrCard;
    private BigDecimal estimatedSalary;
}

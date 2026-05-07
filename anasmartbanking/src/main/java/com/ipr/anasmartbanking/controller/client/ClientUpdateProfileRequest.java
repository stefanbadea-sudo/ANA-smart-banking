package com.ipr.anasmartbanking.controller.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientUpdateProfileRequest {
    private String surname;
    private Integer age;
    private String geography;
    private String gender;
    private BigDecimal estimatedSalary;
}

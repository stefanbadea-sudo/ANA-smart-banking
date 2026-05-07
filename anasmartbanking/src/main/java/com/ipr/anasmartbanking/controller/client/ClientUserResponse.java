package com.ipr.anasmartbanking.controller.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientUserResponse {
    private Long userId;
    private String email;
    private String surname;
    private BigDecimal balance;
}

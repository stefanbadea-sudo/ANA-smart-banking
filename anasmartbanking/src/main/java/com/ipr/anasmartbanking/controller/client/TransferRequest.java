package com.ipr.anasmartbanking.controller.client;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TransferRequest {
    private String recipient;
    private BigDecimal amount;
}

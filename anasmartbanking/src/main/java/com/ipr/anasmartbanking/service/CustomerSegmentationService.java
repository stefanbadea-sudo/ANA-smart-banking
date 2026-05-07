package com.ipr.anasmartbanking.service;

import com.ipr.anasmartbanking.model.Customer;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class CustomerSegmentationService {

    public String classifyCustomer(Customer customer) {
        if (Boolean.TRUE.equals(customer.getIsExited())) {
            return "Churned";
        }

        BigDecimal salary = customer.getEstimatedSalary() != null ? customer.getEstimatedSalary() : BigDecimal.ZERO;
        BigDecimal balance = customer.getBalance() != null ? customer.getBalance() : BigDecimal.ZERO;
        int age = customer.getAge() != null ? customer.getAge() : 0;
        boolean isActive = Boolean.TRUE.equals(customer.getIsActiveMember());

        if (salary.compareTo(new BigDecimal("150000")) > 0 || balance.compareTo(new BigDecimal("150000")) > 0) {
            return "Premium";
        }

        if (age > 0 && age < 30) {
            return "Young Professional";
        }

        if (balance.compareTo(new BigDecimal("50000")) > 0 && isActive) {
            return "Standard Active";
        }

        if (balance.compareTo(new BigDecimal("10000")) < 0 && !isActive) {
            return "At Risk";
        }

        return "Standard";
    }
}

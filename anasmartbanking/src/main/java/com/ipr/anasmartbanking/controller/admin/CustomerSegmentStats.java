package com.ipr.anasmartbanking.controller.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerSegmentStats {
    private long count;
    private BigDecimal avgSalary;
    private BigDecimal avgBalance;
    private BigDecimal avgExpenses;
}

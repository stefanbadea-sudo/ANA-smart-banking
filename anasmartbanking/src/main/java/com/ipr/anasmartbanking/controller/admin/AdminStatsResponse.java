package com.ipr.anasmartbanking.controller.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminStatsResponse {
    private Double digitalAdoptionRate;
    private long totalClients;
    private long digitalClients;
    private Map<String, CustomerSegmentStats> segments; 
}

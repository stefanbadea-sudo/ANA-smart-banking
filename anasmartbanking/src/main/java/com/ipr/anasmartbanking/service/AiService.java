package com.ipr.anasmartbanking.service;

import com.ipr.anasmartbanking.model.AiRecommendation;
import com.ipr.anasmartbanking.model.Customer;
import com.ipr.anasmartbanking.repository.AiRecommendationRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AiService {

    private final ChatClient chatClient;
    private final AiRecommendationRepository recommendationRepository;

    public AiService(ChatClient.Builder builder, AiRecommendationRepository repo) {
        this.chatClient = builder.build();
        this.recommendationRepository = repo;
    }

    public AiRecommendation generateNudge(Customer customer) {
        String advice;
        try {
            String prompt = String.format(
                    "Based on a bank customer aged %d with a balance of %s and churn risk %s, generate a 1-sentence financial advice in Romanian.",
                    customer.getAge(),
                    customer.getBalance(),
                    customer.getIsExited() != null && customer.getIsExited() ? "High" : "Low"
            );
            String raw = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
            advice = (raw != null && !raw.isBlank()) ? raw : getStaticFallback(customer);
        } catch (Exception e) {
            advice = getStaticFallback(customer);
        }

        AiRecommendation recommendation = AiRecommendation.builder()
                .customer(customer)
                .content(advice)
                .build();

        return recommendationRepository.save(recommendation);
    }

    public List<AiRecommendation> getRecommendations(Long customerId) {
        return recommendationRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    private String getStaticFallback(Customer customer) {
        BigDecimal balance = customer.getBalance() != null ? customer.getBalance() : BigDecimal.ZERO;
        boolean highRisk = Boolean.TRUE.equals(customer.getIsExited());

        if (highRisk) {
            return "Situația ta financiară necesită atenție — încearcă să reduci cheltuielile și să consulți un advisor financiar.";
        }
        if (balance.compareTo(new BigDecimal("150000")) > 0) {
            return "Consideră diversificarea investițiilor tale în instrumente cu randament superior pentru a maximiza câștigurile pe termen lung.";
        }
        if (balance.compareTo(new BigDecimal("50000")) > 0) {
            return "Soldul tău este solid — explorează un plan de investiții în ETF-uri pentru a-ți crește averea treptat.";
        }
        if (balance.compareTo(new BigDecimal("10000")) > 0) {
            return "Economisește cel puțin 20% din venitul lunar și constituie un fond de urgență de minim 3 salarii.";
        }
        return "Încearcă să reduci cheltuielile discreționare și să automatizezi un transfer lunar în contul de economii.";
    }
}

package com.ipr.anasmartbanking.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;

    @Column(name = "external_customer_id", unique = true)
    private Integer externalCustomerId;

    private String surname;
    
    @Column(name = "credit_score")
    private Integer creditScore;
    
    private String geography;
    private String gender;
    private Integer age;
    private Integer tenure;
    
    private BigDecimal balance;
    
    @Column(name = "num_of_products")
    private Integer numOfProducts;
    
    @Column(name = "has_crcard")
    private Boolean hasCrCard;
    
    @Column(name = "is_active_member")
    private Boolean isActiveMember;
    
    @Column(name = "estimated_salary")
    private BigDecimal estimatedSalary;
    
    @Column(name = "is_exited")
    private Boolean isExited;

    private String segment;
}

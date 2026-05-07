package com.ipr.anasmartbanking.repository;

import com.ipr.anasmartbanking.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByUserId(Long userId);
    Optional<Customer> findByExternalCustomerId(Integer externalCustomerId);
    Optional<Customer> findByUserEmail(String email);
}

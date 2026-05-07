package com.ipr.anasmartbanking.service;

import com.ipr.anasmartbanking.controller.admin.AdminStatsResponse;
import com.ipr.anasmartbanking.controller.admin.AdminUpdateUserRequest;
import com.ipr.anasmartbanking.controller.admin.AdminUserResponse;
import com.ipr.anasmartbanking.controller.admin.CustomerSegmentStats;
import com.ipr.anasmartbanking.model.Customer;
import com.ipr.anasmartbanking.model.Transaction;
import com.ipr.anasmartbanking.model.TransactionType;
import com.ipr.anasmartbanking.repository.CustomerRepository;
import com.ipr.anasmartbanking.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    private final com.ipr.anasmartbanking.repository.UserRepository userRepository;

    public AdminStatsResponse getStats() {
        List<Customer> allCustomers = customerRepository.findAll();
        List<Transaction> allTransactions = transactionRepository.findAll();
        
        // Group expenses by customer ID
        Map<Long, BigDecimal> customerExpenses = allTransactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE && t.getCustomer() != null && t.getCustomer().getId() != null)
                .collect(Collectors.groupingBy(
                        t -> t.getCustomer().getId(),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        long totalClients = allCustomers.size();
        long digitalClients = allCustomers.stream()
                .filter(customer -> customer.getIsActiveMember() != null && customer.getIsActiveMember())
                .count();
        
        double digitalAdoptionRate = totalClients == 0 ? 0.0 : ((double) digitalClients / totalClients) * 100.0;

        Map<String, CustomerSegmentStats> segmentStats = new HashMap<>();
        segmentStats.put("Students", calculateSegmentStats(allCustomers, customerExpenses, 18, 25));
        segmentStats.put("Young", calculateSegmentStats(allCustomers, customerExpenses, 26, 35));
        segmentStats.put("Adults", calculateSegmentStats(allCustomers, customerExpenses, 36, 50));
        segmentStats.put("Seniors", calculateSegmentStats(allCustomers, customerExpenses, 51, 150));

        return AdminStatsResponse.builder()
                .totalClients(totalClients)
                .digitalClients(digitalClients)
                .digitalAdoptionRate(digitalAdoptionRate)
                .segments(segmentStats)
                .build();
    }

    public java.util.List<com.ipr.anasmartbanking.controller.admin.AdminUserResponse> listAllUsers() {
        return userRepository.findAll().stream().map(user -> {
            com.ipr.anasmartbanking.model.Customer customer = customerRepository.findByUserId(user.getId()).orElse(null);
            return com.ipr.anasmartbanking.controller.admin.AdminUserResponse.builder()
                    .userId(user.getId())
                    .email(user.getEmail())
                    .role(user.getRole())
                    .customerId(customer != null ? customer.getId() : null)
                    .surname(customer != null ? customer.getSurname() : null)
                    .age(customer != null ? customer.getAge() : null)
                    .geography(customer != null ? customer.getGeography() : null)
                    .segment(customer != null ? customer.getSegment() : null)
                    .balance(customer != null ? customer.getBalance() : null)
                    .isActiveMember(customer != null ? customer.getIsActiveMember() : null)
                    .hasCrCard(customer != null ? customer.getHasCrCard() : null)
                    .estimatedSalary(customer != null ? customer.getEstimatedSalary() : null)
                    .build();
        }).toList();
    }

    public com.ipr.anasmartbanking.controller.admin.AdminUserResponse updateUser(Long userId, com.ipr.anasmartbanking.controller.admin.AdminUpdateUserRequest request) {
        com.ipr.anasmartbanking.model.User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            user.setEmail(request.getEmail());
        }
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }

        userRepository.save(user);

        com.ipr.anasmartbanking.model.Customer customer = customerRepository.findByUserId(user.getId())
                .orElse(Customer.builder()
                        .user(user)
                        .surname(user.getEmail().split("@")[0])
                        .balance(java.math.BigDecimal.ZERO)
                        .build());

        if (request.getSurname() != null) {
            customer.setSurname(request.getSurname());
        }
        if (request.getAge() != null) {
            customer.setAge(request.getAge());
        }
        if (request.getGeography() != null) {
            customer.setGeography(request.getGeography());
        }
        if (request.getSegment() != null) {
            customer.setSegment(request.getSegment());
        }
        if (request.getBalance() != null) {
            customer.setBalance(request.getBalance());
        }
        if (request.getIsActiveMember() != null) {
            customer.setIsActiveMember(request.getIsActiveMember());
        }
        if (request.getHasCrCard() != null) {
            customer.setHasCrCard(request.getHasCrCard());
        }
        if (request.getEstimatedSalary() != null) {
            customer.setEstimatedSalary(request.getEstimatedSalary());
        }

        customerRepository.save(customer);

        return AdminUserResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .customerId(customer.getId())
                .surname(customer.getSurname())
                .age(customer.getAge())
                .geography(customer.getGeography())
                .segment(customer.getSegment())
                .balance(customer.getBalance())
                .isActiveMember(customer.getIsActiveMember())
                .hasCrCard(customer.getHasCrCard())
                .estimatedSalary(customer.getEstimatedSalary())
                .build();
    }

    public AdminUserResponse toggleUserStatus(Long userId) {
        com.ipr.anasmartbanking.model.User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Customer customer = customerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        customer.setIsActiveMember(!Boolean.TRUE.equals(customer.getIsActiveMember()));
        customerRepository.save(customer);

        return AdminUserResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .customerId(customer.getId())
                .surname(customer.getSurname())
                .age(customer.getAge())
                .geography(customer.getGeography())
                .segment(customer.getSegment())
                .balance(customer.getBalance())
                .isActiveMember(customer.getIsActiveMember())
                .hasCrCard(customer.getHasCrCard())
                .estimatedSalary(customer.getEstimatedSalary())
                .build();
    }

    private CustomerSegmentStats calculateSegmentStats(List<Customer> customers, Map<Long, BigDecimal> expenses, int minAge, int maxAge) {
        List<Customer> segmentCustomers = customers.stream()
                .filter(c -> c.getAge() != null && c.getAge() >= minAge && c.getAge() <= maxAge)
                .toList();

        long count = segmentCustomers.size();
        if (count == 0) {
            return new CustomerSegmentStats(0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        BigDecimal totalSalary = segmentCustomers.stream()
                .map(c -> c.getEstimatedSalary() != null ? c.getEstimatedSalary() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalBalance = segmentCustomers.stream()
                .map(c -> c.getBalance() != null ? c.getBalance() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpenses = segmentCustomers.stream()
                .map(c -> expenses.getOrDefault(c.getId(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avgSalary = totalSalary.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
        BigDecimal avgBalance = totalBalance.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
        BigDecimal avgExpenses = totalExpenses.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);

        return new CustomerSegmentStats(count, avgSalary, avgBalance, avgExpenses);
    }
}

package com.ipr.anasmartbanking.controller.client;

import com.ipr.anasmartbanking.model.AiRecommendation;
import com.ipr.anasmartbanking.model.Customer;
import com.ipr.anasmartbanking.model.Transaction;
import com.ipr.anasmartbanking.model.User;
import com.ipr.anasmartbanking.repository.CustomerRepository;
import com.ipr.anasmartbanking.service.AiService;
import com.ipr.anasmartbanking.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/client")
@RequiredArgsConstructor
public class ClientController {

    private final AiService aiService;
    private final TransactionService transactionService;
    private final CustomerRepository customerRepository;
    private final com.ipr.anasmartbanking.repository.UserRepository userRepository;

    private Customer getCustomer(User user) {
        return customerRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Customer newCustomer = Customer.builder()
                            .user(user)
                            .surname(user.getEmail().split("@")[0])
                            .balance(java.math.BigDecimal.ZERO)
                            .build();
                    return customerRepository.save(newCustomer);
                });
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Customer> getDashboard(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(getCustomer(user));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(@AuthenticationPrincipal User user) {
        Customer customer = getCustomer(user);
        return ResponseEntity.ok(transactionService.getCustomerTransactions(customer.getId()));
    }

    @PostMapping("/transfer")
    public ResponseEntity<Transaction> quickTransfer(
            @AuthenticationPrincipal User user,
            @RequestBody TransferRequest request) {
        Customer customer = getCustomer(user);
        Transaction tx = transactionService.performQuickTransfer(customer.getId(), request.getRecipient(), request.getAmount());
        return ResponseEntity.ok(tx);
    }

    @GetMapping("/nudges")
    public ResponseEntity<List<AiRecommendation>> getNudges(@AuthenticationPrincipal User user) {
        Customer customer = getCustomer(user);
        return ResponseEntity.ok(aiService.getRecommendations(customer.getId()));
    }

    @PostMapping("/nudges/generate")
    public ResponseEntity<AiRecommendation> generateNudge(@AuthenticationPrincipal User user) {
        Customer customer = getCustomer(user);
        return ResponseEntity.ok(aiService.generateNudge(customer));
    }

    @PutMapping("/profile")
    public ResponseEntity<Customer> updateProfile(
            @AuthenticationPrincipal User user,
            @RequestBody ClientUpdateProfileRequest request) {
        Customer customer = getCustomer(user);
        if (request.getSurname() != null && !request.getSurname().isBlank())
            customer.setSurname(request.getSurname());
        if (request.getAge() != null && request.getAge() > 0)
            customer.setAge(request.getAge());
        if (request.getGeography() != null && !request.getGeography().isBlank())
            customer.setGeography(request.getGeography());
        if (request.getGender() != null && !request.getGender().isBlank())
            customer.setGender(request.getGender());
        if (request.getEstimatedSalary() != null && request.getEstimatedSalary().compareTo(java.math.BigDecimal.ZERO) >= 0)
            customer.setEstimatedSalary(request.getEstimatedSalary());
        Customer updated = customerRepository.save(customer);
        return ResponseEntity.ok(updated != null ? updated : customer);
    }

    @GetMapping("/users")
    public ResponseEntity<List<com.ipr.anasmartbanking.controller.client.ClientUserResponse>> listTransferUsers(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(userRepository.findAll().stream()
                .filter(u -> !u.getId().equals(user.getId()))
                .map(u -> {
                    com.ipr.anasmartbanking.model.Customer customer = customerRepository.findByUserId(u.getId()).orElse(null);
                    return com.ipr.anasmartbanking.controller.client.ClientUserResponse.builder()
                            .userId(u.getId())
                            .email(u.getEmail())
                            .surname(customer != null ? customer.getSurname() : u.getEmail().split("@")[0])
                            .balance(customer != null ? customer.getBalance() : java.math.BigDecimal.ZERO)
                            .build();
                }).toList());
    }
}

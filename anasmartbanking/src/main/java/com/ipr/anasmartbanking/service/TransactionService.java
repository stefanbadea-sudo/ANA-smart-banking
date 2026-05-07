package com.ipr.anasmartbanking.service;

import com.ipr.anasmartbanking.model.Customer;
import com.ipr.anasmartbanking.model.Transaction;
import com.ipr.anasmartbanking.model.TransactionType;
import com.ipr.anasmartbanking.repository.CustomerRepository;
import com.ipr.anasmartbanking.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public Transaction performQuickTransfer(Long customerId, String recipientEmail, BigDecimal amount) {
        Customer sender = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        if (sender.getBalance() == null) {
            sender.setBalance(BigDecimal.ZERO);
        }

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        Customer recipient = customerRepository.findByUserEmail(recipientEmail)
                .orElseThrow(() -> new IllegalArgumentException("Recipient not found"));

        if (recipient.getBalance() == null) {
            recipient.setBalance(BigDecimal.ZERO);
        }

        sender.setBalance(sender.getBalance().subtract(amount));
        recipient.setBalance(recipient.getBalance().add(amount));

        customerRepository.save(sender);
        customerRepository.save(recipient);

        Transaction senderTx = Transaction.builder()
                .customer(sender)
                .amount(amount)
                .type(TransactionType.EXPENSE)
                .description("Transfer to " + recipientEmail)
                .category("Transfer")
                .build();

        Transaction recipientTx = Transaction.builder()
                .customer(recipient)
                .amount(amount)
                .type(TransactionType.INCOME)
                .description("Transfer from " + sender.getUser().getEmail())
                .category("Transfer")
                .build();

        transactionRepository.save(recipientTx);
        return transactionRepository.save(senderTx);
    }

    public List<Transaction> getCustomerTransactions(Long customerId) {
        return transactionRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }
}

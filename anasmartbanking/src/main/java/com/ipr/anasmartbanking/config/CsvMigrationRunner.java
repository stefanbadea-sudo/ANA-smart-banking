package com.ipr.anasmartbanking.config;

import com.ipr.anasmartbanking.model.Customer;
import com.ipr.anasmartbanking.model.Role;
import com.ipr.anasmartbanking.model.User;
import com.ipr.anasmartbanking.repository.CustomerRepository;
import com.ipr.anasmartbanking.repository.UserRepository;
import com.ipr.anasmartbanking.service.CustomerSegmentationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.FileReader;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CsvMigrationRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final CustomerSegmentationService segmentationService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (customerRepository.count() > 0) {
            log.info("Customers already populated. Skipping migration.");
            return;
        }

        Path csvPath = Paths.get("../dataset/Churn_Modelling.csv");
        if (!csvPath.toFile().exists()) {
            csvPath = Paths.get("dataset/Churn_Modelling.csv"); // Fallback if running from root
            if (!csvPath.toFile().exists()) {
                log.warn("Churn_Modelling.csv not found. Skipping migration.");
                return;
            }
        }

        log.info("Starting CSV data migration...");

        // Pre-encode standard password to drastically speed up 10,000 inserts
        String encodedPassword = passwordEncoder.encode("password");

        List<User> userBatch = new ArrayList<>();
        List<Customer> customerBatch = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(csvPath.toFile()))) {
            String line = br.readLine(); // Skip header
            while ((line = br.readLine()) != null) {
                String[] fields = line.split(",");
                if (fields.length < 14) continue;

                Integer customerId = Integer.parseInt(fields[1]);
                String surname = fields[2];
                Integer creditScore = Integer.parseInt(fields[3]);
                String geography = fields[4];
                String gender = fields[5];
                Integer age = Integer.parseInt(fields[6]);
                Integer tenure = Integer.parseInt(fields[7]);
                BigDecimal balance = new BigDecimal(fields[8]);
                Integer numOfProducts = Integer.parseInt(fields[9]);
                Boolean hasCrCard = "1".equals(fields[10]);
                Boolean isActiveMember = "1".equals(fields[11]);
                BigDecimal estimatedSalary = new BigDecimal(fields[12]);
                Boolean exited = "1".equals(fields[13]);

                // Create User
                String email = surname.toLowerCase() + customerId + "@ana.ro";
                User user = User.builder()
                        .email(email)
                        .password(encodedPassword)
                        .role(Role.USER)
                        .build();

                // Create Customer linked to that user
                Customer customer = Customer.builder()
                        .externalCustomerId(customerId)
                        .surname(surname)
                        .creditScore(creditScore)
                        .geography(geography)
                        .gender(gender)
                        .age(age)
                        .tenure(tenure)
                        .balance(balance)
                        .numOfProducts(numOfProducts)
                        .hasCrCard(hasCrCard)
                        .isActiveMember(isActiveMember)
                        .estimatedSalary(estimatedSalary)
                        .isExited(exited)
                        .build();

                // Generate Segment Rules before saving
                String segment = segmentationService.classifyCustomer(customer);
                customer.setSegment(segment);
                
                customer.setUser(user);

                userBatch.add(user);
                customerBatch.add(customer);

                // Insert in batches of 1000 to avoid out-of-memory
                if (userBatch.size() >= 1000) {
                    userRepository.saveAll(userBatch);
                    customerRepository.saveAll(customerBatch);
                    userBatch.clear();
                    customerBatch.clear();
                }
            }

            // Flush remaining
            if (!userBatch.isEmpty()) {
                userRepository.saveAll(userBatch);
                customerRepository.saveAll(customerBatch);
            }

            log.info("Finished CSV data migration! Populated {} records.", customerRepository.count());

        } catch (Exception e) {
            log.error("Migration failed", e);
        }
    }
}

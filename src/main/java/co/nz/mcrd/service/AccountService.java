package co.nz.mcrd.service;

import co.nz.mcrd.dto.AccountResponse;
import co.nz.mcrd.dto.CreateAccountRequest;
import co.nz.mcrd.exception.DatabaseUnavailableException;
import co.nz.mcrd.model.SavingsAccount;
import co.nz.mcrd.repository.AccountRepository;
import co.nz.mcrd.validation.AccountValidator;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.util.List;
import java.util.stream.IntStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service layer for managing savings account operations, including creating
 * new accounts and retrieving account details by ID. Business rules are enforced
 * via the {@code AccountValidator} utility class.
 */

@Service
public class AccountService {
    private final AccountRepository repository;
    private final AccountValidator validator;

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    public AccountService(AccountRepository repository, AccountValidator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        try {
            long existingCount = repository.countByCustomerName(request.customerName());
            validator.validateAccountLimit(existingCount);

            validator.validateNickName(request.nickName());

            SavingsAccount account = SavingsAccount.builder()
                    .customerName(request.customerName())
                    .nickName(request.nickName())
                    .accountNumber(generateAccountNumber(10))
                    .build();

            account = repository.save(account);

            log.info("Account created successfully with number: {}", account.getAccountNumber());

            return new AccountResponse(account.getId(), account.getAccountNumber(),
                    account.getCustomerName(), account.getNickName());
        } catch (DataAccessException e) {
            log.error("Database connection failed", e.getLocalizedMessage());
            throw new DatabaseUnavailableException("Failed to connect to database. Please try again later.");
        }
    }

    @Cacheable(value = "allAccounts", condition = "@environment.acceptsProfiles('prod')")
    public List<AccountResponse> getAllAccounts() {
        try {
            List<AccountResponse> accounts = repository.findAll().stream()
                    .map(acc -> new AccountResponse(acc.getId(), acc.getAccountNumber(),
                            acc.getCustomerName(), acc.getNickName()))
                    .toList();
            log.debug("Retrieved {} accounts from database", accounts.size());
            return accounts;
        } catch (DataAccessException e) {
            log.error("Database connection failed", e.getLocalizedMessage());
            throw new DatabaseUnavailableException("Failed to connect to database. Please try again later.");
        }
    }

    /**
     * Generates a random numeric string of the specified length.
     * This approach is cleaner than using UUIDs, since account numbers
     * are typically numeric-only.
     */
    private String generateAccountNumber(int length) {
        SecureRandom random = new SecureRandom();
        StringBuilder num = new StringBuilder(length);
        IntStream.range(0, length).forEach(i -> num.append(random.nextInt(10)));
        return num.toString();
    }
}

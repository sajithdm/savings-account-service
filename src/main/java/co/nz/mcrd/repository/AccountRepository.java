package co.nz.mcrd.repository;

import co.nz.mcrd.model.SavingsAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository layer for accessing and managing {@link SavingsAccount} entities.
 * Provides methods for retrieving accounts by account number and counting
 * accounts by customer name, in addition to standard CRUD operations.
 */
@Repository
public interface AccountRepository extends JpaRepository<SavingsAccount, Long> {
    long countByCustomerName(String customerName);

}

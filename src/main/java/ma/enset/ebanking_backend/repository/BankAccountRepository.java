package ma.enset.ebanking_backend.repository;

import ma.enset.ebanking_backend.entity.BankAccount;
import ma.enset.ebanking_backend.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * @author ELHAID Yousef
 */
public interface BankAccountRepository extends JpaRepository<BankAccount, String> {

    List<BankAccount> findByCustomer(Customer customer);
}
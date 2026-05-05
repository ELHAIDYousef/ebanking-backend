package ma.enset.ebanking_backend.repository;

import ma.enset.ebanking_backend.entity.AccountOperation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * @author ELHAID Yousef
 */
public interface AccountOperationRepository extends JpaRepository<AccountOperation, Long> {

    List<AccountOperation> findByBankAccountIdOrderByOperationDateDesc(String accountId);

    Page<AccountOperation> findByBankAccountIdOrderByOperationDateDesc(
            String accountId,
            Pageable pageable
    );
}
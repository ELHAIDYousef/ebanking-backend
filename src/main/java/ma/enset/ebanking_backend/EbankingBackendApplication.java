package ma.enset.ebanking_backend;

import ma.enset.ebanking_backend.dto.*;
import ma.enset.ebanking_backend.entity.*;
import ma.enset.ebanking_backend.enums.AccountStatus;
import ma.enset.ebanking_backend.enums.OperationType;
import ma.enset.ebanking_backend.exception.CustomerNotFoundException;
import ma.enset.ebanking_backend.repository.*;
import ma.enset.ebanking_backend.service.BankAccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * @author ELHAID Yousef
 */
@SpringBootApplication
public class EbankingBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(EbankingBackendApplication.class, args);
	}

	// ─── Active: uses service layer (DTOs) ────────────────────
	@Bean
	CommandLineRunner commandLineRunner(BankAccountService bankAccountService) {
		return args -> {

			// Create customers
			Stream.of("Hassan", "Imane", "Mohamed").forEach(name -> {
				CustomerDTO customer = new CustomerDTO();
				customer.setName(name);
				customer.setEmail(name + "@gmail.com");
				bankAccountService.saveCustomer(customer);
			});

			// Create one current + one saving account per customer
			bankAccountService.listCustomers().forEach(customer -> {
				try {
					bankAccountService.saveCurrentBankAccount(
							Math.random() * 90000, 9000, customer.getId()
					);
					bankAccountService.saveSavingBankAccount(
							Math.random() * 120000, 5.5, customer.getId()
					);
				} catch (CustomerNotFoundException e) {
					e.printStackTrace();
				}
			});

			// Do 10 credit + debit operations per account
			List<BankAccountDTO> bankAccounts = bankAccountService.bankAccountList();
			for (BankAccountDTO bankAccount : bankAccounts) {
				for (int i = 0; i < 10; i++) {
					String accountId;
					if (bankAccount instanceof SavingBankAccountDTO sa) {
						accountId = sa.getId();
					} else {
						accountId = ((CurrentBankAccountDTO) bankAccount).getId();
					}
					bankAccountService.credit(
							accountId,
							10000 + Math.random() * 120000,
							"Credit"
					);
					bankAccountService.debit(
							accountId,
							1000 + Math.random() * 9000,
							"Debit"
					);
				}
			}
		};
	}

	// ─── Inactive: DAO testing phase (kept for reference) ─────
	// Remove @Bean so this never runs in production
	CommandLineRunner start(
			CustomerRepository customerRepository,
			BankAccountRepository bankAccountRepository,
			AccountOperationRepository accountOperationRepository) {
		return args -> {

			Stream.of("Hassan", "Yassine", "Aicha").forEach(name -> {
				Customer customer = new Customer();
				customer.setName(name);
				customer.setEmail(name + "@gmail.com");
				customerRepository.save(customer);
			});

			customerRepository.findAll().forEach(cust -> {
				CurrentAccount currentAccount = new CurrentAccount();
				currentAccount.setId(UUID.randomUUID().toString());
				currentAccount.setBalance(Math.random() * 90000);
				currentAccount.setCreatedAt(new Date());
				currentAccount.setStatus(AccountStatus.CREATED);
				currentAccount.setCustomer(cust);
				currentAccount.setOverDraft(9000);
				bankAccountRepository.save(currentAccount);

				SavingAccount savingAccount = new SavingAccount();
				savingAccount.setId(UUID.randomUUID().toString());
				savingAccount.setBalance(Math.random() * 90000);
				savingAccount.setCreatedAt(new Date());
				savingAccount.setStatus(AccountStatus.CREATED);
				savingAccount.setCustomer(cust);
				savingAccount.setInterestRate(5.5);
				bankAccountRepository.save(savingAccount);
			});

			bankAccountRepository.findAll().forEach(acc -> {
				for (int i = 0; i < 10; i++) {
					AccountOperation accountOperation = new AccountOperation();
					accountOperation.setOperationDate(new Date());
					accountOperation.setAmount(Math.random() * 12000);
					accountOperation.setType(
							Math.random() > 0.5 ? OperationType.DEBIT : OperationType.CREDIT
					);
					accountOperation.setBankAccount(acc);
					accountOperationRepository.save(accountOperation);
				}
			});
		};
	}
}
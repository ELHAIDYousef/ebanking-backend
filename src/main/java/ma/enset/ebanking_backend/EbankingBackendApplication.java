package ma.enset.ebanking_backend;

import ma.enset.ebanking_backend.dto.BankAccountDTO;
import ma.enset.ebanking_backend.dto.CurrentBankAccountDTO;
import ma.enset.ebanking_backend.dto.CustomerDTO;
import ma.enset.ebanking_backend.dto.SavingBankAccountDTO;
import ma.enset.ebanking_backend.entity.User;
import ma.enset.ebanking_backend.exception.CustomerNotFoundException;
import ma.enset.ebanking_backend.repository.CustomerRepository;
import ma.enset.ebanking_backend.repository.UserRepository;
import ma.enset.ebanking_backend.service.BankAccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.stream.Stream;

/**
 * @author ELHAID Yousef
 */
@SpringBootApplication
public class EbankingBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(EbankingBackendApplication.class, args);
	}

	@Bean
	CommandLineRunner commandLineRunner(
			BankAccountService bankAccountService,
			CustomerRepository customerRepository) {
		return args -> {

			// Only seed if database is empty
			if (customerRepository.count() > 0) {
				System.out.println("Data already exists — skipping seed.");
				return;
			}

			// Create customers
			Stream.of("Hassan", "Imane", "Mohamed").forEach(name -> {
				CustomerDTO customer = new CustomerDTO();
				customer.setName(name);
				customer.setEmail(name + "@gmail.com");
				bankAccountService.saveCustomer(customer);
			});

			// Create accounts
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

			// Create operations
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

	@Bean
	CommandLineRunner createDefaultUsers(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder) {
		return args -> {

			// Only create users if none exist
			if (userRepository.count() > 0) {
				System.out.println("Users already exist — skipping.");
				return;
			}

			userRepository.save(User.builder()
					.username("admin")
					.password(passwordEncoder.encode("admin123"))
					.email("admin@ebanking.com")
					.roles(List.of("ADMIN", "USER"))
					.build());

			userRepository.save(User.builder()
					.username("user")
					.password(passwordEncoder.encode("user123"))
					.email("user@ebanking.com")
					.roles(List.of("USER"))
					.build());

			System.out.println("Default users created.");
		};
	}
}
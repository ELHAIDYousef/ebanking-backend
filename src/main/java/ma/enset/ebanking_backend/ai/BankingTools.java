package ma.enset.ebanking_backend.ai;

import lombok.AllArgsConstructor;
import ma.enset.ebanking_backend.dto.AccountHistoryDTO;
import ma.enset.ebanking_backend.dto.BankAccountDTO;
import ma.enset.ebanking_backend.dto.CustomerDTO;
import ma.enset.ebanking_backend.exception.BankAccountNotFoundException;
import ma.enset.ebanking_backend.exception.CustomerNotFoundException;
import ma.enset.ebanking_backend.service.BankAccountService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author ELHAID Yousef
 */
@Component
@AllArgsConstructor
public class BankingTools {

    private final BankAccountService bankAccountService;

    @Tool(description = "Get the list of all bank customers")
    public List<CustomerDTO> getAllCustomers() {
        return bankAccountService.listCustomers();
    }

    @Tool(description = "Search customers by name or email keyword")
    public List<CustomerDTO> searchCustomers(String keyword) {
        return bankAccountService.searchCustomers(keyword);
    }

    @Tool(description = "Get a specific customer by their ID")
    public CustomerDTO getCustomer(Long customerId) {
        try {
            return bankAccountService.getCustomer(customerId);
        } catch (CustomerNotFoundException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Tool(description = "Get the list of all bank accounts")
    public List<BankAccountDTO> getAllAccounts() {
        return bankAccountService.bankAccountList();
    }

    @Tool(description = "Get a specific bank account by its ID")
    public BankAccountDTO getAccount(String accountId) {
        try {
            return bankAccountService.getBankAccount(accountId);
        } catch (BankAccountNotFoundException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Tool(description = "Get all bank accounts belonging to a specific customer")
    public List<BankAccountDTO> getCustomerAccounts(Long customerId) {
        try {
            return bankAccountService.getCustomerAccounts(customerId);
        } catch (CustomerNotFoundException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Tool(description = "Get the paginated operation history of a bank account")
    public AccountHistoryDTO getAccountHistory(
            String accountId,
            int page,
            int size) {
        try {
            return bankAccountService.getAccountHistory(accountId, page, size);
        } catch (BankAccountNotFoundException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Tool(description = "Get the total number of customers in the bank")
    public long getTotalCustomers() {
        return bankAccountService.listCustomers().size();
    }

    @Tool(description = "Get the total number of bank accounts")
    public long getTotalAccounts() {
        return bankAccountService.bankAccountList().size();
    }

    @Tool(description = "Get the total balance across all bank accounts")
    public double getTotalBalance() {
        return bankAccountService.bankAccountList()
                .stream()
                .mapToDouble(account -> {
                    if (account instanceof ma.enset.ebanking_backend.dto.SavingBankAccountDTO sa) {
                        return sa.getBalance();
                    } else {
                        return ((ma.enset.ebanking_backend.dto.CurrentBankAccountDTO) account)
                                .getBalance();
                    }
                })
                .sum();
    }
}
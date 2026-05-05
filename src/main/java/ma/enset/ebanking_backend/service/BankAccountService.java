package ma.enset.ebanking_backend.service;

import ma.enset.ebanking_backend.dto.*;
import ma.enset.ebanking_backend.exception.*;

import java.util.List;

/**
 * @author ELHAID Yousef
 */
public interface BankAccountService {

    // ─── Customer ─────────────────────────────────────────────

    CustomerDTO saveCustomer(CustomerDTO customerDTO);

    CustomerDTO getCustomer(Long customerId) throws CustomerNotFoundException;

    CustomerDTO updateCustomer(CustomerDTO customerDTO) throws CustomerNotFoundException;

    void deleteCustomer(Long customerId) throws CustomerNotFoundException;

    List<CustomerDTO> listCustomers();

    List<CustomerDTO> searchCustomers(String keyword);

    // ─── Bank Account ─────────────────────────────────────────

    CurrentBankAccountDTO saveCurrentBankAccount(
            double initialBalance,
            double overDraft,
            Long customerId
    ) throws CustomerNotFoundException;

    SavingBankAccountDTO saveSavingBankAccount(
            double initialBalance,
            double interestRate,
            Long customerId
    ) throws CustomerNotFoundException;

    BankAccountDTO getBankAccount(String accountId) throws BankAccountNotFoundException;

    List<BankAccountDTO> bankAccountList();

    List<BankAccountDTO> getCustomerAccounts(Long customerId) throws CustomerNotFoundException;

    // ─── Operations ───────────────────────────────────────────

    void debit(String accountId, double amount, String description)
            throws BankAccountNotFoundException, BalanceNotSufficientException;

    void credit(String accountId, double amount, String description)
            throws BankAccountNotFoundException;

    void transfer(String accountIdSource, String accountIdDestination, double amount)
            throws BankAccountNotFoundException, BalanceNotSufficientException;

    // ─── History ──────────────────────────────────────────────

    List<AccountOperationDTO> accountHistory(String accountId);

    AccountHistoryDTO getAccountHistory(String accountId, int page, int size)
            throws BankAccountNotFoundException;
}
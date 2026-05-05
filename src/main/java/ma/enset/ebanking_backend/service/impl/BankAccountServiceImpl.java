package ma.enset.ebanking_backend.service.impl;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.ebanking_backend.dto.*;
import ma.enset.ebanking_backend.entity.*;
import ma.enset.ebanking_backend.enums.AccountStatus;
import ma.enset.ebanking_backend.enums.OperationType;
import ma.enset.ebanking_backend.exception.*;
import ma.enset.ebanking_backend.mapper.BankAccountMapper;
import ma.enset.ebanking_backend.repository.*;
import ma.enset.ebanking_backend.service.BankAccountService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author ELHAID Yousef
 */
@Service
@Transactional
@AllArgsConstructor
@Slf4j
public class BankAccountServiceImpl implements BankAccountService {

    private final CustomerRepository customerRepository;
    private final BankAccountRepository bankAccountRepository;
    private final AccountOperationRepository accountOperationRepository;
    private final BankAccountMapper mapper;

    // ─── Customer ─────────────────────────────────────────────

    @Override
    public CustomerDTO saveCustomer(CustomerDTO customerDTO) {
        log.info("Saving new customer: {}", customerDTO.getName());
        Customer customer = mapper.fromCustomerDTO(customerDTO);
        customer.setId(null); // ← add this line
        Customer savedCustomer = customerRepository.save(customer);
        return mapper.fromCustomer(savedCustomer);
    }

    @Override
    public CustomerDTO getCustomer(Long customerId) throws CustomerNotFoundException {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer with id " + customerId + " not found"
                ));
        return mapper.fromCustomer(customer);
    }

    @Override
    public CustomerDTO updateCustomer(CustomerDTO customerDTO) throws CustomerNotFoundException {
        getCustomer(customerDTO.getId());
        log.info("Updating customer: {}", customerDTO.getName());
        Customer customer = mapper.fromCustomerDTO(customerDTO);
        Customer savedCustomer = customerRepository.save(customer);
        return mapper.fromCustomer(savedCustomer);
    }

    @Override
    public void deleteCustomer(Long customerId) throws CustomerNotFoundException {
        getCustomer(customerId);
        log.info("Deleting customer with id: {}", customerId);
        customerRepository.deleteById(customerId);
    }

    @Override
    public List<CustomerDTO> listCustomers() {
        return customerRepository.findAll()
                .stream()
                .map(mapper::fromCustomer)
                .collect(Collectors.toList());
    }

    @Override
    public List<CustomerDTO> searchCustomers(String keyword) {
        return customerRepository.searchCustomers("%" + keyword + "%")
                .stream()
                .map(mapper::fromCustomer)
                .collect(Collectors.toList());
    }

    // ─── Bank Account ─────────────────────────────────────────

    @Override
    public CurrentBankAccountDTO saveCurrentBankAccount(
            double initialBalance,
            double overDraft,
            Long customerId
    ) throws CustomerNotFoundException {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer with id " + customerId + " not found"
                ));

        CurrentAccount currentAccount = new CurrentAccount();
        currentAccount.setId(UUID.randomUUID().toString());
        currentAccount.setCreatedAt(new Date());
        currentAccount.setBalance(initialBalance);
        currentAccount.setStatus(AccountStatus.CREATED);
        currentAccount.setCurrency("MAD");
        currentAccount.setOverDraft(overDraft);
        currentAccount.setCustomer(customer);

        CurrentAccount saved = bankAccountRepository.save(currentAccount);
        log.info("Current account created: {}", saved.getId());
        return mapper.fromCurrentBankAccount(saved);
    }

    @Override
    public SavingBankAccountDTO saveSavingBankAccount(
            double initialBalance,
            double interestRate,
            Long customerId
    ) throws CustomerNotFoundException {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer with id " + customerId + " not found"
                ));

        SavingAccount savingAccount = new SavingAccount();
        savingAccount.setId(UUID.randomUUID().toString());
        savingAccount.setCreatedAt(new Date());
        savingAccount.setBalance(initialBalance);
        savingAccount.setStatus(AccountStatus.CREATED);
        savingAccount.setCurrency("MAD");
        savingAccount.setInterestRate(interestRate);
        savingAccount.setCustomer(customer);

        SavingAccount saved = bankAccountRepository.save(savingAccount);
        log.info("Saving account created: {}", saved.getId());
        return mapper.fromSavingBankAccount(saved);
    }

    @Override
    public BankAccountDTO getBankAccount(String accountId) throws BankAccountNotFoundException {
        BankAccount bankAccount = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException(
                        "Bank account with id " + accountId + " not found"
                ));
        if (bankAccount instanceof SavingAccount savingAccount) {
            return mapper.fromSavingBankAccount(savingAccount);
        } else {
            return mapper.fromCurrentBankAccount((CurrentAccount) bankAccount);
        }
    }

    @Override
    public List<BankAccountDTO> bankAccountList() {
        return bankAccountRepository.findAll()
                .stream()
                .map(account -> {
                    if (account instanceof SavingAccount savingAccount) {
                        return (BankAccountDTO) mapper.fromSavingBankAccount(savingAccount);
                    } else {
                        return (BankAccountDTO) mapper.fromCurrentBankAccount(
                                (CurrentAccount) account
                        );
                    }
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<BankAccountDTO> getCustomerAccounts(Long customerId)
            throws CustomerNotFoundException {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer with id " + customerId + " not found"
                ));

        return bankAccountRepository.findByCustomer(customer)
                .stream()
                .map(account -> {
                    if (account instanceof SavingAccount savingAccount) {
                        return (BankAccountDTO) mapper.fromSavingBankAccount(savingAccount);
                    } else {
                        return (BankAccountDTO) mapper.fromCurrentBankAccount(
                                (CurrentAccount) account
                        );
                    }
                })
                .collect(Collectors.toList());
    }

    // ─── Operations ───────────────────────────────────────────

    @Override
    public void debit(String accountId, double amount, String description)
            throws BankAccountNotFoundException, BalanceNotSufficientException {

        BankAccount bankAccount = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException(
                        "Bank account with id " + accountId + " not found"
                ));

        if (bankAccount.getBalance() < amount)
            throw new BalanceNotSufficientException(
                    "Balance not sufficient. Available: " + bankAccount.getBalance()
            );

        AccountOperation operation = new AccountOperation();
        operation.setType(OperationType.DEBIT);
        operation.setAmount(amount);
        operation.setDescription(description);
        operation.setOperationDate(new Date());
        operation.setBankAccount(bankAccount);
        accountOperationRepository.save(operation);

        bankAccount.setBalance(bankAccount.getBalance() - amount);
        bankAccountRepository.save(bankAccount);
        log.info("Debit of {} from account {}", amount, accountId);
    }

    @Override
    public void credit(String accountId, double amount, String description)
            throws BankAccountNotFoundException {

        BankAccount bankAccount = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException(
                        "Bank account with id " + accountId + " not found"
                ));

        AccountOperation operation = new AccountOperation();
        operation.setType(OperationType.CREDIT);
        operation.setAmount(amount);
        operation.setDescription(description);
        operation.setOperationDate(new Date());
        operation.setBankAccount(bankAccount);
        accountOperationRepository.save(operation);

        bankAccount.setBalance(bankAccount.getBalance() + amount);
        bankAccountRepository.save(bankAccount);
        log.info("Credit of {} to account {}", amount, accountId);
    }

    @Override
    public void transfer(String accountIdSource, String accountIdDestination, double amount)
            throws BankAccountNotFoundException, BalanceNotSufficientException {

        log.info("Transfer of {} from {} to {}", amount, accountIdSource, accountIdDestination);
        debit(accountIdSource, amount, "Transfer to " + accountIdDestination);
        credit(accountIdDestination, amount, "Transfer from " + accountIdSource);
    }

    // ─── History ──────────────────────────────────────────────

    @Override
    public List<AccountOperationDTO> accountHistory(String accountId) {
        return accountOperationRepository
                .findByBankAccountIdOrderByOperationDateDesc(accountId)
                .stream()
                .map(mapper::fromAccountOperation)
                .collect(Collectors.toList());
    }

    @Override
    public AccountHistoryDTO getAccountHistory(String accountId, int page, int size)
            throws BankAccountNotFoundException {

        BankAccount bankAccount = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException(
                        "Bank account with id " + accountId + " not found"
                ));

        Page<AccountOperation> accountOperations = accountOperationRepository
                .findByBankAccountIdOrderByOperationDateDesc(
                        accountId,
                        PageRequest.of(page, size)
                );

        AccountHistoryDTO accountHistoryDTO = new AccountHistoryDTO();
        accountHistoryDTO.setAccountId(bankAccount.getId());
        accountHistoryDTO.setBalance(bankAccount.getBalance());
        accountHistoryDTO.setCurrentPage(page);
        accountHistoryDTO.setPageSize(size);
        accountHistoryDTO.setTotalPages(accountOperations.getTotalPages());
        accountHistoryDTO.setAccountOperationDTOS(
                accountOperations.getContent()
                        .stream()
                        .map(mapper::fromAccountOperation)
                        .collect(Collectors.toList())
        );
        return accountHistoryDTO;
    }
}
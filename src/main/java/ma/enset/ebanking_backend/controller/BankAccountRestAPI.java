package ma.enset.ebanking_backend.controller;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.ebanking_backend.dto.*;
import ma.enset.ebanking_backend.exception.*;
import ma.enset.ebanking_backend.service.BankAccountService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ma.enset.ebanking_backend.dto.CurrentBankAccountDTO;
import ma.enset.ebanking_backend.dto.SavingBankAccountDTO;
import ma.enset.ebanking_backend.exception.CustomerNotFoundException;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

/**
 * @author ELHAID Yousef
 */
@RestController
@RequestMapping("/api/accounts")
@AllArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class BankAccountRestAPI {

    private final BankAccountService bankAccountService;

    @GetMapping
    public List<BankAccountDTO> listAccounts() {
        return bankAccountService.bankAccountList();
    }

    @GetMapping("/{accountId}")
    public BankAccountDTO getBankAccount(@PathVariable String accountId)
            throws BankAccountNotFoundException {
        return bankAccountService.getBankAccount(accountId);
    }

    @GetMapping("/{accountId}/operations")
    public List<AccountOperationDTO> getAccountHistory(
            @PathVariable String accountId) {
        return bankAccountService.accountHistory(accountId);
    }

    @GetMapping("/{accountId}/pageOperations")
    public AccountHistoryDTO getAccountPageHistory(
            @PathVariable String accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size)
            throws BankAccountNotFoundException {
        return bankAccountService.getAccountHistory(accountId, page, size);
    }

    @PostMapping("/debit")
    public DebitDTO debit(@RequestBody DebitDTO debitDTO)
            throws BankAccountNotFoundException, BalanceNotSufficientException {
        bankAccountService.debit(
                debitDTO.getAccountId(),
                debitDTO.getAmount(),
                debitDTO.getDescription()
        );
        return debitDTO;
    }

    @PostMapping("/credit")
    public CreditDTO credit(@RequestBody CreditDTO creditDTO)
            throws BankAccountNotFoundException {
        bankAccountService.credit(
                creditDTO.getAccountId(),
                creditDTO.getAmount(),
                creditDTO.getDescription()
        );
        return creditDTO;
    }

    @PostMapping("/transfer")
    public void transfer(@RequestBody TransferRequestDTO transferRequestDTO)
            throws BankAccountNotFoundException, BalanceNotSufficientException {
        bankAccountService.transfer(
                transferRequestDTO.getAccountSource(),
                transferRequestDTO.getAccountDestination(),
                transferRequestDTO.getAmount()
        );
    }

    @PostMapping("/current")
    @ResponseStatus(HttpStatus.CREATED)
    public CurrentBankAccountDTO saveCurrentAccount(
            @RequestParam double initialBalance,
            @RequestParam double overDraft,
            @RequestParam Long customerId)
            throws CustomerNotFoundException {
        return bankAccountService.saveCurrentBankAccount(
                initialBalance, overDraft, customerId
        );
    }

    @PostMapping("/saving")
    @ResponseStatus(HttpStatus.CREATED)
    public SavingBankAccountDTO saveSavingAccount(
            @RequestParam double initialBalance,
            @RequestParam double interestRate,
            @RequestParam Long customerId)
            throws CustomerNotFoundException {
        return bankAccountService.saveSavingBankAccount(
                initialBalance, interestRate, customerId
        );
    }
}
package ma.enset.ebanking_backend.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import ma.enset.ebanking_backend.enums.AccountStatus;

import java.util.Date;

/**
 * @author ELHAID Yousef
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SavingBankAccountDTO extends BankAccountDTO {
    private String id;
    private double balance;
    private Date createdAt;
    private AccountStatus status;
    private CustomerDTO customerDTO;
    private double interestRate;
}
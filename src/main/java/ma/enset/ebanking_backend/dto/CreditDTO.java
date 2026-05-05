package ma.enset.ebanking_backend.dto;

import lombok.Data;

/**
 * @author ELHAID Yousef
 */
@Data
public class CreditDTO {
    private String accountId;
    private double amount;
    private String description;
}
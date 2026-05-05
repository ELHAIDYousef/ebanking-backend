package ma.enset.ebanking_backend.dto;

import lombok.Data;

/**
 * @author ELHAID Yousef
 */
@Data
public class DebitDTO {
    private String accountId;
    private double amount;
    private String description;
}
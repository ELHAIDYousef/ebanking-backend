package ma.enset.ebanking_backend.dto;

import lombok.Data;

/**
 * @author ELHAID Yousef
 */
@Data
public class TransferRequestDTO {
    private String accountSource;
    private String accountDestination;
    private double amount;
}
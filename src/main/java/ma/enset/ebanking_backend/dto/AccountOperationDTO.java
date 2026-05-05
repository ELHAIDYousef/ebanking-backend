package ma.enset.ebanking_backend.dto;

import lombok.Data;
import ma.enset.ebanking_backend.enums.OperationType;

import java.util.Date;

/**
 * @author ELHAID Yousef
 */
@Data
public class AccountOperationDTO {
    private Long id;
    private Date operationDate;
    private double amount;
    private OperationType type;
    private String description;
}
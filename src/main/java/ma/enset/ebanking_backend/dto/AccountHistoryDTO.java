package ma.enset.ebanking_backend.dto;

import lombok.Data;

import java.util.List;

/**
 * @author ELHAID Yousef
 */
@Data
public class AccountHistoryDTO {
    private String accountId;
    private double balance;
    private int currentPage;
    private int totalPages;
    private int pageSize;
    private List<AccountOperationDTO> accountOperationDTOS;
}
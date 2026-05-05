package ma.enset.ebanking_backend.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.ebanking_backend.dto.BankAccountDTO;
import ma.enset.ebanking_backend.dto.CustomerDTO;
import ma.enset.ebanking_backend.exception.CustomerNotFoundException;
import ma.enset.ebanking_backend.service.BankAccountService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author ELHAID Yousef
 */
@RestController
@RequestMapping("/api/customers")
@AllArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class CustomerRestController {

    private final BankAccountService bankAccountService;

    @GetMapping
    public List<CustomerDTO> listCustomers() {
        return bankAccountService.listCustomers();
    }

    @GetMapping("/search")
    public List<CustomerDTO> searchCustomers(
            @RequestParam(defaultValue = "") String keyword) {
        return bankAccountService.searchCustomers(keyword);
    }

    @GetMapping("/{id}")
    public CustomerDTO getCustomer(@PathVariable Long id)
            throws CustomerNotFoundException {
        return bankAccountService.getCustomer(id);
    }

    @GetMapping("/{customerId}/accounts")
    public List<BankAccountDTO> getCustomerAccounts(
            @PathVariable Long customerId)
            throws CustomerNotFoundException {
        return bankAccountService.getCustomerAccounts(customerId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerDTO saveCustomer(@Valid @RequestBody CustomerDTO customerDTO) {
        return bankAccountService.saveCustomer(customerDTO);
    }

    @PutMapping("/{id}")
    public CustomerDTO updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerDTO customerDTO)
            throws CustomerNotFoundException {
        customerDTO.setId(id);
        return bankAccountService.updateCustomer(customerDTO);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCustomer(@PathVariable Long id)
            throws CustomerNotFoundException {
        bankAccountService.deleteCustomer(id);
    }
}
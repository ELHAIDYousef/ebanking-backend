package ma.enset.ebanking_backend.exception;

/**
 * @author ELHAID Yousef
 */
public class BankAccountNotFoundException extends Exception {
    public BankAccountNotFoundException(String message) {
        super(message);
    }
}
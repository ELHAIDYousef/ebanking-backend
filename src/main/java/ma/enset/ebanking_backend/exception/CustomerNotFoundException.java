package ma.enset.ebanking_backend.exception;

/**
 * @author ELHAID Yousef
 */
public class CustomerNotFoundException extends Exception {
    public CustomerNotFoundException(String message) {
        super(message);
    }
}
package ma.enset.ebanking_backend.exception;

/**
 * @author ELHAID Yousef
 */
public class BalanceNotSufficientException extends Exception {
    public BalanceNotSufficientException(String message) {
        super(message);
    }
}
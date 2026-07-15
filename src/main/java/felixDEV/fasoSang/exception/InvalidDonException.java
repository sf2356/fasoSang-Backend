package felixDEV.fasoSang.exception;

public class InvalidDonException extends RuntimeException {
    public InvalidDonException(String message) {

        super(message);
    }
    public InvalidDonException(String message, Throwable cause) {
        super(message, cause);
    }
}

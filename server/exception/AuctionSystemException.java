package exception;

public abstract class AuctionSystemException extends RuntimeException {

    private final String errorCode;

    public AuctionSystemException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public AuctionSystemException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() { return errorCode; }

    @Override
    public String toString() {
        return "[" + errorCode + "] " + getMessage();
    }
}


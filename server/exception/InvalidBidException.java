package exception;

public class InvalidBidException extends AuctionSystemException {

    private final double submittedAmount;   // Số tiền người dùng đã gửi
    private final double minimumRequired;   // Số tiền tối thiểu (-1 nếu không áp dụng)

    /** Constructor đầy đủ — dùng khi lỗi liên quan đến số tiền */
    public InvalidBidException(String message,
                               double submittedAmount,
                               double minimumRequired) {
        super(message, "INVALID_BID");
        this.submittedAmount = submittedAmount;
        this.minimumRequired = minimumRequired;
    }

    /** Constructor đơn giản — dùng khi lỗi không liên quan đến số tiền */
    public InvalidBidException(String message) {
        super(message, "INVALID_BID");
        this.submittedAmount = -1;
        this.minimumRequired = -1;
    }

    public double getSubmittedAmount() { return submittedAmount; }
    public double getMinimumRequired() { return minimumRequired; }
}

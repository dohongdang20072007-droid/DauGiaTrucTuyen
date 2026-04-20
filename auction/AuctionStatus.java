package auction;
public enum AuctionStatus {
    OPEN,      // Vừa tạo, chưa bắt đầu
    RUNNING,   // Đang trong thời gian đấu giá
    FINISHED,  // Đã kết thúc thời gian
    CANCELED,  // Bị hủy bởi Admin
    PAID       // Đã thanh toán xong
}

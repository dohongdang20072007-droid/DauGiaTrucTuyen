import java.time.LocalDateTime;

public abstract class User {
    private String id;
    private String username;
    private String password;
    private String role;
    private boolean isActive = true;

    public User(String id, String username, String password, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getId() { return id; }
    public String getPassword() { return password; }
    public boolean isActive() { return isActive; }

    public void setId(String id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }

    public abstract void displayDashboard();
}

class Bidder extends User {
    public Bidder(String id, String username, String password) {
        super(id, username, password, "BIDDER");
    }

    @Override
    public void displayDashboard() {
        System.out.println("Giao diện cho người tham gia đấu giá.");
    }
}

class Seller extends User {
    public Seller(String id, String username, String password) {
        super(id, username, password, "SELLER");
    }

    @Override
    public void displayDashboard() {
        System.out.println("Giao diện cho người bán hàng.");
    }
}

class Admin extends User {
    public Admin(String id, String username, String password) {
        super(id, username, password, "ADMIN");
    }

    public void banUser(User targetUser) {
       if (targetUser != null) {
           targetUser.setActive(false);//Vô hiệu hoá tài khoản
           System.out.println("Đã khoá tài khoản của người dùng: " + targetUser.getId());
       }
       else {
           System.out.println("LỖI: Người dùng không tồn tại.");
       }
    }

    public void cancelAuction(Auction auction) {
        auction.setStatus("CANCELED");
        System.out.println("Đã huỷ phiên đấu gía: " + auction.getAuctionId());
    }

    @Override
    public void displayDashboard() {
        System.out.println("Đang hiển thị bảng điều khiển quản trị hệ thống.");
    }
}
class Auction {//Lớp phiên đấu giá
    private String auctionId;
    private Item item;             // Sản phẩm được đấu giá
    private Seller seller;         // Người bán (Chủ phiên)
    private double currentPrice;   // Giá hiện tại
    private Bidder highestBidder;  // Người đang trả giá cao nhất
    private LocalDateTime endTime; // Thời gian kết thúc
    private String status;         // "OPEN", "CLOSED", "CANCELED"

    public Auction(String auctionId, Item item, Seller seller, double startPrice, LocalDateTime endTime) {
        this.auctionId = auctionId;
        this.item = item;
        this.seller = seller;
        this.currentPrice = startPrice;
        this.endTime = endTime;
        this.status = "OPEN";
    }

    String getAuctionId() { return auctionId; }
    Item getItem() { return item; }
    Seller getSeller() { return seller; }
    double getCurrentPrice() { return currentPrice; }
    Bidder getHightestBidder() { return highestBidder; }
    LocalDateTime getEndTime () { return endTime;}
    String getStatus() { return status; }
    
    // Phương thức để Admin gọi khi cần hủy
    public void setStatus(String status) {
        this.status = status;
    }
}

package user;

public class Admin extends User {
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
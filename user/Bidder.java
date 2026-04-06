package user;

public class Bidder extends User {
    public Bidder(String id, String username, String password) {
        super(id, username, password, "BIDDER");
    }

    @Override
    public void displayDashboard() {
        System.out.println("Giao diện cho người tham gia đấu giá.");
    }
}

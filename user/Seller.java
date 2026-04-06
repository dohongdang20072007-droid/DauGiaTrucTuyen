package user;

public class Seller extends User {
    public Seller(String id, String username, String password) {
        super(id, username, password, "SELLER");
    }

    @Override
    public void displayDashboard() {
        System.out.println("Giao diện cho người bán hàng.");
    }
}

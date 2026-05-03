package model.user;

import shared.enums.Role;

/**
 * Người đăng và quản lý sản phẩm đấu giá.
 */
public class Seller extends User {

    private String storeName;

    public Seller(String username, String passwordHash, String email, String storeName) {
        super(username, passwordHash, email, Role.SELLER);
        this.storeName = storeName;
    }

    public Seller(String id, String username, String passwordHash,
                  String email, boolean active, String storeName) {
        super(id, username, passwordHash, email, Role.SELLER, active);
        this.storeName = storeName;
    }

    public String getStoreName()            { return storeName; }
    public void setStoreName(String name)   { this.storeName = name; touch(); }

    @Override
    public String printInfo() {
        return super.printInfo() + " store=" + storeName;
    }
}

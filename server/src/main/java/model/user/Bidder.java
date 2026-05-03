package model.user;

import shared.enums.Role;

/**
 * Người tham gia đấu giá.
 */
public class Bidder extends User {

    private double balance;

    public Bidder(String username, String passwordHash, String email) {
        super(username, passwordHash, email, Role.BIDDER);
        this.balance = 0.0;
    }

    public Bidder(String id, String username, String passwordHash,
                  String email, boolean active, double balance) {
        super(id, username, passwordHash, email, Role.BIDDER, active);
        this.balance = balance;
    }

    public double getBalance()            { return balance; }
    public void setBalance(double balance){ this.balance = balance; touch(); }

    @Override
    public String printInfo() {
        return super.printInfo() + String.format(" balance=%.2f", balance);
    }
}

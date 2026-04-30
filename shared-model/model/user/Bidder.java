package model.user;

import shared.enums.Role;

public class Bidder extends User {
    public Bidder() {
        this.role = Role.BIDDER;
    }
}
package model.user;

import shared.enums.Role;

public class Seller extends User {
    public Seller() {
        this.role = Role.SELLER;
    }
}
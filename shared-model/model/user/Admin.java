package model.user;

import shared.enums.Role;

public class Admin extends User {
    public Admin() {
        this.role = Role.ADMIN;
    }
}
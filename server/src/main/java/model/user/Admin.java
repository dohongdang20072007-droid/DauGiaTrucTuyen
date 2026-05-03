package model.user;

import shared.enums.Role;

/**
 * Quản trị viên hệ thống.
 */
public class Admin extends User {

    public Admin(String username, String passwordHash, String email) {
        super(username, passwordHash, email, Role.ADMIN);
    }

    public Admin(String id, String username, String passwordHash,
                 String email, boolean active) {
        super(id, username, passwordHash, email, Role.ADMIN, active);
    }

    @Override
    public String printInfo() {
        return super.printInfo() + " [ADMIN]";
    }
}

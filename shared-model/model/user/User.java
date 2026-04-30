package model.user;

import model.base.Entity;
import shared.enums.Role;

public abstract class User extends Entity {
    protected String username;
    protected String password;
    protected String fullName;
    protected Role role;

    // Getter + Setter
}
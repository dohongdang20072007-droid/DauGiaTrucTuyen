package model.user;

import model.base.Entity;
import shared.enums.Role;

/**
 * Abstract class User – áp dụng Abstraction và Encapsulation.
 * Bidder, Seller, Admin kế thừa từ lớp này.
 */
public abstract class User extends Entity {

    private String username;
    private String passwordHash;
    private String email;
    private final Role role;
    private boolean active;

    protected User(String username, String passwordHash, String email, Role role) {
        super();
        this.username     = username;
        this.passwordHash = passwordHash;
        this.email        = email;
        this.role         = role;
        this.active       = true;
    }

    protected User(String id, String username, String passwordHash, String email,
                   Role role, boolean active) {
        super(id);
        this.username     = username;
        this.passwordHash = passwordHash;
        this.email        = email;
        this.role         = role;
        this.active       = active;
    }

    // ── Getters / Setters ──────────────────────────────────────
    public String getUsername()     { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getEmail()        { return email; }
    public Role   getRole()         { return role; }
    public boolean isActive()       { return active; }

    public void setUsername(String username)         { this.username = username; touch(); }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; touch(); }
    public void setEmail(String email)               { this.email = email; touch(); }
    public void setActive(boolean active)            { this.active = active; touch(); }

    @Override
    public String printInfo() {
        return String.format("[%s] id=%s username=%s email=%s active=%b",
                role, getId(), username, email, active);
    }
}

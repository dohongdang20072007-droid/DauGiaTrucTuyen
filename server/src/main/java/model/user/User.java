package model.user;

import enums.Role;
import model.base.Entity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Abstract class User.
 *
 * Một account có thể có nhiều quyền nghiệp vụ cùng lúc, ví dụ BIDDER + SELLER.
 * Vẫn giữ cây kế thừa Bidder/Seller/Admin để đúng yêu cầu OOP của bài lớn,
 * nhưng quyền thực tế được kiểm tra bằng roles thay vì chỉ một field role.
 */
public abstract class User extends Entity {

    private String username;
    private String passwordHash;
    private String email;
    private final Set<Role> roles = EnumSet.noneOf(Role.class);
    private boolean active;

    protected User(String username, String passwordHash, String email, Role primaryRole) {
        super();
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.active = true;
        addRole(primaryRole == null ? Role.BIDDER : primaryRole);
    }

    protected User(String id, String username, String passwordHash, String email,
                   Role primaryRole, boolean active) {
        super(id);
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.active = active;
        addRole(primaryRole == null ? Role.BIDDER : primaryRole);
    }

    protected User(String id, String username, String passwordHash, String email,
                   Collection<Role> roles, boolean active) {
        super(id);
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.active = active;
        setRoles(roles);
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getEmail() {
        return email;
    }

    /**
     * Role chính để tương thích với code cũ.
     * ADMIN ưu tiên cao nhất, sau đó SELLER, cuối cùng BIDDER.
     */
    public Role getRole() {
        if (roles.contains(Role.ADMIN)) {
            return Role.ADMIN;
        }
        if (roles.contains(Role.SELLER)) {
            return Role.SELLER;
        }
        return Role.BIDDER;
    }

    public List<Role> getRoles() {
        return new ArrayList<>(roles);
    }

    public boolean hasRole(Role role) {
        return role != null && roles.contains(role);
    }

    public boolean isBidder() {
        return hasRole(Role.BIDDER);
    }

    public boolean isSeller() {
        return hasRole(Role.SELLER);
    }

    public boolean isAdmin() {
        return hasRole(Role.ADMIN);
    }

    public boolean isActive() {
        return active;
    }

    public void setUsername(String username) {
        this.username = username;
        touch();
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
        touch();
    }

    public void setEmail(String email) {
        this.email = email;
        touch();
    }

    public void setActive(boolean active) {
        this.active = active;
        touch();
    }

    public void addRole(Role role) {
        if (role != null) {
            roles.add(role);
            touch();
        }
    }

    public void removeRole(Role role) {
        if (role != null && role != Role.BIDDER) {
            roles.remove(role);
            touch();
        }
        if (roles.isEmpty()) {
            roles.add(Role.BIDDER);
        }
    }

    public void setRoles(Collection<Role> newRoles) {
        roles.clear();
        if (newRoles != null) {
            for (Role role : newRoles) {
                if (role != null) {
                    roles.add(role);
                }
            }
        }
        if (roles.isEmpty()) {
            roles.add(Role.BIDDER);
        }
        touch();
    }

    @Override
    public String printInfo() {
        return String.format("roles=%s id=%s username=%s email=%s active=%b",
                roles, getId(), username, email, active);
    }
}

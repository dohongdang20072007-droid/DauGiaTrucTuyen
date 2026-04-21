package user;

public class Admin extends User {
    public Admin(String id, String username, String passwordHash) {
        super(id, username, passwordHash, Role.ADMIN);
    }
}

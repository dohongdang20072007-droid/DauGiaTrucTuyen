package user;

public class Admin extends User {
    public Admin(String id, String username, String password) {
        super(id, username, passwordHash, Role.ADMIN);
    }
}

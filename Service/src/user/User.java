package user;
import entity.Entity;

public abstract class User extends Entity {
        private String username;
        private String passwordHash;
        private boolean isActive = true;
        private Role role;

        public User(String id, String username, String passwordHash, Role role) {
            super(id);
            this.username = username;
            this.passwordHash = passwordHash;
            this.role = role;
        }

        public String getUsername() { return username; }
        public String getPasswordHash() { return passwordHash; }
        public Role getRole() { return role; }
        public String getId() { return getId(); }
        public boolean isActive() { return isActive; }

        public void setId(String id) { this.setId(id); }
        public void setUsername(String username) { this.username = username; }
        public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
        public void activate() {
           this.isActive = true;
        }  
        public void deactivate() {
           this.isActive = false;
        }

}

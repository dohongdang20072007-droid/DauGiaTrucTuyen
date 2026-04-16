package user;

public abstract class User {
        private String id;
        private String username;
        private String passwordHash;
        private Role role;
        private boolean isActive = true;

        public User(String id, String username, String passwordHash, Role role) {
            this.id = id;
            this.username = username;
            this.passwordHash = passwordHash;
            this.role = role;
        }

        public String getUsername() { return username; }
        public Role getRole() { return role; }
        public String getId() { return id; }
        public boolean isActive() { return isActive; }

        public void setId(String id) { this.id = id; }
        public void setUsername(String username) { this.username = username; }
        public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
        public void activate() {
           this.isActive = true;
        }  
        public void deaactivate() {
           this.isActive = false;
        }

}

package user;

public abstract class User {
        private String id;
        private String username;
        private String password;
        private String role;
        private boolean isActive = true;

        public User(String id, String username, String password, String role) {
            this.id = id;
            this.username = username;
            this.password = password;
            this.role = role;
        }

        public String getUsername() { return username; }
        public String getRole() { return role; }
        public String getId() { return id; }
        public String getPassword() { return password; }
        public boolean isActive() { return isActive; }

        public void setId(String id) { this.id = id; }
        public void setUsername(String username) { this.username = username; }
        public void setPassword(String password) { this.password = password; }
        public void setActive(boolean active) { this.isActive = active; }

        public abstract void displayDashboard();
    }

}

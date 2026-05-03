package model;

import javafx.beans.property.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserModel {

    private final StringProperty id       = new SimpleStringProperty();
    private final StringProperty username = new SimpleStringProperty();
    private final StringProperty email    = new SimpleStringProperty();
    private final StringProperty role     = new SimpleStringProperty();

    public UserModel() {}

    public UserModel(String id, String username, String email, String role) {
        this.id.set(id);
        this.username.set(username);
        this.email.set(email);
        this.role.set(role);
    }

    // ── Getters / setters ────────────────────────────────────────────────────
    public String getId()       { return id.get(); }
    public void setId(String v) { id.set(v); }
    public StringProperty idProperty() { return id; }

    public String getUsername()       { return username.get(); }
    public void setUsername(String v) { username.set(v); }
    public StringProperty usernameProperty() { return username; }

    public String getEmail()       { return email.get(); }
    public void setEmail(String v) { email.set(v); }
    public StringProperty emailProperty() { return email; }

    public String getRole()       { return role.get(); }
    public void setRole(String v) { role.set(v); }
    public StringProperty roleProperty() { return role; }


}

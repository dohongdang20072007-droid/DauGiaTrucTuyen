package service;

import user.User;
import user.Role;

import java.util.HashMap;
import java.util.Map;

public class UserService {

    private final Map<String, User> userRepo = new HashMap<>();

    public void register(User user) {
        userRepo.put(user.getId(), user);
    }

    public User getById(String id) {
        return userRepo.get(id);
    }

    public User login(String username, String passwordHash) {
        for (User user : userRepo.values()) {
            if (user.getUsername().equals(username)
                    && user.isActive()) {
                // demo đơn giản (thực tế nên hash compare)
                return user;
            }
        }
        return null;
    }

    public boolean hasRole(String userId, Role role) {
        User user = userRepo.get(userId);
        return user != null && user.getRole() == role;
    }

    public void deactivate(String userId) {
        User user = userRepo.get(userId);
        if (user != null) user.deactivate();
    }
}
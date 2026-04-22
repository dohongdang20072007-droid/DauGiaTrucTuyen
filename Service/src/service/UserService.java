package service;

import user.User;
import user.Role;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

public class UserService {

    // lưu theo id
    private final Map<String, User> userRepo = new HashMap<>();

    // lưu theo username (để login nhanh)
    private final Map<String, User> usernameIndex = new HashMap<>();

    // đăng ký
    public void register(User user) {
        if (user == null || user.getId() == null || user.getUsername() == null) {
            throw new IllegalArgumentException("User không hợp lệ");
        }

        if (userRepo.containsKey(user.getId())) {
            throw new IllegalArgumentException("ID đã tồn tại");
        }

        if (usernameIndex.containsKey(user.getUsername())) {
            throw new IllegalArgumentException("Username đã tồn tại");
        }

        userRepo.put(user.getId(), user);
        usernameIndex.put(user.getUsername(), user);
    }

    // tìm theo id
    public User getById(String id) {
        User user = userRepo.get(id);

        if (user == null) {
            throw new NoSuchElementException("Không tìm thấy user");
        }

        return user;
    }

    // login chuẩn
    public User login(String username, String passwordHash) {

        if (username == null || passwordHash == null) {
            throw new IllegalArgumentException("Thiếu thông tin đăng nhập");
        }

        User user = usernameIndex.get(username);

        if (user == null || !user.isActive()) {
            return null;
        }

        // check password
        if (!user.getPasswordHash().equals(passwordHash)) {
            return null;
        }

        return user;
    }

    // kiểm tra role
    public boolean hasRole(String userId, Role role) {
        User user = userRepo.get(userId);
        return user != null && user.getRole() == role;
    }

    // khóa tài khoản
    public void deactivate(String userId) {
        User user = userRepo.get(userId);

        if (user == null) {
            throw new NoSuchElementException("Không tìm thấy user");
        }

        user.deactivate();
    }
}
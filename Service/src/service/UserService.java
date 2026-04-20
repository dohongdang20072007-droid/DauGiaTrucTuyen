package service;

import user.User;
import user.Role;

import java.util.HashMap;
import java.util.Map;

/*
 * UserService: quản lý người dùng trong hệ thống
 * (đăng ký, đăng nhập, phân quyền, vô hiệu hóa tài khoản)
 */
public class UserService {

    // Lưu trữ user theo id (demo in-memory, chưa dùng database)
    private final Map<String, User> userRepo = new HashMap<>();


   //Đăng ký user mới vào hệ thống
    public void register(User user) {
        userRepo.put(user.getId(), user);
    }

//tim user theo id
    public User getById(String id) {
        return userRepo.get(id);
    }

//đăng nhập
    public User login(String username, String passwordHash) {
        for (User user : userRepo.values()) {

            // kiểm tra username + trạng thái active
            if (user.getUsername().equals(username)
                    && user.isActive()) {
                return user;
            }
        }
        return null;
    }

//kiem tra quyền của user
    public boolean hasRole(String userId, Role role) {
        User user = userRepo.get(userId);
        return user != null && user.getRole() == role;
    }

//khoa tai khoản của user
    public void deactivate(String userId) {
        User user = userRepo.get(userId);
        if (user != null) {
            user.deactivate();
        }
    }
}
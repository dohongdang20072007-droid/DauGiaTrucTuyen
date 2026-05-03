package service;

import exception.UserNotFoundException;
import model.user.Admin;
import model.user.Bidder;
import model.user.Seller;
import model.user.User;
import repository.UserRepository;
import shared.dto.UserDTO;
import shared.enums.Role;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Logic đăng ký, đăng nhập, kiểm tra vai trò.
 */
public class UserService {

    private final UserRepository userRepo;

    public UserService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public UserDTO register(String username, String password, String email, Role role,
                            String extraParam) throws SQLException {
        if (userRepo.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username đã tồn tại: " + username);
        }
        String hash = hashPassword(password);
        User user   = switch (role) {
            case BIDDER -> new Bidder(username, hash, email);
            case SELLER -> new Seller(username, hash, email, extraParam != null ? extraParam : "My Store");
            case ADMIN  -> new Admin(username, hash, email);
        };
        userRepo.save(user);
        return toDTO(user);
    }

    public UserDTO login(String username, String password) throws SQLException {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Không tìm thấy user: " + username));
        if (!user.getPasswordHash().equals(hashPassword(password))) {
            throw new IllegalArgumentException("Sai mật khẩu.");
        }
        if (!user.isActive()) {
            throw new IllegalArgumentException("Tài khoản đã bị vô hiệu hóa.");
        }
        return toDTO(user);
    }

    public List<UserDTO> getAllUsers() throws SQLException {
        return userRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public UserDTO getUserById(String id) throws SQLException {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Không tìm thấy user: " + id));
        return toDTO(user);
    }

    public void deactivateUser(String id) throws SQLException {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Không tìm thấy user: " + id));
        user.setActive(false);
        userRepo.update(user);
    }

    // ── Helpers ───────────────────────────────────────────────

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    private UserDTO toDTO(User user) {
        return new UserDTO(user.getId(), user.getUsername(), user.getEmail(),
                user.getRole(), user.isActive());
    }
}

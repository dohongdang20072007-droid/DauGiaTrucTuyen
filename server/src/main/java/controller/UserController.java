package controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import service.UserService;
import shared.enums.Role;
import util.JsonUtil;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class UserController implements HttpHandler {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        addCorsHeaders(exchange);

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            if ("POST".equalsIgnoreCase(method) && path.endsWith("/users/login")) {
                handleLogin(exchange);

            } else if ("POST".equalsIgnoreCase(method) && path.endsWith("/users/register")) {
                handleRegister(exchange);

            } else {
                sendJson(exchange, 404, Map.of("error", "Not Found"));
            }

        } catch (Exception e) {
            sendJson(exchange, 400, Map.of("error", readableError(e)));
        }
    }

    @SuppressWarnings("unchecked")
    private void handleLogin(HttpExchange exchange) throws Exception {
        String body = readBody(exchange);
        Map<String, Object> req = JsonUtil.fromJson(body, Map.class);

        String username = getString(req, "username");
        String password = getString(req, "password");

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Missing username.");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Missing password.");
        }

        Object user = userService.login(username, password);
        sendJson(exchange, 200, user);
    }

    @SuppressWarnings("unchecked")
    private void handleRegister(HttpExchange exchange) throws Exception {
        String body = readBody(exchange);
        Map<String, Object> req = JsonUtil.fromJson(body, Map.class);

        String username = getString(req, "username");
        String password = getString(req, "password");
        String email = getString(req, "email");
        String roleText = getString(req, "role");
        String extraParam = getString(req, "extraParam");

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Missing username.");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Missing password.");
        }

        if (email == null || email.isBlank()) {
            email = username + "@auction.local";
        }

        Role role = parseRole(roleText);

        if (extraParam == null || extraParam.isBlank()) {
            if (role == Role.SELLER) {
                extraParam = username + " Store";
            } else {
                extraParam = username;
            }
        }

        Object user = userService.register(
                username,
                password,
                email,
                role,
                extraParam
        );

        sendJson(exchange, 201, user);
    }

    private Role parseRole(String roleText) {
        if (roleText == null || roleText.isBlank()) {
            return Role.BIDDER;
        }

        try {
            return Role.valueOf(roleText.trim().toUpperCase());
        } catch (Exception e) {
            return Role.BIDDER;
        }
    }

    private String getString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value == null ? null : String.valueOf(value);
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream inputStream = exchange.getRequestBody()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void sendJson(HttpExchange exchange, int status, Object body) throws IOException {
        String json = toJsonSafely(body);
        sendResponse(exchange, status, json);
    }

    private String toJsonSafely(Object object) {
        try {
            return JsonUtil.toJson(object);
        } catch (Exception e) {
            String message = readableError(e).replace("\"", "'");
            return "{\"error\":\"" + message + "\"}";
        }
    }

    private String readableError(Throwable e) {
        if (e == null) {
            return "Có lỗi xảy ra.";
        }

        Throwable current = e;

        while (current != null) {
            if (current.getMessage() != null && !current.getMessage().isBlank()) {
                return current.getMessage();
            }

            current = current.getCause();
        }

        return "Có lỗi xảy ra.";
    }

    private void sendResponse(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }

    private void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }
}
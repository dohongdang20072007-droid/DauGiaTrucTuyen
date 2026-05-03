package service;

import com.fasterxml.jackson.databind.ObjectMapper;
import model.AuctionModel;
import model.UserModel;
import util.JsonUtil;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.List;

/**
 * Singleton HTTP client that communicates with the REST server.
 * All requests include a Bearer token stored in {@link #authToken}.
 */
public class ApiClient {

    private static final String BASE_URL = "http://localhost:8080/api";
    private static ApiClient instance;

    private final HttpClient httpClient;
    private final ObjectMapper mapper = new ObjectMapper();
    private String authToken;

    private ApiClient() {
        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public static synchronized ApiClient getInstance() {
        if (instance == null) instance = new ApiClient();
        return instance;
    }

    // ── Auth ─────────────────────────────────────────────────────────────────

    public UserModel login(String username, String password) throws Exception {
        String body = mapper.writeValueAsString(
                java.util.Map.of("username", username, "password", password));
        String resp = post("/users/login", body);
        var node = mapper.readTree(resp);
        // Server trả về UserDTO trực tiếp, không có token/user wrapper
        authToken = node.has("token") ? node.get("token").asText() : "dummy-token";
        return JsonUtil.fromJson(resp, UserModel.class);
    }

    public void register(String username, String password, String email, String role)
            throws Exception {
        String body = mapper.writeValueAsString(
                java.util.Map.of("username", username, "password", password,
                        "email", email, "role", role));
        post("/users/register", body);
    }

    // ── Users ────────────────────────────────────────────────────────────────

    public List<UserModel> getAllUsers() throws Exception {
        String resp = get("/users");
        return JsonUtil.fromJsonList(resp, UserModel.class);
    }

    public void deleteUser(String userId) throws Exception {
        delete("/users/" + userId);
    }

    // ── HTTP helpers ─────────────────────────────────────────────────────────

    public String get(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .header("Authorization", "Bearer " + authToken)
                .GET().build();
        HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
        checkStatus(resp);
        return resp.body();
    }

    public String post(String path, String jsonBody) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + authToken)
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody)).build();
        HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
        checkStatus(resp);
        return resp.body();
    }

    public String put(String path, String jsonBody) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + authToken)
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody)).build();
        HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
        checkStatus(resp);
        return resp.body();
    }

    public void delete(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .header("Authorization", "Bearer " + authToken)
                .DELETE().build();
        HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
        checkStatus(resp);
    }

    private void checkStatus(HttpResponse<String> resp) throws Exception {
        if (resp.statusCode() >= 400) {
            var node = new ObjectMapper().readTree(resp.body());
            String msg = node.has("message") ? node.get("message").asText() : resp.body();
            throw new RuntimeException(msg);
        }
    }

    public String getAuthToken() { return authToken; }
}

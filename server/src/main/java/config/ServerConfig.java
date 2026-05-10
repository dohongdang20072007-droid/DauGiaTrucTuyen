package config;

/**
 * Cấu hình server: HTTP API port và realtime event port.
 *
 * Lưu ý:
 * - Server hiện dùng SSE, không phải WebSocket thật.
 * - Giữ thêm getWsPort() để MainServer cũ vẫn không lỗi nếu chỗ khác đang gọi.
 */
public class ServerConfig {

    private static ServerConfig instance;

    private final int httpPort;
    private final int realtimePort;

    private ServerConfig() {
        this.httpPort = Integer.parseInt(
                System.getProperty("server.http.port", "8080")
        );

        this.realtimePort = Integer.parseInt(
                System.getProperty("server.realtime.port",
                        System.getProperty("server.ws.port", "8081"))
        );
    }

    public static synchronized ServerConfig getInstance() {
        if (instance == null) {
            instance = new ServerConfig();
        }
        return instance;
    }

    public int getHttpPort() {
        return httpPort;
    }

    public int getRealtimePort() {
        return realtimePort;
    }

    /**
     * Backward compatible: code cũ gọi getWsPort() vẫn chạy.
     */
    public int getWsPort() {
        return realtimePort;
    }
}

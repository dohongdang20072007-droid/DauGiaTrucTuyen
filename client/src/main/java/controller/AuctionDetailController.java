package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.AuctionModel;
import service.ApiClient;
import service.RealtimeClient;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class AuctionDetailController {

    @FXML private Label statusLabel;
    @FXML private Label itemIconLabel;
    @FXML private Label itemTypeLabel;
    @FXML private Label itemNameLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label auctionIdLabel;
    @FXML private Label sellerLabel;
    @FXML private Label startTimeLabel;
    @FXML private Label endTimeLabel;
    @FXML private Label currentPriceLabel;
    @FXML private Label winnerLabel;
    @FXML private Label bidCountLabel;
    @FXML private Label realtimeStatusLabel;
    @FXML private TextField bidAmountField;

    private AuctionModel auction;
    private int bidCount = 0;

    private final ApiClient apiClient = ApiClient.getInstance();
    private final ObjectMapper mapper = new ObjectMapper();

    private final DateTimeFormatter inputFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private final DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    public void initialize() {
        if (bidCountLabel != null) {
            bidCountLabel.setText("0");
        }

        if (realtimeStatusLabel != null) {
            realtimeStatusLabel.setText("Đang chờ dữ liệu phiên đấu giá...");
        }
    }

    public void setAuction(AuctionModel auction) {
        this.auction = auction;
        renderAuction();
        connectRealtime();
    }

    private void renderAuction() {
        if (auction == null) {
            return;
        }

        String itemName = safe(auction.getItemName(), "Phiên đấu giá");
        String itemType = safe(auction.getItemType(), "Online Auction");
        String status = safe(auction.getStatus(), "LIVE");
        String description = safe(auction.getDescription(), "Chưa có mô tả chi tiết cho sản phẩm này.");

        itemNameLabel.setText(itemName);
        itemTypeLabel.setText(itemType);
        itemIconLabel.setText(pickIcon(itemName, itemType));

        descriptionLabel.setText(description);
        auctionIdLabel.setText(safe(auction.getId(), "-"));
        sellerLabel.setText(safe(auction.getSellerId(), "-"));

        statusLabel.setText(displayStatus(status));
        startTimeLabel.setText(formatTime(auction.getStartTime()));
        endTimeLabel.setText(formatTime(auction.getEndTime()));

        currentPriceLabel.setText(formatCurrency(auction.getCurrentPrice()));
        winnerLabel.setText(safe(auction.getCurrentWinner(), "Chưa có"));
    }

    @FXML
    private void handleBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/auction-list.fxml"));

            Scene scene = new Scene(root, 1200, 760);

            var css = getClass().getResource("/css/style.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            Stage stage = (Stage) itemNameLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            showError("Không thể quay lại", readableError(e));
        }
    }

    @FXML
    private void handlePlaceBid() {
        if (auction == null) {
            showError("Không thể đặt giá", "Chưa có thông tin phiên đấu giá.");
            return;
        }

        String rawAmount = bidAmountField.getText() == null ? "" : bidAmountField.getText().trim();

        if (rawAmount.isBlank()) {
            showError("Thiếu số tiền", "Vui lòng nhập số tiền muốn đặt.");
            return;
        }

        double amount;

        try {
            amount = Double.parseDouble(rawAmount.replace(",", "").replace(" ", ""));
        } catch (Exception e) {
            showError("Số tiền không hợp lệ", "Vui lòng chỉ nhập số.");
            return;
        }

        if (amount <= auction.getCurrentPrice()) {
            showError("Giá đặt chưa hợp lệ", "Giá đặt phải cao hơn giá hiện tại.");
            return;
        }

        String bidderId = getCurrentUserId();

        if (bidderId == null || bidderId.isBlank()) {
            showError("Không xác định người dùng", "Vui lòng đăng nhập lại.");
            return;
        }

        try {
            placeBidByApi(auction.getId(), bidderId, amount);

            auction.setCurrentPrice(amount);
            auction.setCurrentWinner(bidderId);
            bidCount++;

            currentPriceLabel.setText(formatCurrency(amount));
            winnerLabel.setText(bidderId);
            bidCountLabel.setText(String.valueOf(bidCount));
            bidAmountField.clear();

            showInfo("Đặt giá thành công", "Giá mới đã được gửi tới server.");

        } catch (Exception e) {
            showError("Đặt giá thất bại", readableError(e));
        }
    }

    @FXML
    private void handleViewBidHistory() {
        if (auction == null) {
            showError("Không thể mở lịch sử bid", "Chưa có thông tin phiên đấu giá.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/bid-history.fxml"));
            Parent root = loader.load();

            BidHistoryController controller = loader.getController();
            controller.setAuction(auction);

            Scene scene = new Scene(root, 1200, 760);

            var css = getClass().getResource("/css/style.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            Stage stage = (Stage) itemNameLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            showError("Không thể mở lịch sử bid", readableError(e));
        }
    }

    private void placeBidByApi(String auctionId, String bidderId, double amount) throws Exception {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("auctionId", auctionId);
        payload.put("bidderId", bidderId);
        payload.put("amount", amount);

        String body = mapper.writeValueAsString(payload);

        apiClient.post("/bids", body);
    }

    private void connectRealtime() {
        if (auction == null || auction.getId() == null || auction.getId().isBlank()) {
            return;
        }

        try {
            RealtimeClient realtimeClient = RealtimeClient.getInstance();

            if (!realtimeClient.isConnected()) {
                realtimeClient.connect();
            }

            realtimeClient.subscribeAuction(auction.getId());

            realtimeClient.onBidUpdate(auction.getId(), update -> Platform.runLater(() -> {
                auction.setCurrentPrice(update.currentPrice());
                auction.setCurrentWinner(update.currentWinner());

                currentPriceLabel.setText(formatCurrency(update.currentPrice()));
                winnerLabel.setText(safe(update.currentWinner(), "Chưa có"));

                bidCount++;
                bidCountLabel.setText(String.valueOf(bidCount));

                realtimeStatusLabel.setText("Đã nhận cập nhật realtime mới nhất.");
            }));

            realtimeStatusLabel.setText("Đang kết nối WebSocket cho phiên " + auction.getId());

        } catch (Exception e) {
            realtimeStatusLabel.setText("Không thể kết nối realtime: " + readableError(e));
        }
    }

    private String getCurrentUserId() {
        try {
            Object user = SessionContext.getCurrentUser();

            if (user == null) {
                return null;
            }

            try {
                Object id = user.getClass().getMethod("getId").invoke(user);
                if (id != null && !String.valueOf(id).isBlank()) {
                    return String.valueOf(id);
                }
            } catch (Exception ignored) {
            }

            try {
                Object username = user.getClass().getMethod("getUsername").invoke(user);
                if (username != null && !String.valueOf(username).isBlank()) {
                    return String.valueOf(username);
                }
            } catch (Exception ignored) {
            }

        } catch (Exception ignored) {
        }

        return null;
    }

    private String formatCurrency(double value) {
        NumberFormat format = NumberFormat.getInstance(new Locale("vi", "VN"));
        return format.format(value) + " VND";
    }

    private String formatTime(String raw) {
        if (raw == null || raw.isBlank()) {
            return "Chưa cập nhật";
        }

        try {
            LocalDateTime time = LocalDateTime.parse(raw, inputFormatter);
            return time.format(displayFormatter);
        } catch (Exception e) {
            return raw;
        }
    }

    private String pickIcon(String itemName, String itemType) {
        String text = (itemName + " " + itemType).toLowerCase();

        if (text.contains("iphone") || text.contains("phone") || text.contains("điện thoại")) {
            return "📱";
        }

        if (text.contains("macbook") || text.contains("laptop")) {
            return "💻";
        }

        if (text.contains("airpods") || text.contains("tai nghe")) {
            return "🎧";
        }

        if (text.contains("watch") || text.contains("đồng hồ")) {
            return "⌚";
        }

        if (text.contains("vehicle") || text.contains("xe")) {
            return "🚗";
        }

        if (text.contains("art") || text.contains("tranh")) {
            return "🖼";
        }

        return "🏷";
    }

    private String displayStatus(String status) {
        if (status == null) {
            return "LIVE";
        }

        return switch (status.trim().toUpperCase()) {
            case "LIVE", "RUNNING", "OPEN" -> "Đang diễn ra";
            case "UPCOMING" -> "Sắp mở";
            case "ENDED", "FINISHED" -> "Đã kết thúc";
            case "CANCELED", "CANCELLED" -> "Đã hủy";
            default -> status;
        };
    }

    private String safe(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private String readableError(Exception e) {
        if (e == null) {
            return "Có lỗi xảy ra.";
        }

        Throwable cause = e.getCause();

        while (cause != null) {
            if (cause.getMessage() != null && !cause.getMessage().isBlank()) {
                return cause.getMessage();
            }

            cause = cause.getCause();
        }

        if (e.getMessage() != null && !e.getMessage().isBlank()) {
            return e.getMessage();
        }

        return "Có lỗi xảy ra.";
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(title);
        alert.setContentText(message == null || message.isBlank() ? "Có lỗi xảy ra." : message);
        alert.showAndWait();
    }
}
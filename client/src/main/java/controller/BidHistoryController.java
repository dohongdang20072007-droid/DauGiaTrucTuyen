package controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import model.AuctionModel;
import service.ApiClient;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class BidHistoryController {

    @FXML private Label subtitleLabel;
    @FXML private Label itemNameLabel;
    @FXML private Label currentPriceLabel;
    @FXML private Label totalBidLabel;
    @FXML private Label statusLabel;

    @FXML private TableView<BidHistoryRow> bidTable;
    @FXML private TableColumn<BidHistoryRow, String> bidderColumn;
    @FXML private TableColumn<BidHistoryRow, String> amountColumn;
    @FXML private TableColumn<BidHistoryRow, String> timeColumn;
    @FXML private TableColumn<BidHistoryRow, String> statusColumn;

    private final ObservableList<BidHistoryRow> rows = FXCollections.observableArrayList();
    private final ApiClient apiClient = ApiClient.getInstance();
    private final ObjectMapper mapper = new ObjectMapper();

    private AuctionModel auction;

    @FXML
    public void initialize() {
        bidderColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().bidder()));
        amountColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().amount()));
        timeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().time()));
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().status()));

        bidTable.setItems(rows);
    }

    public void setAuction(AuctionModel auction) {
        this.auction = auction;

        itemNameLabel.setText(safe(auction.getItemName(), "Phiên đấu giá"));
        currentPriceLabel.setText(formatCurrency(auction.getCurrentPrice()));
        statusLabel.setText(displayStatus(auction.getStatus()));
        subtitleLabel.setText("Phiên: " + safe(auction.getId(), "-"));

        loadBidHistory();
    }

    @FXML
    private void handleRefresh() {
        loadBidHistory();
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auction-detail.fxml"));
            Parent root = loader.load();

            AuctionDetailController controller = loader.getController();
            controller.setAuction(auction);

            Scene scene = new Scene(root, 1200, 760);

            var css = getClass().getResource("/css/style.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            Stage stage = (Stage) bidTable.getScene().getWindow();
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            showError("Không thể quay lại", readableError(e));
        }
    }

    private void loadBidHistory() {
        rows.clear();

        if (auction == null || auction.getId() == null || auction.getId().isBlank()) {
            totalBidLabel.setText("0");
            return;
        }

        try {
            String response = tryGetBidHistory(auction.getId());
            JsonNode root = mapper.readTree(response);

            if (root.isArray()) {
                for (JsonNode node : root) {
                    rows.add(parseRow(node));
                }
            } else if (root.has("data") && root.get("data").isArray()) {
                for (JsonNode node : root.get("data")) {
                    rows.add(parseRow(node));
                }
            }

            totalBidLabel.setText(String.valueOf(rows.size()));

        } catch (Exception e) {
            // Không làm vỡ màn hình nếu server chưa có API lịch sử bid.
            totalBidLabel.setText("0");
            showError(
                    "Chưa tải được lịch sử bid",
                    "Server có thể chưa có API lịch sử bid cho phiên này.\n" + readableError(e)
            );
        }
    }

    private String tryGetBidHistory(String auctionId) throws Exception {
        try {
            return apiClient.get("/bids?auctionId=" + auctionId);
        } catch (Exception ignored) {
        }

        try {
            return apiClient.get("/bids/history?auctionId=" + auctionId);
        } catch (Exception ignored) {
        }

        return apiClient.get("/auctions/" + auctionId + "/bids");
    }

    private BidHistoryRow parseRow(JsonNode node) {
        String bidder = firstText(node, "bidderId", "userId", "bidder", "username", "currentWinner");
        String amountRaw = firstText(node, "amount", "bidAmount", "price", "currentPrice");
        String timeRaw = firstText(node, "createdAt", "created_at", "time", "timestamp", "bidTime");
        String status = firstText(node, "status");

        double amount = 0;
        try {
            amount = Double.parseDouble(amountRaw);
        } catch (Exception ignored) {
        }

        return new BidHistoryRow(
                safe(bidder, "-"),
                amount > 0 ? formatCurrency(amount) : safe(amountRaw, "-"),
                formatTime(timeRaw),
                status == null || status.isBlank() ? "Hợp lệ" : status
        );
    }

    private String firstText(JsonNode node, String... fields) {
        for (String field : fields) {
            JsonNode value = node.get(field);

            if (value != null && !value.isNull()) {
                return value.asText();
            }
        }

        return "";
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
            return LocalDateTime
                    .parse(raw)
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        } catch (Exception e) {
            return raw;
        }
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

        if (e.getMessage() != null && !e.getMessage().isBlank()) {
            return e.getMessage();
        }

        return "Có lỗi xảy ra.";
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public record BidHistoryRow(
            String bidder,
            String amount,
            String time,
            String status
    ) {
    }
}
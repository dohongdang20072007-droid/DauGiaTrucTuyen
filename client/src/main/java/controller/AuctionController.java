package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.AuctionModel;
import service.AuctionService;

import java.lang.reflect.Method;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import util.LocalImageStore;


public class AuctionController {

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> statusFilter;

    @FXML
    private TilePane auctionTilePane;

    @FXML
    private Label resultCountLabel;

    @FXML
    private Label liveCountLabel;

    @FXML
    private Label upcomingCountLabel;

    @FXML
    private Label endedCountLabel;

    @FXML
    private StackPane emptyStatePane;

    private final AuctionService auctionService = new AuctionService();
    private final ObservableList<AuctionModel> allAuctions = FXCollections.observableArrayList();

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    public void initialize() {
        statusFilter.setItems(FXCollections.observableArrayList(
                "Tất cả",
                "LIVE",
                "UPCOMING",
                "ENDED"
        ));
        statusFilter.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        statusFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        loadAuctions();
    }

    @FXML
    private void handleSearch() {
        applyFilters();
    }

    @FXML
    private void handleRefresh() {
        loadAuctions();
    }

    private void loadAuctions() {
        try {
            List<AuctionModel> data = auctionService.getAllAuctions();
            allAuctions.setAll(data);
            updateSummaryCards();
            applyFilters();
        } catch (Exception e) {
            allAuctions.clear();
            updateSummaryCards();
            renderCards(List.of());
            showError("Không thể tải danh sách đấu giá", e.getMessage());
        }
    }

    private void updateSummaryCards() {
        long live = allAuctions.stream().filter(a -> "LIVE".equals(normalizeStatus(getStatus(a)))).count();
        long upcoming = allAuctions.stream().filter(a -> "UPCOMING".equals(normalizeStatus(getStatus(a)))).count();
        long ended = allAuctions.stream().filter(a -> "ENDED".equals(normalizeStatus(getStatus(a)))).count();

        liveCountLabel.setText(String.valueOf(live));
        upcomingCountLabel.setText(String.valueOf(upcoming));
        endedCountLabel.setText(String.valueOf(ended));
    }

    private void applyFilters() {
        String keyword = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String selectedStatus = statusFilter.getValue() == null ? "Tất cả" : statusFilter.getValue();

        List<AuctionModel> filtered = allAuctions.stream()
                .filter(auction -> matchesKeyword(auction, keyword))
                .filter(auction -> matchesStatus(auction, selectedStatus))
                .collect(Collectors.toList());

        resultCountLabel.setText(filtered.size() + " phiên đấu giá");
        renderCards(filtered);
    }

    private boolean matchesKeyword(AuctionModel auction, String keyword) {
        if (keyword.isBlank()) {
            return true;
        }

        String haystack = (
                getTitle(auction) + " " +
                        getCategory(auction) + " " +
                        getStatus(auction)
        ).toLowerCase();

        return haystack.contains(keyword);
    }

    private boolean matchesStatus(AuctionModel auction, String selectedStatus) {
        if (selectedStatus == null || "Tất cả".equalsIgnoreCase(selectedStatus)) {
            return true;
        }
        return normalizeStatus(getStatus(auction)).equalsIgnoreCase(selectedStatus);
    }

    private void renderCards(List<AuctionModel> auctions) {
        auctionTilePane.getChildren().clear();

        boolean empty = auctions == null || auctions.isEmpty();
        emptyStatePane.setManaged(empty);
        emptyStatePane.setVisible(empty);

        if (empty) {
            return;
        }

        for (AuctionModel auction : auctions) {
            auctionTilePane.getChildren().add(createAuctionCard(auction));
        }
    }

    private VBox createAuctionCard(AuctionModel auction) {
        VBox card = new VBox();
        card.getStyleClass().add("auction-card");
        card.setPrefWidth(360);
        card.setFillWidth(true);

        StackPane mediaPane = new StackPane();
        mediaPane.getStyleClass().add("auction-card-media");
        mediaPane.setPrefHeight(170);

        Image image = loadAuctionImage(auction);

        if (image != null) {
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(360);
            imageView.setFitHeight(170);
            imageView.setPreserveRatio(false);
            imageView.setSmooth(true);
            mediaPane.getChildren().add(imageView);
        } else {
            mediaPane.getStyleClass().add(pickMediaStyle(getTitle(auction)));
            Label icon = new Label(pickIcon(getTitle(auction)));
            icon.getStyleClass().add("media-icon");
            mediaPane.getChildren().add(icon);
        }

        Label categoryText = new Label(getCategory(auction).isBlank() ? "Online Auction" : getCategory(auction));
        categoryText.getStyleClass().add("media-pill-text");

        StackPane categoryBadge = new StackPane(categoryText);
        categoryBadge.getStyleClass().add("media-pill");
        StackPane.setAlignment(categoryBadge, Pos.TOP_LEFT);
        StackPane.setMargin(categoryBadge, new Insets(14, 0, 0, 14));

        Label heart = new Label("♡");
        heart.getStyleClass().add("card-heart");
        StackPane.setAlignment(heart, Pos.TOP_RIGHT);
        StackPane.setMargin(heart, new Insets(12, 14, 0, 0));

        mediaPane.getChildren().addAll(categoryBadge, heart);

        VBox body = new VBox(12);
        body.getStyleClass().add("card-body");

        Label title = new Label(getTitle(auction));
        title.getStyleClass().add("card-title");
        title.setWrapText(true);

        Label subTitle = new Label("Mã phiên: " + getAuctionId(auction));
        subTitle.getStyleClass().add("card-subtitle");

        VBox priceBox = new VBox(4);
        Label priceLabel = new Label("Giá hiện tại");
        priceLabel.getStyleClass().add("price-label");

        Label priceValue = new Label(formatCurrency(getCurrentPrice(auction)));
        priceValue.getStyleClass().add("price-value");
        priceBox.getChildren().addAll(priceLabel, priceValue);

        HBox statusRow = new HBox(10);
        statusRow.setAlignment(Pos.CENTER_LEFT);

        Label statusBadge = new Label(displayStatus(getStatus(auction)));
        statusBadge.getStyleClass().addAll("status-badge", mapStatusStyle(getStatus(auction)));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        statusRow.getChildren().addAll(statusBadge, spacer);

        VBox metaBox = new VBox(8);
        metaBox.getStyleClass().add("meta-box");

        Label endTitle = new Label("Thời gian kết thúc");
        endTitle.getStyleClass().add("meta-title");

        Label endValue = new Label(getEndTimeText(auction));
        endValue.getStyleClass().add("meta-value");

        metaBox.getChildren().addAll(endTitle, endValue);

        HBox actions = new HBox(10);
        actions.getStyleClass().add("card-actions");

        Button detailBtn = new Button("Xem chi tiết");
        detailBtn.getStyleClass().add("card-primary-btn");
        detailBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(detailBtn, Priority.ALWAYS);
        detailBtn.setOnAction(e -> openDetail(auction));

        Button refreshBtn = new Button("Quan tâm");
        refreshBtn.getStyleClass().add("card-secondary-btn");
        refreshBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(refreshBtn, Priority.ALWAYS);
        refreshBtn.setOnAction(e -> showInfo("Đã lưu", "Đã thêm phiên đấu giá này vào danh sách quan tâm."));

        actions.getChildren().addAll(detailBtn, refreshBtn);

        body.getChildren().addAll(
                title,
                subTitle,
                priceBox,
                statusRow,
                metaBox,
                actions
        );

        card.getChildren().addAll(mediaPane, body);
        return card;
    }

    private void openDetail(AuctionModel auction) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auction-detail.fxml"));
            Parent root = loader.load();

            Object detailController = loader.getController();
            try {
                Method method = detailController.getClass().getMethod("setAuction", AuctionModel.class);
                method.invoke(detailController, auction);
            } catch (Exception ignored) {
                // nếu controller chi tiết chưa có setAuction(...) thì bỏ qua
            }

            Scene scene = new Scene(root, 1200, 760);
            var css = getClass().getResource("/css/style.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            Stage stage = (Stage) searchField.getScene().getWindow();
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            showError("Không thể mở chi tiết", e.getMessage());
        }
    }

    /* =========================
       DỮ LIỆU & FORMAT HELPERS
       ========================= */

    private String getAuctionId(AuctionModel auction) {
        return readString(auction, "getId", "getAuctionId");
    }

    private String getTitle(AuctionModel auction) {
        String title = readString(auction, "getItemName", "getTitle", "getName");
        return title.isBlank() ? "Phiên đấu giá" : title;
    }

    private String getCategory(AuctionModel auction) {
        return readString(auction, "getCategory", "getItemType", "getType");
    }

    private String getStatus(AuctionModel auction) {
        String status = readString(auction, "getStatus");
        return status.isBlank() ? "LIVE" : status;
    }

    private double getCurrentPrice(AuctionModel auction) {
        return readDouble(auction, "getCurrentPrice", "getPrice", "getStartingPrice");
    }

    private String getEndTimeText(AuctionModel auction) {
        LocalDateTime endTime = readDateTime(auction, "getEndTime", "getAuctionEndTime");
        if (endTime != null) {
            return endTime.format(dateFormatter);
        }

        String raw = readString(auction, "getEndTime", "getAuctionEndTime");
        return raw.isBlank() ? "Chưa cập nhật" : raw;
    }

    private String formatCurrency(double value) {
        try {
            NumberFormat format = NumberFormat.getInstance(new Locale("vi", "VN"));
            return format.format(value) + " VND";
        } catch (Exception e) {
            return value + " VND";
        }
    }

    private String normalizeStatus(String status) {
        if (status == null) {
            return "LIVE";
        }
        return status.trim().toUpperCase();
    }

    private String displayStatus(String status) {
        return switch (normalizeStatus(status)) {
            case "LIVE" -> "Đang diễn ra";
            case "UPCOMING" -> "Sắp mở";
            case "ENDED" -> "Đã kết thúc";
            default -> status;
        };
    }

    private String mapStatusStyle(String status) {
        return switch (normalizeStatus(status)) {
            case "LIVE" -> "status-live";
            case "UPCOMING" -> "status-upcoming";
            case "ENDED" -> "status-ended";
            default -> "status-live";
        };
    }

    private String pickIcon(String title) {
        String text = title == null ? "" : title.toLowerCase();

        if (text.contains("iphone") || text.contains("phone") || text.contains("điện thoại")) return "📱";
        if (text.contains("macbook") || text.contains("laptop")) return "💻";
        if (text.contains("airpods") || text.contains("tai nghe")) return "🎧";
        if (text.contains("watch") || text.contains("đồng hồ")) return "⌚";
        if (text.contains("xe")) return "🚗";
        if (text.contains("tranh")) return "🖼";
        return "🏷";
    }

    private String pickMediaStyle(String title) {
        String text = title == null ? "" : title.toLowerCase();

        if (text.contains("iphone") || text.contains("watch")) return "media-gradient-violet";
        if (text.contains("macbook") || text.contains("laptop")) return "media-gradient-blue";
        if (text.contains("airpods") || text.contains("tai nghe")) return "media-gradient-teal";
        return "media-gradient-amber";
    }

    private String readString(Object target, String... methodNames) {
        for (String methodName : methodNames) {
            try {
                Method method = target.getClass().getMethod(methodName);
                Object result = method.invoke(target);
                if (result != null) {
                    return String.valueOf(result);
                }
            } catch (Exception ignored) {
            }
        }
        return "";
    }

    private double readDouble(Object target, String... methodNames) {
        for (String methodName : methodNames) {
            try {
                Method method = target.getClass().getMethod(methodName);
                Object result = method.invoke(target);
                if (result instanceof Number n) {
                    return n.doubleValue();
                }
                if (result != null) {
                    return Double.parseDouble(String.valueOf(result));
                }
            } catch (Exception ignored) {
            }
        }
        return 0;
    }

    private LocalDateTime readDateTime(Object target, String... methodNames) {
        for (String methodName : methodNames) {
            try {
                Method method = target.getClass().getMethod(methodName);
                Object result = method.invoke(target);

                if (result instanceof LocalDateTime time) {
                    return time;
                }

                if (result instanceof String text && !text.isBlank()) {
                    try {
                        return LocalDateTime.parse(text);
                    } catch (Exception ignored) {
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    /* =========================
       ALERT HELPERS
       ========================= */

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
    private Image loadAuctionImage(AuctionModel auction) {
        String imageUrl = auction.getImageUrl();

        if (imageUrl == null || imageUrl.isBlank()) {
            imageUrl = LocalImageStore.getImageForItem(getTitle(auction));
        }

        if (imageUrl == null || imageUrl.isBlank()) {
            imageUrl = pickDefaultImagePath(getTitle(auction), getCategory(auction));
        }

        try {
            if (imageUrl.startsWith("http://")
                    || imageUrl.startsWith("https://")
                    || imageUrl.startsWith("file:/")) {
                return new Image(imageUrl, true);
            }

            var resource = getClass().getResource(imageUrl);
            if (resource != null) {
                return new Image(resource.toExternalForm(), true);
            }

        } catch (Exception ignored) {
        }

        var fallback = getClass().getResource("/images/auctions/default.jpg");
        return fallback == null ? null : new Image(fallback.toExternalForm(), true);
    }

    private String pickDefaultImagePath(String title, String category) {
        String text = ((title == null ? "" : title) + " " + (category == null ? "" : category)).toLowerCase();

        if (text.contains("iphone") || text.contains("phone") || text.contains("điện thoại")) {
            return "/images/auctions/iphone.jpg";
        }

        if (text.contains("macbook") || text.contains("laptop")) {
            return "/images/auctions/macbook.jpg";
        }

        if (text.contains("airpods") || text.contains("tai nghe")) {
            return "/images/auctions/airpods.jpg";
        }

        if (text.contains("watch") || text.contains("đồng hồ")) {
            return "/images/auctions/watch.jpg";
        }

        if (text.contains("camera") || text.contains("canon") || text.contains("máy ảnh")) {
            return "/images/auctions/camera.jpg";
        }

        if (text.contains("art") || text.contains("painting") || text.contains("tranh")) {
            return "/images/auctions/painting.jpg";
        }

        if (text.contains("vehicle") || text.contains("toyota") || text.contains("car") || text.contains("ô tô")) {
            return "/images/auctions/car.jpg";
        }

        if (text.contains("scooter") || text.contains("vision") || text.contains("xe máy")) {
            return "/images/auctions/scooter.jpg";
        }

        return "/images/auctions/default.jpg";
    }
}
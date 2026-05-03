package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.AuctionModel;
import service.AuctionService;
import util.AlertUtil;
import util.LocalImageStore;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

public class SellerController {

    @FXML private Label totalItemsLabel;
    @FXML private Label runningAuctionsLabel;
    @FXML private Label endedAuctionsLabel;
    @FXML private Label revenueLabel;

    @FXML private TextField itemNameField;
    @FXML private ComboBox<String> itemTypeBox;
    @FXML private TextField startPriceField;
    @FXML private TextField startTimeField;
    @FXML private TextField endTimeField;
    @FXML private TextField imageUrlField;
    @FXML private TextArea descriptionArea;

    @FXML private TableView<AuctionModel> sellerAuctionTable;
    @FXML private TableColumn<AuctionModel, String> itemNameColumn;
    @FXML private TableColumn<AuctionModel, Double> priceColumn;
    @FXML private TableColumn<AuctionModel, String> statusColumn;
    @FXML private TableColumn<AuctionModel, String> endTimeColumn;

    private final AuctionService auctionService = new AuctionService();
    private final ObservableList<AuctionModel> myAuctions = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        itemTypeBox.setItems(FXCollections.observableArrayList("ELECTRONICS", "ART", "VEHICLE"));
        itemTypeBox.setValue("ELECTRONICS");

        itemNameColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("currentPrice"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        endTimeColumn.setCellValueFactory(new PropertyValueFactory<>("endTime"));

        sellerAuctionTable.setItems(myAuctions);

        fillDefaultTimes();
        loadMyAuctions();
    }

    @FXML
    private void handleChooseImage() {
        try {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Chọn ảnh sản phẩm");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter(
                            "Image Files",
                            "*.png",
                            "*.jpg",
                            "*.jpeg",
                            "*.webp"
                    )
            );

            File selected = chooser.showOpenDialog(itemNameField.getScene().getWindow());

            if (selected == null) {
                return;
            }

            Path uploadDir = Path.of("uploads", "auctions");
            Files.createDirectories(uploadDir);

            String safeFileName = System.currentTimeMillis()
                    + "_"
                    + selected.getName().replaceAll("[^a-zA-Z0-9._-]", "_");

            Path target = uploadDir.resolve(safeFileName);
            Files.copy(selected.toPath(), target, StandardCopyOption.REPLACE_EXISTING);

            imageUrlField.setText(target.toAbsolutePath().toUri().toString());

        } catch (Exception e) {
            AlertUtil.showError("Image Error", e.getMessage());
        }
    }

    @FXML
    private void handleCreateAuction() {
        try {
            AuctionForm form = readAndValidateForm();
            String sellerId = SessionContext.getCurrentUser().getId();

            auctionService.createAuction(
                    form.itemName(),
                    form.description(),
                    form.startPrice(),
                    form.itemType(),
                    form.startTime(),
                    form.endTime(),
                    sellerId,
                    form.imageUrl()
            );

            if (form.imageUrl() != null && !form.imageUrl().isBlank()) {
                LocalImageStore.saveImageForItem(form.itemName(), form.imageUrl());
            }

            AlertUtil.showSuccess("Auction created successfully.");
            clearForm();
            loadMyAuctions();

        } catch (Exception e) {
            AlertUtil.showError("Create Auction Failed", e.getMessage());
        }
    }

    @FXML
    private void handleDeleteAuction() {
        AuctionModel selected = sellerAuctionTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            AlertUtil.showWarning("Please select an auction first.");
            return;
        }

        try {
            auctionService.deleteAuction(selected.getId());
            AlertUtil.showSuccess("Auction deleted successfully.");
            loadMyAuctions();
        } catch (Exception e) {
            AlertUtil.showError("Delete Failed", e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadMyAuctions();
    }

    @FXML
    private void handleLogout() {
        try {
            SessionContext.clear();

            Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
            Scene scene = new Scene(root, 1200, 760);

            var css = getClass().getResource("/css/style.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            Stage stage = (Stage) sellerAuctionTable.getScene().getWindow();
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            AlertUtil.showError("Logout Failed", e.getMessage());
        }
    }

    private void loadMyAuctions() {
        try {
            String sellerId = SessionContext.getCurrentUser().getId();
            List<AuctionModel> list = auctionService.getAuctionsBySeller(sellerId);

            myAuctions.setAll(list);
            updateSummary(list);

        } catch (Exception e) {
            AlertUtil.showError("Load Error", e.getMessage());
        }
    }

    private AuctionForm readAndValidateForm() {
        String itemName = text(itemNameField);
        String itemType = itemTypeBox.getValue();
        String description = descriptionArea.getText() == null ? "" : descriptionArea.getText().trim();
        String imageUrl = text(imageUrlField);

        if (itemName.isBlank()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống.");
        }

        if (itemType == null || itemType.isBlank()) {
            throw new IllegalArgumentException("Loại sản phẩm không được để trống.");
        }

        double startPrice;

        try {
            startPrice = Double.parseDouble(text(startPriceField).replace(",", "").replace(" ", ""));
        } catch (Exception e) {
            throw new IllegalArgumentException("Giá khởi điểm không hợp lệ.");
        }

        if (startPrice <= 0) {
            throw new IllegalArgumentException("Giá khởi điểm phải lớn hơn 0.");
        }

        LocalDateTime startTime;
        LocalDateTime endTime;

        try {
            startTime = LocalDateTime.parse(text(startTimeField));
            endTime = LocalDateTime.parse(text(endTimeField));
        } catch (Exception e) {
            throw new IllegalArgumentException("Thời gian phải đúng dạng yyyy-MM-ddTHH:mm:ss.");
        }

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("Thời gian kết thúc phải sau thời gian bắt đầu.");
        }

        return new AuctionForm(
                itemName,
                description,
                startPrice,
                itemType,
                startTime,
                endTime,
                imageUrl
        );
    }

    private void updateSummary(List<AuctionModel> auctions) {
        int total = auctions == null ? 0 : auctions.size();

        long running = auctions == null
                ? 0
                : auctions.stream()
                  .filter(a -> isRunning(a.getStatus()))
                  .count();

        long ended = auctions == null
                ? 0
                : auctions.stream()
                  .filter(a -> isEnded(a.getStatus()))
                  .count();

        double revenue = auctions == null
                ? 0
                : auctions.stream()
                  .filter(a -> isEnded(a.getStatus()))
                  .mapToDouble(AuctionModel::getCurrentPrice)
                  .sum();

        totalItemsLabel.setText(String.valueOf(total));
        runningAuctionsLabel.setText(String.valueOf(running));
        endedAuctionsLabel.setText(String.valueOf(ended));
        revenueLabel.setText(formatCurrency(revenue));
    }

    private boolean isRunning(String status) {
        if (status == null) {
            return false;
        }

        String s = status.toUpperCase();
        return s.equals("RUNNING") || s.equals("OPEN") || s.equals("LIVE");
    }

    private boolean isEnded(String status) {
        if (status == null) {
            return false;
        }

        String s = status.toUpperCase();
        return s.equals("FINISHED") || s.equals("ENDED") || s.equals("PAID");
    }

    private void clearForm() {
        itemNameField.clear();
        descriptionArea.clear();
        startPriceField.clear();
        imageUrlField.clear();
        itemTypeBox.setValue("ELECTRONICS");
        fillDefaultTimes();
    }

    private void fillDefaultTimes() {
        LocalDateTime start = LocalDateTime.now().plusMinutes(1).withSecond(0).withNano(0);
        LocalDateTime end = start.plusDays(3);

        startTimeField.setText(start.toString());
        endTimeField.setText(end.toString());
    }

    private String text(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private String formatCurrency(double value) {
        NumberFormat format = NumberFormat.getInstance(new Locale("vi", "VN"));
        return format.format(value) + " VND";
    }

    private record AuctionForm(
            String itemName,
            String description,
            double startPrice,
            String itemType,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String imageUrl
    ) {
    }
}
package controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.AuctionModel;
import model.BidModel;
import service.BiddingService;
import service.RealtimeClient;
import util.AlertUtil;
import java.util.List;

public class BidController {

    @FXML private Label lblItemName;
    @FXML private Label lblCurrentPrice;
    @FXML private Label lblLeader;
    @FXML private Label lblTimeLeft;

    @FXML private TextField bidAmountField;
    @FXML private TableView<BidModel> bidHistoryTable;
    @FXML private TableColumn<BidModel, String> colBidder;
    @FXML private TableColumn<BidModel, Double> colAmount;
    @FXML private TableColumn<BidModel, String> colTime;

    @FXML private TextField maxBidField;
    @FXML private TextField incrementField;

    private AuctionModel auction;
    private boolean tableReady = false;

    private final BiddingService biddingService = new BiddingService();
    private final ObservableList<BidModel> bids = FXCollections.observableArrayList();

    public void setAuction(AuctionModel auction) {
        this.auction = auction;

        setupTable();
        refresh();
        subscribeRealtime();
    }

    private void setupTable() {
        if (tableReady) {
            return;
        }

        colBidder.setCellValueFactory(new PropertyValueFactory<>("bidderUsername"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colTime.setCellValueFactory(new PropertyValueFactory<>("timestamp"));

        bidHistoryTable.setItems(bids);
        tableReady = true;
    }

    private void subscribeRealtime() {
        if (auction == null) {
            return;
        }

        RealtimeClient.getInstance().connect();
        RealtimeClient.getInstance().onBidUpdate(auction.getId(), update ->
                Platform.runLater(() -> {
                    auction.setCurrentPrice(update.currentPrice());
                    auction.setCurrentWinner(update.currentWinner());
                    refresh();
                })
        );
    }

    private void refresh() {
        if (auction == null) {
            return;
        }

        lblItemName.setText(auction.getItemName());
        lblCurrentPrice.setText(String.format("$%.2f", auction.getCurrentPrice()));
        lblLeader.setText(
                auction.getCurrentWinner() != null && !auction.getCurrentWinner().isBlank()
                        ? auction.getCurrentWinner()
                        : "No bids yet"
        );

        if (lblTimeLeft != null) {
            lblTimeLeft.setText(auction.getEndTime());
        }

        loadBidHistory();
    }

    private void loadBidHistory() {
        try {
            List<BidModel> history = biddingService.getBidHistory(auction.getId());
            bids.setAll(history);
        } catch (Exception e) {
            AlertUtil.showError("Load Error", e.getMessage());
        }
    }

    @FXML
    private void handlePlaceBid() {
        String raw = bidAmountField.getText().trim();

        if (raw.isEmpty()) {
            AlertUtil.showWarning("Enter a bid amount.");
            return;
        }

        try {
            double amount = Double.parseDouble(raw);

            if (amount <= auction.getCurrentPrice()) {
                AlertUtil.showError(
                        "Invalid Bid",
                        "Your bid must be higher than current price."
                );
                return;
            }

            biddingService.placeBid(
                    auction.getId(),
                    SessionContext.getCurrentUser().getId(),
                    amount
            );

            bidAmountField.clear();

            // Không polling liên tục. Chỉ refresh nhẹ sau action của mình để UI không bị chậm
            // trong trường hợp WebSocket server gửi event hơi trễ.
            refresh();
        } catch (NumberFormatException e) {
            AlertUtil.showError("Invalid Input", "Please enter a valid number.");
        } catch (Exception e) {
            AlertUtil.showError("Bid Failed", e.getMessage());
        }
    }

    @FXML
    private void handleSetAutoBid() {
        String rawMaxBid = maxBidField.getText().trim();
        String rawIncrement = incrementField.getText().trim();

        if (rawMaxBid.isEmpty() || rawIncrement.isEmpty()) {
            AlertUtil.showWarning("Enter max bid and increment.");
            return;
        }

        try {
            double maxBid = Double.parseDouble(rawMaxBid);
            double increment = Double.parseDouble(rawIncrement);

            if (maxBid <= auction.getCurrentPrice()) {
                AlertUtil.showError(
                        "Invalid Auto-bid",
                        "Max bid must be higher than current price."
                );
                return;
            }

            if (increment <= 0) {
                AlertUtil.showError(
                        "Invalid Auto-bid",
                        "Increment must be greater than 0."
                );
                return;
            }

            biddingService.setAutoBid(
                    auction.getId(),
                    SessionContext.getCurrentUser().getId(),
                    maxBid,
                    increment
            );

            AlertUtil.showSuccess("Auto-bid configured successfully.");
            maxBidField.clear();
            incrementField.clear();
        } catch (NumberFormatException e) {
            AlertUtil.showError("Invalid Input", "Enter valid numbers for max bid and increment.");
        } catch (Exception e) {
            AlertUtil.showError("Auto-bid Error", e.getMessage());
        }
    }

    @FXML
    private void handleBack() throws Exception {
        RealtimeClient.getInstance().removeBidUpdateListener(auction.getId());

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auction-detail.fxml"));
        Parent root = loader.load();

        AuctionDetailController controller = loader.getController();
        controller.setAuction(auction);

        Stage stage = (Stage) lblItemName.getScene().getWindow();
        stage.setScene(new Scene(root, 1200, 750));
    }
}

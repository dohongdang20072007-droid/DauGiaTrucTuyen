package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.primaryStage.setTitle("Auction Hub");

        try {
            showLoginScene();
            this.primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showLoginScene() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
        Scene scene = new Scene(root);

        Button loginButton = (Button) root.lookup("#loginButton");
        Button registerButton = (Button) root.lookup("#registerButton");

        if (loginButton != null) {
            loginButton.setOnAction(e -> {
                try {
                    showAuctionScene();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });
        }

        if (registerButton != null) {
            registerButton.setOnAction(e -> System.out.println("Chưa làm màn đăng ký"));
        }

        primaryStage.setScene(scene);
    }

    private void showAuctionScene() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/auction.fxml"));
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);

        root.applyCss();
        root.layout();

        Button logoutButton = (Button) root.lookup("#logoutButton");
        Button homeButton = (Button) root.lookup("#homeButton");
        Button watchListButton = (Button) root.lookup("#watchListButton");
        Button sellerPageButton = (Button) root.lookup("#sellerPageButton");
        Button searchButton = (Button) root.lookup("#searchButton");
        Button refreshButton = (Button) root.lookup("#refreshButton");
        Button viewHotAuctionsButton = (Button) root.lookup("#viewHotAuctionsButton");
        Button viewDetailButton = (Button) root.lookup("#viewDetailButton");
        Button placeBidButton = (Button) root.lookup("#placeBidButton");

        if (logoutButton != null) {
            logoutButton.setOnAction(e -> {
                try {
                    showLoginScene();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });
        }

        if (homeButton != null) {
            homeButton.setOnAction(e -> {
                try {
                    showAuctionScene();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });
        }

        if (watchListButton != null) {
            watchListButton.setOnAction(e -> System.out.println("Chưa làm trang theo dõi"));
        }

        if (sellerPageButton != null) {
            sellerPageButton.setOnAction(e -> System.out.println("Chưa làm trang seller"));
        }

        if (searchButton != null) {
            searchButton.setOnAction(e -> System.out.println("Chưa làm search"));
        }

        if (refreshButton != null) {
            refreshButton.setOnAction(e -> {
                try {
                    showAuctionScene();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });
        }

        if (viewHotAuctionsButton != null) {
            viewHotAuctionsButton.setOnAction(e -> {
                try {
                    showBiddingScene();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });
        }

        if (viewDetailButton != null) {
            viewDetailButton.setOnAction(e -> {
                try {
                    showBiddingScene();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });
        }

        if (placeBidButton != null) {
            placeBidButton.setOnAction(e -> {
                try {
                    showBiddingScene();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });
        }

        for (Node node : root.lookupAll(".button")) {
            if (node instanceof Button button) {
                String text = button.getText();
                if ("Đặt giá".equals(text) || "Xem chi tiết".equals(text) || "Xem đấu giá trực tiếp".equals(text)) {
                    button.setOnAction(e -> {
                        try {
                            showBiddingScene();
                        } catch (IOException ex) {
                            ex.printStackTrace();
                        }
                    });
                }
            }
        }
    }

    private void showBiddingScene() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/bidding.fxml"));
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);

        Button backButton = (Button) root.lookup("#backButton");
        Button logoutButton = (Button) root.lookup("#logoutButton");
        Button watchButton = (Button) root.lookup("#watchButton");
        Button placeBidButton = (Button) root.lookup("#placeBidButton");
        Button quickBidButton = (Button) root.lookup("#quickBidButton");
        Button clearBidButton = (Button) root.lookup("#clearBidButton");

        TextField bidAmountField = (TextField) root.lookup("#bidAmountField");
        TextField autoBidMaxField = (TextField) root.lookup("#autoBidMaxField");
        TextField autoBidIncrementField = (TextField) root.lookup("#autoBidIncrementField");

        if (backButton != null) {
            backButton.setOnAction(e -> {
                try {
                    showAuctionScene();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });
        }

        if (logoutButton != null) {
            logoutButton.setOnAction(e -> {
                try {
                    showLoginScene();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });
        }

        if (watchButton != null) {
            watchButton.setOnAction(e -> System.out.println("Đã bấm theo dõi phiên"));
        }

        if (placeBidButton != null) {
            placeBidButton.setOnAction(e -> System.out.println("Đã bấm đặt giá"));
        }

        if (quickBidButton != null && bidAmountField != null) {
            quickBidButton.setOnAction(e -> bidAmountField.setText("100000"));
        }

        if (clearBidButton != null) {
            clearBidButton.setOnAction(e -> {
                if (bidAmountField != null) bidAmountField.clear();
                if (autoBidMaxField != null) autoBidMaxField.clear();
                if (autoBidIncrementField != null) autoBidIncrementField.clear();
            });
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
Dau gia truc tuyen
```
AuctionSystem/
│
├── 00-Planning/
│ ├── flow.txt
│ ├── class-design.txt
│ ├── api-design.txt
│ └── sequence-diagram.png
│
├── 01-Backend/
│ └── src/main/java/com/auction/
│
│ ├── controller/
│ │ ├── AuctionController.java
│ │ ├── UserController.java
│ │ └── ItemController.java
│
│ ├── service/
│ │ ├── AuctionService.java
│ │ ├── BidService.java
│ │ └── UserService.java
│
│ ├── core/ 
│ │ ├── AuctionManager.java
│ │ ├── AuctionEngine.java
│ │ └── BidProcessor.java
│
│ ├── model/
│ │ ├── user/
│ │ │ ├── User.java
│ │ │ ├── Bidder.java
│ │ │ ├── Seller.java
│ │ │ └── Admin.java
│ │ │
│ │ ├── item/
│ │ │ ├── Item.java
│ │ │ ├── Electronics.java
│ │ │ ├── Art.java
│ │ │ └── Vehicle.java
│ │ │
│ │ ├── Auction.java
│ │ ├── BidTransaction.java
│ │ └── AuctionStatus.java
│
│ ├── repository/
│ │ ├── AuctionRepository.java
│ │ ├── UserRepository.java
│ │ └── ItemRepository.java
│
│ ├── dto/
│ │ ├── BidRequest.java
│ │ └── AuctionResponse.java
│
│ ├── websocket/
│ │ ├── AuctionWebSocketHandler.java
│ │ └── BidEventPublisher.java
│
│ ├── exception/
│ │ └── GlobalExceptionHandler.java
│
│ ├── config/
│ │ └── WebSocketConfig.java
│
│ └── AuctionApplication.java
│
├── 02-Client/
│ └── src/main/java/com/auction/client/
│
│ ├── controller/
│ │ ├── LoginController.java
│ │ ├── RegisterController.java
│ │ ├── AuctionListController.java
│ │ ├── AuctionDetailController.java
│ │ ├── BiddingController.java
│ │ └── SellerController.java
│
│ ├── view/
│ │ ├── login.fxml
│ │ ├── register.fxml
│ │ ├── auction-list.fxml
│ │ ├── auction-detail.fxml
│ │ ├── bidding.fxml
│ │ └── seller-dashboard.fxml
│
│ ├── api/
│ │ └── ApiClient.java
│
│ ├── socket/
│ │ └── SocketClient.java
│
│ ├── model//thêm cho clean
│ │ ├── AuctionModel.java
│ │ └── UserModel.java
│
│ └── MainApp.java
├── 03-Integration/
│     └── test-flow.txt    # test toàn bộ flow
│
├── 04-Testing/
│     ├── test-case.txt       # test trường hợp bid hợp lệ, bid quá thấp...
│     └── bug-list.txt
│
└── 05-Docs/
      ├── README.md
      └── report.docx

```

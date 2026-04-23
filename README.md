Dau gia truc tuyen
```
AuctionWebProject/
│
├── 00-Planning/
│     ├── flow.txt   # sơ đồ luồng đấu giá
│     ├── class-design.txt # các class User, Item, Auction...
│     ├── api-design.txt    # danh sách API (GET/POST)
│     └── sequence-diagram.png
│
├── 01-Backend/
│     └── src/main/java/com/yourteam/auction/
│
│           ├── controller/
│           │     ├── AuctionController.java
│           │     ├── UserController.java
│           │     └── ItemController.java
│
│           ├── service/
│           │     ├── AuctionService.java
│           │     ├── BidService.java
│           │     └── UserService.java
│
│           ├── repository/
│           │     ├── AuctionRepository.java
│           │     ├── UserRepository.java
│           │     └── ItemRepository.java
│
│           ├── model/
│           │     ├── Auction.java
│           │     ├── Item.java
│           │     ├── BidTransaction.java
│           │     ├── User.java
│           │     └── AuctionStatus.java
│
│           ├── dto/                   
│           │     ├── BidRequest.java
│           │     └── AuctionResponse.java
│
│           ├── exception/
│           │     └── GlobalExceptionHandler.java
│
│           ├── config/
│           │     └── WebSocketConfig.java
│
│           └── AuctionApplication.java
│
├── 02-Frontend/
│     ├── index.html       # danh sách sản phẩm
│     ├── item.html       # chi tiết sản phẩm
│     ├── bid.html        # màn hình đấu giá
│     ├── script.js         # fetch API, xử lý button click
│     └── style.css
│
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

## Phân công nhiệm vụ

![Phân công nhiệm vụ 1](https://github.com/user-attachments/assets/ddd91460-7288-4bb4-b7a1-598be7b68aff)

![Phân công nhiệm vụ 2](https://github.com/user-attachments/assets/50546cb4-f629-416d-a35a-10d5b83b4e79)

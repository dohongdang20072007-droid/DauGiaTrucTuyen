Dau gia truc tuyen
```
AuctionWebProject/
│
├── 00-Planning/
│     ├── flow.txt        # sơ đồ luồng đấu giá
│     ├── class-design.txt# các class User, Item, Auction...
│     └── api-design.txt  # danh sách API (GET/POST)
│
├── 01-Backend/ (Spring Boot)
│     └── src/main/java/com/yourteam/auction/
│           ├── controller/
│           │     └── AuctionController.java
│           ├── service/
│           │     └── AuctionService.java
│           ├── model/
│           │     ├── Auction.java
│           │     ├── Item.java
│           │     ├── BidTransaction.java
│           │     ├── User.java
│           │     └── AuctionStatus.java
│           └── AuctionApplication.java
│
├── 02-Frontend/
│     ├── index.html       # danh sách sản phẩm
│     ├── item.html        # chi tiết sản phẩm
│     ├── bid.html         # màn hình đấu giá
│     ├── script.js        # fetch API, xử lý button click
│     └── style.css
│
├── 03-Integration/
│     └── test-flow.txt    # test toàn bộ flow
│
├── 04-Testing/
│     ├── test-case.txt    # test trường hợp bid hợp lệ, bid quá thấp...
│     └── bug-list.txt
│
└── 05-Docs/
      ├── README.md
      └── report.docx
```

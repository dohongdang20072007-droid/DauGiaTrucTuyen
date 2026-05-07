```text
auction-system/    
│
├── client/                                  [Bắt buộc] Ứng dụng JavaFX phía người dùng     
│   ├── src/main/java/
│   │   ├── app/
│   │   │   └── MainApp.java                [Bắt buộc] Điểm khởi chạy client JavaFX
│   │   │
│   │   ├── controller/                     [Bắt buộc] Điều khiển giao diện theo mô hình MVC
│   │   │   ├── LoginController.java        [Bắt buộc] Xử lý đăng nhập / đăng ký
│   │   │   ├── AuctionController.java      [Bắt buộc] Hiển thị danh sách và chi tiết phiên đấu giá
│   │   │   ├── BidController.java          [Bắt buộc] Xử lý thao tác đặt giá của Bidder
│   │   │   ├── BidHistoryController.java   [Nâng cao] Hiển thị biểu đồ giá realtime
│   │   │   ├── SellerController.java       [Bắt buộc] Seller thêm / sửa / xóa sản phẩm đấu giá
│   │   │   └── AdminController.java        [Bắt buộc] Admin quản lý user, item và auction
│   │   │
│   │   ├── model/                          [Bắt buộc] Model phía client dùng để hiển thị UI
│   │   │   ├── UserModel.java              [Bắt buộc] Lưu dữ liệu user phía client
│   │   │   ├── AuctionModel.java           [Bắt buộc] Lưu dữ liệu phiên đấu giá để hiển thị
│   │   │   ├── ItemModel.java              [Bắt buộc] Lưu thông tin sản phẩm đấu giá
│   │   │   └── BidModel.java               [Bắt buộc] Lưu dữ liệu bid / giá hiện tại / lịch sử bid
│   │   │
│   │   ├── service/                        [Bắt buộc] Gọi server và nhận dữ liệu realtime
│   │   │   ├── ApiClient.java              [Bắt buộc] Gửi HTTP/JSON request tới server
│   │   │   ├── AuctionService.java         [Bắt buộc] Gọi API lấy danh sách, chi tiết auction và thao tác của Seller
│   │   │   ├── BiddingService.java         [Bắt buộc] Gửi yêu cầu đặt giá và xử lý kết quả trả về
│   │   │   └── RealtimeClient.java         [Bắt buộc] Nhận realtime update khi có bid mới từ Socket/WebSocket
│   │   │
│   │   └── util/                           [Bắt buộc] Các hàm tiện ích cho client
│   │       ├── JsonUtil.java               [Tùy kiến trúc] Convert JSON ↔ Object nếu cần
│   │       └── AlertUtil.java              [Bắt buộc] Hiển thị thông báo lỗi / thành công trên JavaFX
│   │
│   └── src/main/resources/
│       ├── fxml/                           [Bắt buộc] File giao diện JavaFX
│       │   ├── login.fxml                  [Bắt buộc] UI đăng nhập / đăng ký
│       │   ├── auction-list.fxml           [Bắt buộc] UI danh sách phiên đấu giá
│       │   ├── auction-detail.fxml         [Bắt buộc] UI chi tiết sản phẩm / phiên đấu giá
│       │   ├── bidding.fxml                [Bắt buộc] UI đặt giá realtime
│       │   ├── seller-dashboard.fxml       [Bắt buộc] UI quản lý sản phẩm cho Seller
│       │   ├── admin-dashboard.fxml        [Bắt buộc] UI quản lý user, item, auction cho Admin
│       │   └── bid-chart.fxml              [Nâng cao] UI biểu đồ giá đấu theo thời gian thực
│       │
│       └── css/
│           └── style.css                   [Bắt buộc] CSS chung cho giao diện
│
├── server/                                  [Bắt buộc] Server xử lý nghiệp vụ và dữ liệu
│   ├── src/main/java/
│   │   ├── config/                         [Bắt buộc] Cấu hình hệ thống
│   │   │   ├── DatabaseConfig.java         [Bắt buộc] Cấu hình kết nối database
│   │   │   └── ServerConfig.java           [Bắt buộc] Cấu hình server / API / socket nếu có
│   │   │
│   │   ├── controller/                     [Bắt buộc] Nhận request từ client
│   │   │   ├── UserController.java         [Bắt buộc] API đăng ký, đăng nhập, phân quyền user
│   │   │   ├── AuctionController.java      [Bắt buộc] API tạo / sửa / xóa / xem phiên đấu giá
│   │   │   ├── ItemController.java         [Bắt buộc] API quản lý sản phẩm đấu giá
│   │   │   └── BidController.java          [Bắt buộc] API đặt giá và lấy lịch sử bid
│   │   │
│   │   ├── service/                        [Bắt buộc] Xử lý nghiệp vụ chính
│   │   │   ├── UserService.java            [Bắt buộc] Logic đăng ký, đăng nhập, kiểm tra vai trò
│   │   │   ├── ItemService.java            [Bắt buộc] Logic thêm / sửa / xóa sản phẩm của Seller
│   │   │   ├── AuctionService.java         [Bắt buộc] Logic tạo, sửa, xóa và truy vấn auction
│   │   │   ├── BiddingService.java         [Bắt buộc] Validate bid, cập nhật currentPrice và currentWinner
│   │   │   ├── AutoBidService.java         [Nâng cao] Xử lý auto-bidding với maxBid và increment
│   │   │   └── AntiSnipingService.java     [Nâng cao] Gia hạn phiên nếu có bid trong những giây cuối
│   │   │
│   │   ├── manager/                        [Design Pattern] Quản lý trạng thái và vòng đời hệ thống
│   │   │   └── AuctionManager.java         [Design Pattern] Singleton quản lý các auction đang chạy, mở/kết thúc phiên và xác định winner
│   │   │
│   │   ├── model/                          [Bắt buộc] Entity / Domain model
│   │   │   ├── base/
│   │   │   │   ├── Identifiable.java       [Thiết kế] Interface định nghĩa getId() cho các entity
│   │   │   │   └── Entity.java             [Bắt buộc] Abstract class cha implements Identifiable, chứa id và thuộc tính chung
│   │   │   │
│   │   │   ├── user/
│   │   │   │   ├── User.java               [Bắt buộc] Abstract class User, áp dụng Abstraction và Encapsulation
│   │   │   │   ├── Bidder.java             [Bắt buộc] Người tham gia đấu giá
│   │   │   │   ├── Seller.java             [Bắt buộc] Người đăng và quản lý sản phẩm
│   │   │   │   └── Admin.java              [Bắt buộc] Người quản trị hệ thống
│   │   │   │
│   │   │   ├── item/
│   │   │   │   ├── Item.java               [Bắt buộc] Abstract class Item, class cha của các loại sản phẩm
│   │   │   │   ├── Electronics.java        [Bắt buộc] Sản phẩm điện tử, kế thừa từ Item
│   │   │   │   ├── Art.java                [Bắt buộc] Sản phẩm nghệ thuật, kế thừa từ Item
│   │   │   │   └── Vehicle.java            [Bắt buộc] Phương tiện, kế thừa từ Item
│   │   │   │
│   │   │   ├── auction/
│   │   │   │   └── Auction.java            [Bắt buộc] Entity phiên đấu giá, chứa item, giá hiện tại, winner, start/end time
│   │   │   │
│   │   │   └── bid/
│   │   │       ├── BidTransaction.java     [Bắt buộc] Lưu từng lần đặt giá hợp lệ
│   │   │       └── AutoBid.java            [Nâng cao] Lưu cấu hình auto-bid gồm maxBid và increment
│   │   │
│   │   ├── repository/                     [Bắt buộc] Tầng truy cập dữ liệu
│   │   │   ├── UserRepository.java         [Bắt buộc] CRUD user
│   │   │   ├── ItemRepository.java         [Bắt buộc] CRUD item
│   │   │   ├── AuctionRepository.java      [Bắt buộc] CRUD auction
│   │   │   ├── BidRepository.java          [Bắt buộc] Lưu và truy vấn lịch sử bid
│   │   │   └── AutoBidRepository.java      [Nâng cao] CRUD cấu hình auto-bid nếu triển khai Auto-Bidding
│   │   │
│   │   ├── factory/                        [Design Pattern] Tạo object theo loại
│   │   │   └── ItemFactory.java            [Design Pattern] Factory Method tạo Electronics / Art / Vehicle theo ItemType
│   │   │
│   │   ├── strategy/                       [Design Pattern] Tách các chiến lược đặt giá
│   │   │   ├── BidStrategy.java            [Design Pattern] Interface chung cho các kiểu đặt giá
│   │   │   ├── NormalBidStrategy.java      [Bắt buộc] Xử lý bid thường
│   │   │   └── AutoBidStrategy.java        [Nâng cao] Xử lý bid tự động
│   │   │
│   │   ├── realtime/                       [Bắt buộc] Xử lý cập nhật realtime cho client
│   │   │   ├── AuctionObserver.java        [Design Pattern] Interface observer nội bộ cho các thành phần cần nhận sự kiện bid update
│   │   │   ├── AuctionNotifier.java        [Bắt buộc] Subject/Event publisher gửi sự kiện bid mới sau khi bid hợp lệ
│   │   │   └── RealtimeServer.java         [Bắt buộc] Quản lý kết nối và gửi update tới client qua Socket/WebSocket/Event-based
│   │   │
│   │   ├── concurrency/                    [Bắt buộc] Xử lý bid đồng thời an toàn
│   │   │   ├── AuctionLockRegistry.java    [Bắt buộc] Quản lý lock theo auctionId để tránh race condition/lost update
│   │   │   └── BidExecutor.java            [Bắt buộc] Điều phối nhiều request bid đồng thời
│   │   │
│   │   ├── exception/                      [Bắt buộc] Custom exception cho các lỗi nghiệp vụ
│   │   │   ├── InvalidBidException.java    [Bắt buộc] Lỗi khi giá đặt không hợp lệ
│   │   │   ├── AuctionClosedException.java [Bắt buộc] Lỗi khi đấu giá ở phiên đã đóng
│   │   │   ├── UserNotFoundException.java  [Bắt buộc] Lỗi không tìm thấy user
│   │   │   └── AuctionNotFoundException.java [Bắt buộc] Lỗi không tìm thấy phiên đấu giá
│   │   │
│   │   ├── util/                           [Bắt buộc] Helper dùng trong server
│   │   │   ├── TimeUtil.java               [Bắt buộc] Xử lý thời gian bắt đầu / kết thúc auction
│   │   │   └── JsonUtil.java               [Tùy kiến trúc] Hỗ trợ JSON nếu không dùng framework tự xử lý
│   │   │
│   │   └── MainServer.java                 [Bắt buộc] Entry point của server
│   │
│   └── src/main/resources/
│       └── application.properties          [Bắt buộc] Cấu hình database, server, socket/API
│
├── shared/                                 [Bắt buộc] Thành phần dùng chung giữa client và server
│   ├── dto/                                [Bắt buộc] Data Transfer Object
│   │   ├── UserDTO.java                    [Bắt buộc] Object truyền dữ liệu user
│   │   ├── AuctionDTO.java                 [Bắt buộc] Object truyền dữ liệu auction
│   │   ├── ItemDTO.java                    [Bắt buộc] Object truyền dữ liệu item
│   │   └── BidDTO.java                     [Bắt buộc] Object truyền dữ liệu bid
│   │
│   └── enums/                              [Bắt buộc] Enum dùng chung
│       ├── Role.java                       [Bắt buộc] BIDDER / SELLER / ADMIN
│       ├── AuctionStatus.java              [Bắt buộc] OPEN / RUNNING / FINISHED / PAID / CANCELED
│       └── ItemType.java                   [Bắt buộc] ELECTRONICS / ART / VEHICLE
│
├── database/
│   ├── schema.sql                          [Bắt buộc] Tạo bảng users, items, auctions, bids, auto_bids
│   └── seed.sql                            [Bắt buộc] Dữ liệu mẫu để demo / test
│
├── tests/           
│   ├── unit/
│   │   ├── AuctionServiceTest.java         [Bắt buộc] Test tạo, sửa và truy vấn auction
│   │   ├── AuctionManagerTest.java         [Bắt buộc] Test mở/kết thúc auction, chuyển trạng thái và xác định winner
│   │   ├── BiddingServiceTest.java         [Bắt buộc] Test validate bid, bid thấp hơn giá hiện tại, bid khi phiên đóng
│   │   ├── ConcurrentBiddingTest.java      [Bắt buộc] Test nhiều bidder đặt giá cùng lúc
│   │   └── AutoBidServiceTest.java         [Nâng cao] Test logic auto-bidding
│   │
│   └── integration/
│       └── ApiTest.java                    [Bắt buộc] Test luồng API client-server cơ bản
│
├── .github/
│   └── workflows/
│       └── ci.yml                          [Bắt buộc] CI/CD tự động build và chạy test khi push/pull request
│
├── pom.xml                                 [Bắt buộc] Maven build, dependency và test
│
└── README.md                               [Bắt buộc] Tài liệu mô tả project, cấu trúc, chức năng và cách chạy  
```

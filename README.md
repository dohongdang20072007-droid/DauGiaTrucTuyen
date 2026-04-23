Dau gia truc tuyen
```  
auction-system/
│
├── client/                          
│   ├── src/main/java/
│   │   ├── app/
│   │   │   └── MainApp.java         
│   │   │       // Entry point của ứng dụng JavaFX
│   │   │
│   │   ├── controller/              
│   │   │   ├── LoginController.java 
│   │   │   │   // Xử lý đăng nhập, gọi API server
│   │   │   │
│   │   │   ├── AuctionController.java 
│   │   │   │   // Hiển thị danh sách auction
│   │   │   │
│   │   │   ├── BidController.java   
│   │   │   │   // Xử lý hành động đặt giá
│   │   │   │
│   │   │   └── SellerController.java 
│   │   │       // Quản lý sản phẩm của seller
│   │   │
│   │   ├── model/                   
│   │   │   ├── UserModel.java       
│   │   │   │   // Lưu thông tin user ở client
│   │   │   │
│   │   │   ├── AuctionModel.java    
│   │   │   │   // Dữ liệu auction để hiển thị UI
│   │   │   │
│   │   │   └── BidModel.java        
│   │   │       // Dữ liệu bid
│   │   │
│   │   ├── service/                 
│   │   │   ├── ApiClient.java       
│   │   │   │   // Gửi request REST tới server
│   │   │   │
│   │   │   └── WebSocketClient.java 
│   │   │       // Nhận dữ liệu realtime (bid update)
│   │   │
│   │   └── util/
│   │       └── JsonUtil.java        
│   │           // Convert JSON ↔ Object
│   │
│   └── src/main/resources/
│       ├── fxml/                    
│       │   ├── login.fxml          
│       │   │   // UI màn hình login
│       │   ├── auction.fxml        
│       │   │   // UI danh sách đấu giá
│       │   └── bidding.fxml        
│       │       // UI đấu giá realtime
│       │
│       └── css/
│           └── style.css           
│               // Style giao diện
│
├── server/                          
│   ├── src/main/java/
│   │   ├── config/                 
│   │   │   └── DatabaseConfig.java 
│   │   │       // Cấu hình kết nối database
│   │   │
│   │   ├── controller/              
│   │   │   ├── UserController.java 
│   │   │   │   // API user (login/register)
│   │   │   │
│   │   │   ├── AuctionController.java 
│   │   │   │   // API quản lý auction
│   │   │   │
│   │   │   └── BidController.java  
│   │   │       // API đặt giá
│   │   │
│   │   ├── service/              
│   │   │   ├── UserService.java    
│   │   │   │   // Logic user
│   │   │   │
│   │   │   ├── AuctionService.java 
│   │   │   │   // Logic quản lý auction
│   │   │   │
│   │   │   ├── BiddingService.java 
│   │   │   │   //  CORE: xử lý đặt giá, validate, update
│   │   │   │
│   │   │   └── AutoBidService.java 
│   │   │       // Logic auto-bidding
│   │   │
│   │   ├── model/                   
│   │   │   ├── base/
│   │   │   │   └── Entity.java     
│   │   │   │       // Class cha (id chung)
│   │   │   │
│   │   │   ├── user/
│   │   │   │   ├── User.java       
│   │   │   │   │   // Abstract user
│   │   │   │   ├── Bidder.java     
│   │   │   │   │   // Người đấu giá
│   │   │   │   ├── Seller.java     
│   │   │   │   │   // Người bán
│   │   │   │   └── Admin.java      
│   │   │   │       // Quản trị
│   │   │   │
│   │   │   ├── item/
│   │   │   │   ├── Item.java       
│   │   │   │   │   // Abstract item
│   │   │   │   ├── Electronics.java 
│   │   │   │   ├── Art.java        
│   │   │   │   └── Vehicle.java    
│   │   │   │       // Các loại sản phẩm
│   │   │   │
│   │   │   ├── auction/
│   │   │   │   ├── Auction.java    
│   │   │   │   │   // Phiên đấu giá
│   │   │   │   ├── AuctionStatus.java 
│   │   │   │   │   // OPEN, RUNNING,...
│   │   │   │   └── AuctionManager.java 
│   │   │   │       // Singleton quản lý toàn hệ thống
│   │   │   │
│   │   │   └── bid/
│   │   │       ├── BidTransaction.java 
│   │   │       │   // Lưu từng lần bid
│   │   │       └── AutoBid.java    
│   │   │           // Thông tin auto bid
│   │   │
│   │   ├── repository/              
│   │   │   ├── UserRepository.java 
│   │   │   │   // CRUD user
│   │   │   ├── AuctionRepository.java 
│   │   │   │   // CRUD auction
│   │   │   └── BidRepository.java  
│   │   │       // CRUD bid
│   │   │
│   │   ├── observer/                
│   │   │   ├── Observer.java       
│   │   │   │   // Interface observer
│   │   │   ├── Subject.java        
│   │   │   │   // Interface subject
│   │   │   └── AuctionNotifier.java 
│   │   │       // Notify client khi có bid mới
│   │   │
│   │   ├── concurrency/             
│   │   │   ├── AuctionLock.java    
│   │   │   │   // Lock từng auction (tránh race condition)
│   │   │   └── BidExecutor.java    
│   │   │       // Xử lý đa luồng
│   │   │
│   │   ├── exception/               
│   │   │   ├── InvalidBidException.java 
│   │   │   │   // Giá không hợp lệ
│   │   │   ├── AuctionClosedException.java 
│   │   │   │   // Auction đã đóng
│   │   │   └── UserNotFoundException.java 
│   │   │       // Không tìm thấy user
│   │   │
│   │   ├── util/
│   │   │   ├── TimeUtil.java       
│   │   │   │   // Xử lý thời gian
│   │   │   └── JsonUtil.java       
│   │   │       // JSON helper
│   │   │
│   │   └── MainServer.java         
│   │       // Entry point server
│   │
│   └── src/main/resources/
│       └── application.properties  
│           // Config hệ thống
│
├── shared/                          
│   ├── dto/
│   │   ├── UserDTO.java            
│   │   │   // Data transfer user
│   │   ├── AuctionDTO.java         
│   │   │   // Data transfer auction
│   │   └── BidDTO.java             
│   │       // Data transfer bid
│   │
│   └── enums/
│       ├── Role.java               
│       │   // BIDDER, SELLER, ADMIN
│       └── AuctionStatus.java      
│           // trạng thái auction
│
├── database/
│   ├── schema.sql                  
│   │   // Tạo bảng database
│   └── seed.sql                    
│       // Dữ liệu mẫu
│
├── tests/
│   ├── unit/
│   │   ├── AuctionServiceTest.java 
│   │   │   // Test logic auction
│   │   └── BiddingServiceTest.java 
│   │       // Test logic đấu giá
│   │
│   └── integration/
│       └── ApiTest.java            
│           // Test API
│
├── .github/
│   └── workflows/
│       └── ci.yml                  
│           // CI/CD: auto test khi push
│
├── pom.xml / build.gradle          
  // Quản lý dependency

// UML
<img width="3831" height="1377" alt="image" src="https://github.com/user-attachments/assets/07cb4182-cf9f-483c-84d2-e287e0eb666b" />



```

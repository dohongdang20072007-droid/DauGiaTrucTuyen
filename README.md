# Online Auction System

## 1. Mô tả bài toán và phạm vi hệ thống

Online Auction System là hệ thống đấu giá trực tuyến được xây dựng cho bài tập lớn môn Lập trình nâng cao.

Hệ thống cho phép người dùng tham gia đấu giá sản phẩm theo thời gian thực. Người dùng có thể đăng ký, đăng nhập, xem danh sách phiên đấu giá, xem chi tiết sản phẩm, đặt giá, theo dõi lịch sử đấu giá và quản lý sản phẩm tùy theo vai trò.

Phạm vi hệ thống bao gồm:

* Quản lý người dùng với các vai trò Bidder, Seller và Admin
* Quản lý sản phẩm và phiên đấu giá
* Tham gia đấu giá trực tiếp
* Cập nhật giá đấu theo thời gian thực
* Xử lý đồng thời khi nhiều người đặt giá
* Tự động xử lý kết thúc phiên đấu giá
* Các chức năng nâng cao như Auto-Bidding, Anti-sniping, ví điện tử và biểu đồ lịch sử giá

## 2. Công nghệ sử dụng, môi trường chạy và yêu cầu cài đặt

### Công nghệ sử dụng

* Java
* JavaFX, FXML, CSS
* Maven / Maven Wrapper
* MySQL
* JDBC
* REST API / JSON
* Realtime update
* JUnit
* GitHub Actions
* Maven Shade Plugin

### Môi trường chạy

* JDK 21 trở lên
* MySQL
* Windows / Linux / macOS

### Kiểm tra môi trường

Kiểm tra Java:

```bash
java -version
```

Kiểm tra Maven Wrapper trên Windows PowerShell:

```powershell
.\mvnw.cmd -version
```

Kiểm tra Maven Wrapper trên Linux/macOS/Git Bash:

```bash
./mvnw -version
```

## 3. Cấu trúc thư mục và các module chính

```text
.
├── .github/
│   └── workflows/              # Cấu hình GitHub Actions CI/CD
│
├── client/                      # Module client JavaFX
│   ├── src/main/java/           # Mã nguồn phía client
│   ├── src/main/resources/      # FXML, CSS, tài nguyên giao diện
│   └── pom.xml
│
├── server/                      # Module server
│   ├── src/main/java/           # REST API, service, DAO, xử lý nghiệp vụ
│   ├── src/main/resources/      # Tài nguyên phía server
│   └── pom.xml
│
├── shared/                      # Class, DTO, model dùng chung
├── database/                    # Script cơ sở dữ liệu
├── tests/                       # Unit test cho logic quan trọng
├── jar/                         # File JAR chạy trực tiếp
│   ├── server.jar
│   └── client.jar
│
├── client-config.properties     # Cấu hình kết nối phía client
├── client-image-map.properties  # Cấu hình ánh xạ ảnh sản phẩm
├── pom.xml                      # Cấu hình Maven ở thư mục gốc
├── mvnw
├── mvnw.cmd
└── README.md
```

## 4. Vị trí các file JAR

Hai file JAR dùng để chạy chương trình nằm trong thư mục:

```text
jar/
```

Cụ thể:

```text
jar/server.jar
jar/client.jar
```

Trong đó:

* `server.jar`: file JAR chạy server
* `client.jar`: file JAR chạy giao diện client JavaFX

Hai file này được đóng gói theo dạng executable fat JAR / uber JAR và có thể chạy trực tiếp bằng lệnh `java -jar`.

## 5. Hướng dẫn build project

Tại thư mục gốc của project, build toàn bộ project bằng Maven Wrapper.

### Windows PowerShell

```powershell
.\mvnw.cmd clean package
```

### Linux/macOS/Git Bash

```bash
./mvnw clean package
```

Nếu muốn build riêng từng module:

### Build server

```powershell
.\mvnw.cmd -f .\server\pom.xml clean package
```

### Build client

```powershell
.\mvnw.cmd -f .\client\pom.xml clean package
```

Sau khi build, file JAR có thể được sinh ra trong thư mục `target` của từng module.

Nếu cần cập nhật lại file JAR trong thư mục `jar/`, dùng lệnh sau trên Windows PowerShell:

```powershell
Copy-Item .\server\target\server.jar .\jar\server.jar -Force
Copy-Item .\client\target\client.jar .\jar\client.jar -Force
```

## 6. Hướng dẫn chạy Server/Client

Cần chạy server trước, sau đó mới chạy client.

### Bước 1: Chuẩn bị database

Khởi động MySQL và import script database trong thư mục:

```text
database/
```

Sau đó kiểm tra lại thông tin kết nối database trong file cấu hình của server nếu cần.

### Bước 2: Chạy server

Mở terminal thứ nhất tại thư mục gốc project.

Trên Windows PowerShell:

```powershell
java -jar .\jar\server.jar
```

Trên Linux/macOS/Git Bash:

```bash
java -jar ./jar/server.jar
```

Giữ terminal server đang chạy.

### Bước 3: Chạy client

Mở terminal thứ hai tại thư mục gốc project.

Trên Windows PowerShell:

```powershell
java -jar .\jar\client.jar
```

Trên Linux/macOS/Git Bash:

```bash
java -jar ./jar/client.jar
```

Sau khi chạy, giao diện JavaFX của hệ thống sẽ được mở.

### Bước 4: Chạy nhiều client

Để kiểm thử realtime update hoặc concurrent bidding, mở thêm các terminal khác và chạy lại lệnh client.

Trên Windows PowerShell:

```powershell
java -jar .\jar\client.jar
```

Ví dụ khi demo:

```text
Terminal 1: java -jar .\jar\server.jar
Terminal 2: java -jar .\jar\client.jar
Terminal 3: java -jar .\jar\client.jar
```

## 7. Tài khoản mẫu

```text
Admin:
username: admin
password: admin123

Seller:
username: seller1
password: seller123

Bidder:
username: bidder1
password: bidder123

Bidder:
username: bidder2
password: bidder123
```

## 8. Danh sách chức năng đã hoàn thành

### Quản lý người dùng

* Đăng ký tài khoản
* Đăng nhập tài khoản
* Phân quyền theo vai trò Bidder, Seller và Admin
* Kiểm tra dữ liệu đăng nhập, đăng ký
* Hiển thị thông báo lỗi khi thông tin không hợp lệ

### Quản lý sản phẩm và phiên đấu giá

* Seller có thể thêm sản phẩm đấu giá
* Seller có thể sửa thông tin sản phẩm
* Seller có thể xóa sản phẩm
* Hiển thị danh sách phiên đấu giá
* Hiển thị chi tiết sản phẩm đấu giá
* Quản lý thông tin sản phẩm gồm tên, mô tả, giá khởi điểm, giá hiện tại, thời gian bắt đầu và thời gian kết thúc

### Tham gia đấu giá

* Bidder có thể đặt giá trong phiên đấu giá
* Kiểm tra giá đặt phải cao hơn giá hiện tại
* Cập nhật giá cao nhất sau mỗi lượt bid hợp lệ
* Cập nhật người đang dẫn đầu phiên đấu giá
* Lưu lịch sử các lượt đặt giá
* Không cho seller tự đặt giá cho sản phẩm của mình

### Kết thúc phiên đấu giá

* Tự động xử lý phiên khi hết thời gian
* Xác định người thắng cuộc
* Cập nhật trạng thái phiên đấu giá
* Không cho đặt giá khi phiên đã kết thúc

### Xử lý lỗi và ngoại lệ

* Không cho đặt giá thấp hơn hoặc bằng giá hiện tại
* Không cho đấu giá khi phiên đã đóng
* Kiểm tra dữ liệu nhập không hợp lệ
* Xử lý lỗi kết nối giữa client và server
* Hiển thị thông báo phù hợp với ngữ cảnh hệ thống

### Realtime update

* Khi có bid mới, các client đang xem cùng phiên đấu giá được cập nhật dữ liệu
* Cập nhật giá hiện tại, người dẫn đầu và lịch sử bid
* Không cần refresh thủ công liên tục

### Concurrent bidding

* Xử lý nhiều bidder đặt giá gần như cùng lúc
* Tránh lost update
* Tránh rollback giá
* Tránh trường hợp hai người cùng thắng
* Đảm bảo dữ liệu phiên đấu giá nhất quán sau mỗi lượt đặt giá hợp lệ

### Auto-Bidding

* Người dùng có thể thiết lập giá tối đa
* Người dùng có thể thiết lập bước giá
* Hệ thống tự động đặt giá thay người dùng khi có bid mới từ đối thủ
* Không đặt vượt quá giá tối đa mà người dùng đã cấu hình

### Anti-sniping

* Nếu có bid mới trong những giây cuối của phiên đấu giá, hệ thống tự động gia hạn thời gian kết thúc
* Thời gian kết thúc mới được cập nhật lại cho các client đang theo dõi phiên

### Bid History Visualization

* Hiển thị lịch sử các lượt đặt giá
* Hiển thị biểu đồ đường thể hiện sự thay đổi giá theo thời gian
* Biểu đồ được cập nhật khi có bid mới

### Ví điện tử

* Người dùng có thể nạp tiền vào tài khoản
* Hệ thống kiểm tra số dư trước khi đặt giá
* Khóa tiền của người đang dẫn đầu phiên đấu giá
* Mở khóa tiền khi người dùng bị trả giá cao hơn
* Hỗ trợ xử lý thanh toán sau khi kết thúc phiên

### Admin

* Admin có thể quản lý hệ thống
* Admin có thể theo dõi hoặc can thiệp vào phiên đấu giá khi cần
* Hỗ trợ hủy phiên đấu giá trong trường hợp phù hợp

### Unit Test và CI/CD

* Có unit test cho các logic quan trọng
* Có test cho logic đấu giá và concurrent bidding
* Có cấu hình GitHub Actions để build và chạy test tự động

## 9. Link báo cáo PDF và video demo

* [Báo cáo PDF](https://drive.google.com/file/d/1h_8jZ-m55v-6oUDhinYpcxi3jOqeBLk2/view?usp=sharing)
* [Video demo](https://drive.google.com/file/d/1qu9iBLYaOIfkx__IRQUb23h-m3LrnVIW/view?usp=sharing)

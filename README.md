# Bài thực hành JDBC — Chương 12

Hai ứng dụng dùng Java 17, Maven, Tomcat 10.1 và MySQL 8.

| Bài | Mã nguồn | Cơ sở dữ liệu | WAR |
| --- | --- | --- | --- |
| Giỏ hàng CD | Thư mục gốc | [database/cd-list.sql](database/cd-list.sql) | `target/ch07cart.war` |
| SQL Gateway | [sql-gateway/](sql-gateway/) | [sql-gateway/database/sql-gateway.sql](sql-gateway/database/sql-gateway.sql) | `sql-gateway/target/sql-gateway.war` |

## 1. Chuẩn bị MySQL

Mở hai file SQL trong MySQL Workbench và chạy bằng tài khoản có quyền tạo cơ sở dữ liệu. Tạo hai tài khoản cục bộ, thay các mật khẩu ví dụ trước khi chạy:

```sql
CREATE USER 'cd_app'@'localhost' IDENTIFIED BY 'your-cd-password';
GRANT SELECT ON cd_list.Product TO 'cd_app'@'localhost';

CREATE USER 'gateway_app'@'localhost' IDENTIFIED BY 'your-gateway-password';
GRANT SELECT, INSERT ON sql_gateway.User TO 'gateway_app'@'localhost';
```

## 2. Build và chạy

Mở PowerShell ở thư mục gốc của repo:

```powershell
mvn package
mvn -f sql-gateway/pom.xml package

$env:CD_DB_USER = 'cd_app'
$env:CD_DB_PASSWORD = 'your-cd-password'
$env:GATEWAY_DB_USER = 'gateway_app'
$env:GATEWAY_DB_PASSWORD = 'your-gateway-password'
```

Chép hai file WAR vào thư mục `webapps` của Tomcat. Khởi động Tomcat bằng `bin\catalina.bat run` trong cùng cửa sổ PowerShell để Tomcat đọc các biến môi trường. Mặc định cả hai kết nối MySQL ở `127.0.0.1:3306`. Giỏ hàng có thể đổi URL JDBC qua `CD_DB_URL`. SQL Gateway có thể đổi cổng MySQL qua `GATEWAY_DB_PORT`.

- **Giỏ hàng CD** — Mở `http://localhost:8080/ch07cart/`. Thêm một CD giá $14.95, đổi số lượng thành 2 và kiểm tra thành tiền $29.90. Sau đó xóa CD và quay lại danh sách.
- **SQL Gateway** — Mở `http://localhost:8080/sql-gateway/`. Chạy `SELECT * FROM User;`, thử câu lệnh dưới đây rồi chạy lại `SELECT` để thấy dòng mới. Chạy lại cùng câu `INSERT` để kiểm tra thông báo khi email bị trùng.

```sql
INSERT INTO User (Email, FirstName, LastName)
VALUES ('demo@example.com', 'Minh', 'Le');
```

Chạy SQL Gateway trên máy cá nhân với cơ sở dữ liệu thực hành. Tài khoản mẫu chỉ có quyền đọc và thêm dòng trong bảng `sql_gateway.User`.

## Vai trò các lớp

- **Giỏ hàng CD** — `Product` biểu diễn đĩa CD, `LineItem` tính thành tiền của một dòng, và `Cart` quản lý các dòng trong giỏ. `ProductDAO` đọc bảng `Product` và chuyển từng dòng dữ liệu thành đối tượng `Product`.
- **SQL Gateway** — `SqlGatewayServlet` nhận câu SQL và chuyển kết quả đến JSP. `SqlGatewayDAO` thực thi câu lệnh qua JDBC, rồi trả về `SqlResult` chứa bảng kết quả hoặc số dòng bị ảnh hưởng.

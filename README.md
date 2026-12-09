# Bài thực hành JDBC — Chương 12

Hai ứng dụng dùng Java 17, Maven, Tomcat 10.1 và PostgreSQL.

| Bài | Mã nguồn | Cơ sở dữ liệu | WAR |
| --- | --- | --- | --- |
| Giỏ hàng CD | Thư mục gốc | [database/cd-list.sql](database/cd-list.sql) | `target/ch07cart.war` |
| SQL Gateway | [sql-gateway/](sql-gateway/) | [sql-gateway/database/sql-gateway.sql](sql-gateway/database/sql-gateway.sql) | `sql-gateway/target/sql-gateway.war` |

## 1. Chuẩn bị PostgreSQL trên máy

Trong pgAdmin, tạo hai database `cd_list` và `sql_gateway` nếu chưa có. Mở **Query Tool** trên từng database và chạy file SQL tương ứng trong bảng trên. Có thể chạy lại các file này mà dữ liệu mẫu không bị nhân đôi.

Tạo hai tài khoản ứng dụng. Thay mật khẩu ví dụ trước khi chạy.

```sql
CREATE USER cd_app WITH PASSWORD 'your-cd-password';
CREATE USER gateway_app WITH PASSWORD 'your-gateway-password';
```

Trong Query Tool của `cd_list`, chạy `GRANT SELECT ON TABLE public.product TO cd_app;`.
Trong Query Tool của `sql_gateway`, chạy `GRANT SELECT, INSERT ON TABLE public.users TO gateway_app;`.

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

Chép hai file WAR vào thư mục `webapps` của Tomcat. Khởi động Tomcat bằng `bin\catalina.bat run` trong cùng cửa sổ PowerShell để Tomcat đọc các biến môi trường. Mặc định cả hai kết nối PostgreSQL ở `127.0.0.1:5432`. Giỏ hàng có thể đổi URL JDBC qua `CD_DB_URL`. SQL Gateway có thể đổi cổng PostgreSQL qua `GATEWAY_DB_PORT`.

- **Giỏ hàng CD** — Mở `http://localhost:8080/ch07cart/`. Thêm một CD giá $14.95, đổi số lượng thành 2 và kiểm tra thành tiền $29.90. Sau đó xóa CD và quay lại danh sách.
- **SQL Gateway** — Mở `http://localhost:8080/sql-gateway/`. Chạy `SELECT * FROM users;`, thử câu lệnh dưới đây rồi chạy lại `SELECT` để thấy dòng mới. Chạy lại cùng câu `INSERT` để kiểm tra thông báo khi email bị trùng.

```sql
INSERT INTO users (email, first_name, last_name)
VALUES ('demo@example.com', 'Minh', 'Le');
```

Chạy SQL Gateway trên máy cá nhân với cơ sở dữ liệu thực hành. Tài khoản mẫu có quyền đọc và thêm dòng trong bảng `users`.

## 3. Chạy hai bài trên cùng Web Service Render

1. Tạo Render Postgres cùng khu vực với Web Service. Trong pgAdmin, dùng thông tin kết nối **External** của Render Postgres, đặt **SSL mode** thành `Require` và chạy [database/cd-list.sql](database/cd-list.sql) trên database đó.
2. Trong **Environment** của Web Service, đặt `CD_DB_URL` theo mẫu `jdbc:postgresql://<internal-host>:5432/<database>?sslmode=require`. Dùng tên host và database từ thông tin kết nối **Internal** của Render Postgres.
3. Đặt `CD_DB_USER` và `CD_DB_PASSWORD` theo thông tin PostgreSQL, bấm **Save and deploy**, rồi mở trang để kiểm tra bốn CD mẫu.

Dockerfile ở thư mục gốc đóng gói giỏ hàng ở `/` và SQL Gateway ở `/sql-gateway/`.

1. Trong pgAdmin, dùng kết nối **Render** đã đăng ký. Chạy riêng lệnh `CREATE DATABASE sql_gateway;` trong Query Tool của `cd_list`. Sau đó nhấn **Refresh** ở mục **Databases**.
2. Mở **Query Tool** của database `sql_gateway` vừa tạo và chạy [sql-gateway.sql](sql-gateway/database/sql-gateway.sql). Tiếp theo chạy các lệnh sau trong cùng database, với một mật khẩu riêng cho `gateway_app`.

```sql
CREATE ROLE gateway_app LOGIN PASSWORD 'replace-with-a-new-password' CONNECTION LIMIT 5;
GRANT CONNECT ON DATABASE sql_gateway TO gateway_app;
GRANT USAGE ON SCHEMA public TO gateway_app;
GRANT SELECT, INSERT ON TABLE public.users TO gateway_app;
```

3. Trong **Environment** của Web Service, thêm `GATEWAY_DB_URL` với giá trị `jdbc:postgresql://<internal-host>:5432/sql_gateway?sslmode=require`, `GATEWAY_DB_USER` với giá trị `gateway_app`, và `GATEWAY_DB_PASSWORD` với mật khẩu vừa đặt. Dùng cùng host nội bộ với giỏ hàng. Tài khoản này chỉ cần quyền đọc và thêm dữ liệu mẫu trong bảng `users`.
4. Chọn **Save, rebuild, and deploy**. Từ trang CD List, bấm **SQL Gateway**, rồi bấm **Execute** để kiểm tra câu `SELECT * FROM users;`.

## Vai trò các lớp

- **Giỏ hàng CD** — `Product` biểu diễn đĩa CD, `LineItem` tính thành tiền của một dòng, và `Cart` quản lý các dòng trong giỏ. `ProductDAO` đọc bảng `product` và chuyển từng dòng dữ liệu thành đối tượng `Product`.
- **SQL Gateway** — `SqlGatewayServlet` nhận câu SQL và chuyển kết quả đến JSP. `SqlGatewayDAO` thực thi câu lệnh qua JDBC, rồi trả về `SqlResult` chứa bảng kết quả hoặc số dòng bị ảnh hưởng.

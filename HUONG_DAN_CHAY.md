# Chạy EasySport trên Windows bằng Git Bash

Chạy các lệnh từ thư mục chứa `gradlew.bat`. Mỗi máy dùng MySQL riêng. Cần Android Studio với SDK 37, JDK 25 cho Gradle, Maven và MySQL 8 trở lên. Đặt `JAVA_HOME` trỏ tới JDK, thêm `mvn.cmd` và `mysql.exe` vào PATH. Kiểm tra bằng `mvn.cmd -version` và `mysql --version`.

## Lần đầu trên máy mới

1. Bật dịch vụ MySQL. Tạo database **mới** bằng lệnh dưới đây. Nhập mật khẩu MySQL khi được hỏi.

```bash
bash database/init-local.sh
```

Nếu MySQL chưa có trong PATH, chỉ định đường dẫn thực tế, ví dụ `MYSQL_BIN="/d/MySQL/bin/mysql.exe" bash database/init-local.sh`. Có thể đặt `MYSQL_USER` và `MYSQL_PORT` nếu khác root và 3306. Tài khoản khởi tạo cần quyền tạo database.

Kết quả dự kiến gồm 797 địa điểm, 1.124 sân con, 1.116 tài nguyên và 3 giải mẫu. Lệnh dừng nếu `easysport_team` đã tồn tại. Không dùng `--force`. Không nhập thêm các file SQL cũ. Nếu đã có database EasySport và cấu hình riêng, giữ nguyên chúng và bỏ qua phần khởi tạo này.

2. Tạo cấu hình cá nhân ngoài repo. Lệnh sao chép giữ nguyên file đã có.

```bash
mkdir -p ~/.easysport
cp -n backend/database.properties.example ~/.easysport/database.properties
notepad.exe "$(cygpath -w ~/.easysport/database.properties)"
```

Điền tài khoản, mật khẩu và cổng MySQL. Chỉ trên database mẫu mới, đặt `app.seed-demo=true` ở lần khởi động đầu để tạo tài khoản. Chờ thông báo khởi động thành công của EasySport sau khi tạo kho. Đổi lại thành `false` cho những lần sau. Không bật chế độ này trên dữ liệu thật.

## Mỗi lần chạy

1. Gõ `./run-backend.bat` và giữ cửa sổ này mở. Kiểm tra [danh sách sân](http://127.0.0.1:8080/api/courts). Nếu cổng 8080 đã có EasySport đang chạy thì dùng lại tiến trình đó.
2. Mở thư mục gốc bằng Android Studio, đồng bộ Gradle và bật máy ảo hoặc kết nối điện thoại đã bật gỡ lỗi USB. Bản debug dùng `http://127.0.0.1:8080`. Nếu máy có cấu hình cũ, sửa dòng `API_BASE_URL=http://127.0.0.1:8080` trong `local.properties`, rồi build lại. Không ghi đè dòng `sdk.dir`. Biến môi trường `API_BASE_URL` được ưu tiên nếu có.
3. Trong Git Bash thứ hai, chạy hai lệnh sau. Nếu SDK cài ở thư mục khác, thay đường dẫn đến ADB. Khi có nhiều thiết bị, thay lệnh thứ hai bằng `adb -s <serial> reverse tcp:8080 tcp:8080` với đúng đường dẫn ADB và mã thiết bị từ lệnh thứ nhất.

```bash
ADB="$(cygpath -u "$LOCALAPPDATA")/Android/Sdk/platform-tools/adb.exe"
"$ADB" devices
"$ADB" reverse tcp:8080 tcp:8080
```

4. Chọn cấu hình **app**, thiết bị vừa kết nối và **Run**. Khi máy ảo khởi động lại, chạy lại lệnh reverse. Máy đã cài SDK ở ổ D có thể đặt `ADB=/d/SDK/platform-tools/adb.exe`.

### Tài khoản mẫu trên database mới

| Vai trò | Email |
|---|---|
| Khách hàng | nguyenvana@gmail.com |
| Chủ sân | owner@easysport.vn |
| Nhân viên | staff@easysport.vn |

Mật khẩu mẫu là `123456`. Chỉ dùng cho máy phát triển cá nhân, giữ backend trên địa chỉ loopback. Các máy không tự đồng bộ đơn đặt sân.

## Tùy chọn

- **Email đăng ký** cần `MAILJET_API_KEY`, `MAILJET_SECRET_KEY` và `MAILJET_SENDER_EMAIL` của người chạy. Đặt bằng biến môi trường Windows và khởi động lại backend.
- **Bản đồ** dùng `MAPS_API_KEY` cá nhân trong `local.properties` nếu muốn dùng Google Maps. Khi thiếu khóa, ứng dụng có bản đồ OpenStreetMap.
- **SePay Sandbox** cần [cấu hình IPN](docs/SEPAY_SANDBOX_SETUP.md). Chạy `./run-ngrok.bat` sau khi đã cài ngrok và thiết lập authtoken cá nhân. Script chỉ chuyển tiếp IPN và các trang trả kết quả, không công khai toàn bộ API. Không dùng URL ngrok này làm `API_BASE_URL`.

Không chia sẻ khóa, mật khẩu MySQL, file `local.properties`, file cấu hình cá nhân hay bản dump có thông tin khách hàng.

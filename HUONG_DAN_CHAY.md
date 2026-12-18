# Chạy EasySport trên Windows

Cần Android Studio, JDK, Maven và MySQL đã cấu hình cho EasySport.

1. **Backend** — Bật MySQL, mở `run-backend.bat` ở thư mục gốc và giữ cửa sổ này mở. Khi [API sân](http://localhost:8080/api/courts) trả về JSON, backend đã sẵn sàng.
2. **Kết nối** — Mở thư mục gốc bằng Android Studio. Trong `local.properties`, đặt `API_BASE_URL=http://10.0.2.2:8080` rồi chọn **Sync Project with Gradle Files**.
3. **Ứng dụng** — Chọn cấu hình `app`, chọn máy ảo Android rồi nhấn **Run ▶**.

Nếu dùng điện thoại thật, bật **Gỡ lỗi USB**, kết nối cáp và chạy `adb reverse tcp:8080 tcp:8080` trước khi nhấn **Run**.

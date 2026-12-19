# EasySport

**Ứng dụng Android đặt và quản lý sân thể thao · Nhóm 7**

EasySport kết nối người chơi, chủ sân và nhân viên trên cùng một lịch sân. Người chơi tìm sân bóng đá, cầu lông hoặc pickleball, chọn giờ trống và thanh toán. Nhân viên dùng chính đơn đó để nhận sân, ghi dịch vụ và thu phần còn thiếu. Chủ sân theo dõi doanh thu, hàng hóa và bàn giao cuối ca.

[Cài đặt lần đầu](#cai-dat) · [Chạy hằng ngày](#chay-app) · [Tài khoản mẫu](#tai-khoan) · [SePay và ngrok](#sepay) · [Xử lý lỗi](#loi)

## Chức năng theo vai trò

| Vai trò | Chức năng chính |
| --- | --- |
| Khách hàng | Đăng ký và xác thực email, khôi phục mật khẩu, tìm sân theo vị trí và giá, xem bản đồ, đặt một buổi hoặc lịch cố định, thanh toán, quản lý ví và lượt đặt bù, nhận thông báo, đọc tin và đăng ký giải. |
| Chủ sân | Quản lý chi nhánh, sân con, bảng giá và nhân viên. Phân ca, duyệt bàn giao két, xem thống kê, quản lý kho và nhà cung cấp, xử lý yêu cầu đổi lịch hoặc hoàn ví, tổ chức giải đấu. |
| Nhân viên | Chấm công, tạo đơn tại quầy, nhận và trả sân, gia hạn, bán hàng, kiểm kê, thu tiền mặt hoặc QR, cập nhật kết quả thi đấu và nộp báo cáo cuối ca. |

Khi đặt sân trực tuyến, khách có **5 phút để thanh toán** và thêm **1 phút để xác minh**. Với đơn lẻ, khách có thể trả đủ hoặc cọc 30% rồi thanh toán phần còn lại tại sân. Xem [quy tắc giữ sân](docs/COURT_HOLD_SPECIFICATION.md).

## Công nghệ và cấu trúc

| Thư mục | Nội dung |
| --- | --- |
| [app/](app/) | Android, Kotlin, Jetpack Compose, Navigation, Room, Google Maps và OpenStreetMap. |
| [backend/](backend/) | API REST viết bằng Java, Spring Boot và Spring Data JPA. Maven quản lý thư viện và chạy kiểm thử. |
| [database/](database/) | Cấu trúc MySQL, danh mục sân, dữ liệu giải đấu mẫu và script tạo database local. |
| [docs/](docs/) | Hướng dẫn tích hợp bản đồ, SePay Sandbox và chính sách chuyển tiếp ngrok. |

Khi chạy local, ứng dụng kết nối tới Spring Boot qua ADB trên cổng `8080`. Backend đọc và ghi MySQL trên máy phát triển. **Mỗi thành viên có database riêng.** Muốn thử cả ba vai trò trên cùng một đơn, hãy kết nối các thiết bị tới cùng một backend.

<a id="cai-dat"></a>

## Cài đặt lần đầu trên Windows

Các lệnh dưới đây dùng **Git Bash**. Nếu bạn đã có database EasySport hoạt động và có file `~/.easysport/database.properties`, giữ nguyên cấu hình đó và chuyển đến [Chạy hằng ngày](#chay-app).

### 1. Chuẩn bị công cụ

| Công cụ | Cấu hình cần có |
| --- | --- |
| Git for Windows | Dùng Git Bash để chạy các lệnh trong hướng dẫn. |
| Android Studio | Cài Android SDK Platform 37 và Platform-Tools. Dùng máy ảo hoặc điện thoại từ Android 7.0, API 24 trở lên. |
| JDK và Maven | Dự án đặt JDK 25 cho Gradle. Trỏ `JAVA_HOME` tới thư mục JDK và thêm Maven vào `PATH`. Repo đã có Gradle Wrapper. |
| MySQL | MySQL Server 8 trở lên, trình dòng lệnh `mysql.exe` và tài khoản có quyền tạo database. |

Kiểm tra công cụ trước khi chạy. Dòng `Java version` trong kết quả Maven cho biết JDK mà backend sẽ dùng.

```bash
git --version
mvn.cmd -version
mysql --version
```

### 2. Lấy mã nguồn

Nếu chưa có dự án, chạy hai lệnh sau tại thư mục muốn lưu mã nguồn.

```bash
git clone --branch codex/easysport-next https://github.com/WBCmonocyte/Mobile-App.git
cd Mobile-App
```

Nếu đã có repo, mở Git Bash tại thư mục chứa `gradlew.bat`. Kiểm tra `git status` và lưu các thay đổi đang làm trước khi chuyển nhánh.

```bash
git fetch origin
git switch codex/easysport-next
git pull --ff-only origin codex/easysport-next
```

Chạy các bước tiếp theo từ thư mục gốc của repo.

### 3. Khởi tạo MySQL

Bật dịch vụ MySQL trên Windows, sau đó chạy lệnh dưới đây và nhập mật khẩu MySQL khi được hỏi.

```bash
bash database/init-local.sh
```

Script tạo database `easysport_team`, nhập cấu trúc bảng, danh mục sân và giải mẫu. Kết quả dự kiến là **797 địa điểm, 1.124 sân con, 1.116 tài nguyên sân và 3 giải đấu**. Nếu database đã tồn tại, script dừng để giữ dữ liệu. Không dùng `--force` và không nhập thêm các bản SQL cũ.

Mặc định script dùng `root` tại `127.0.0.1:3306`. Nếu MySQL nằm ngoài `PATH` hoặc dùng tài khoản khác, thay các giá trị trong lệnh dưới đây và dùng **thay cho** lệnh khởi tạo ở trên.

```bash
MYSQL_BIN="/d/MySQL/bin/mysql.exe" MYSQL_USER="root" MYSQL_PORT=3306 bash database/init-local.sh
```

### 4. Cấu hình backend

Sao chép [mẫu kết nối MySQL](backend/database.properties.example) vào thư mục cá nhân. Tùy chọn `-n` giữ lại file đã có.

```bash
mkdir -p ~/.easysport
cp -n backend/database.properties.example ~/.easysport/database.properties
notepad.exe "$(cygpath -w ~/.easysport/database.properties)"
```

- Điền `spring.datasource.username` và `spring.datasource.password` bằng tài khoản MySQL trên máy bạn. Kiểm tra tên database và cổng trong `spring.datasource.url`.
- Chỉ với database mẫu vừa tạo, đặt `app.seed-demo=true` cho lần khởi động đầu tiên. Sau khi backend tạo xong tài khoản và dữ liệu mẫu, đổi lại thành `false` và lưu file cho lần chạy tiếp theo.
- Giữ `server.address=127.0.0.1` khi dùng tài khoản mẫu. Không đưa mật khẩu, khóa API hay file cấu hình cá nhân lên Git.

<a id="chay-app"></a>

## Chạy hằng ngày

### 1. Bật MySQL và chạy backend

Trong cửa sổ Git Bash thứ nhất, chạy lệnh sau và giữ cửa sổ mở.

```bash
./run-backend.bat
```

Đợi EasySport báo khởi động thành công. Lần đầu có thể lâu hơn vì backend cần khởi tạo kho hàng. Mở [API danh sách sân](http://127.0.0.1:8080/api/courts) hoặc kiểm tra từ một cửa sổ khác.

```bash
curl -sS -o /dev/null -w "HTTP %{http_code}\n" http://127.0.0.1:8080/api/courts
```

Kết quả mong đợi là `HTTP 200`. Nếu backend đang chạy ở cổng này, dùng lại tiến trình hiện tại.

### 2. Kết nối Android

Mở thư mục gốc bằng Android Studio, đồng bộ Gradle rồi khởi động máy ảo. Nếu dùng điện thoại, bật **Gỡ lỗi USB**, kết nối cáp và cho phép máy tính gỡ lỗi.

Trong Git Bash thứ hai, xác định vị trí ADB và xem danh sách thiết bị.

```bash
ADB="$(cygpath -u "${ANDROID_HOME:-$LOCALAPPDATA/Android/Sdk}")/platform-tools/adb.exe"
"$ADB" devices
```

Nếu Android SDK đặt ở `D:\SDK`, dùng `ADB=/d/SDK/platform-tools/adb.exe` rồi chạy lại `"$ADB" devices`.

Khi chỉ có một thiết bị ở trạng thái `device`, chuyển tiếp cổng bằng lệnh sau.

```bash
"$ADB" reverse tcp:8080 tcp:8080
"$ADB" reverse --list
```

Nếu kết nối nhiều thiết bị, chỉ định đúng mã trong danh sách. Ví dụ với Pixel 5 có mã `emulator-5554`, dùng `"$ADB" -s emulator-5554 reverse tcp:8080 tcp:8080`. Chạy lại lệnh sau khi khởi động lại máy ảo hoặc kết nối lại điện thoại.

### 3. Mở ứng dụng

Trong Android Studio, chọn cấu hình **app**, chọn đúng thiết bị và nhấn **Run ▶**. Bản debug mặc định gọi `http://127.0.0.1:8080`.

Nếu máy từng chạy bản Railway, kiểm tra biến môi trường `API_BASE_URL` và file `local.properties`. Biến môi trường được ưu tiên. Giữ nguyên dòng `sdk.dir`, sửa dòng bên dưới nếu cần rồi đồng bộ Gradle và chạy lại app.

```properties
API_BASE_URL=http://127.0.0.1:8080
```

<a id="tai-khoan"></a>

## Tài khoản mẫu

Các tài khoản này được tạo khi chạy backend lần đầu với `app.seed-demo=true` trên database mẫu. Mật khẩu chung là `123456`. Chỉ dùng trong môi trường phát triển cá nhân.

| Vai trò | Email | Thao tác nên thử |
| --- | --- | --- |
| Khách hàng | `nguyenvana@gmail.com` | Mở Đặt sân, chọn một môn rồi chạm lại để bỏ lọc. |
| Chủ sân | `owner@easysport.vn` | Mở danh sách chi nhánh, kiểm tra bảng giá và lịch phân ca. |
| Nhân viên | `staff@easysport.vn` | Mở Ca & Két để kiểm tra ca được phân công trước khi thao tác tại quầy. |

## Tích hợp tùy chọn

Bạn có thể đăng nhập bằng tài khoản mẫu và tra cứu sân trước khi cấu hình các dịch vụ dưới đây.

### Email và bản đồ

- **Mailjet** dùng để gửi mã đăng ký và khôi phục mật khẩu. Cấu hình các biến môi trường Windows `MAILJET_API_KEY`, `MAILJET_SECRET_KEY` và `MAILJET_SENDER_EMAIL`, sau đó khởi động lại backend.
- **Google Maps** dùng khóa `MAPS_API_KEY` trong `local.properties`. Khi thiếu khóa, ứng dụng dùng OpenStreetMap. Xem [hướng dẫn bản đồ](docs/GOOGLE_MAPS_SETUP.md).

<a id="sepay"></a>

### SePay Sandbox và ngrok

1. Cài ngrok và cấu hình authtoken của bạn. Từ thư mục gốc, chạy `./run-ngrok.bat` trong cửa sổ Git Bash riêng. Giữ cửa sổ mở và sao chép tên miền HTTPS.
2. Sao chép [mẫu SePay](backend/application-sepay.properties.example) thành `~/.easysport/sepay.properties`. Điền `SEPAY_MERCHANT_ID`, `SEPAY_SECRET_KEY` và `SEPAY_IPN_SECRET`. Bỏ dấu `#` ở dòng `APP_PUBLIC_URL`, điền tên miền HTTPS rồi khởi động lại backend.
3. Trên SePay, mở **Cổng thanh toán → Cấu hình → IPN** trong **Test Mode**. Bật IPN, chọn **Secret Key**, nhập khóa trùng với `SEPAY_IPN_SECRET` và chọn `application/json`.

| Nơi cấu hình | Giá trị ví dụ |
| --- | --- |
| `API_BASE_URL` của Android | `http://127.0.0.1:8080` |
| `APP_PUBLIC_URL` của backend | `https://your-domain.ngrok-free.dev` |
| IPN URL trên SePay | `https://your-domain.ngrok-free.dev/api/payments/sepay/ipn` |

Thay tên miền ví dụ bằng tên miền ngrok đang chạy. Chính sách [sepay-ngrok.yml](docs/sepay-ngrok.yml) chỉ chuyển tiếp IPN và các trang trả kết quả. Truy cập trang gốc có thể nhận `404`. Nếu dùng chung tài khoản Sandbox, thống nhất máy nhận IPN trước khi đặt sân để thông báo đến đúng database đã tạo đơn.

Xem [hướng dẫn kiểm thử SePay](docs/SEPAY_SANDBOX_SETUP.md) để đối chiếu hóa đơn và nhật ký IPN.

## Build và kiểm thử

Chạy từ thư mục gốc. Hai lệnh đầu không yêu cầu thiết bị Android. Lệnh cuối cần máy ảo hoặc điện thoại đã kết nối.

```bash
./gradlew.bat :app:assembleDebug :app:testDebugUnitTest
mvn.cmd -f backend/pom.xml test
./gradlew.bat :app:connectedDebugAndroidTest
```

APK debug được tạo tại `app/build/outputs/apk/debug/app-debug.apk`.

<a id="loi"></a>

## Xử lý lỗi thường gặp

| Hiện tượng | Cách kiểm tra |
| --- | --- |
| `mysql: command not found` | Thêm thư mục `bin` của MySQL vào PATH hoặc đặt `MYSQL_BIN` khi khởi tạo. |
| `Access denied` khi khởi động backend | Đối chiếu tài khoản, mật khẩu, cổng và quyền trên database được khai báo trong `~/.easysport/database.properties`. |
| Android Studio báo máy ảo đã chạy | Xem `"$ADB" devices` và chọn máy ảo đang ở trạng thái `device`. Tránh mở thêm một bản của cùng máy ảo. |
| Máy tính mở được API nhưng app không kết nối | Kiểm tra `API_BASE_URL` và chạy lại ADB reverse trên đúng thiết bị. |
| Bản đồ không tìm thấy sân | Chạm lại môn đã chọn để bỏ lọc, xóa từ khóa và kiểm tra GPS. Khi có vị trí, mục tìm gần bạn giới hạn trong bán kính 5 km. |
| SePay đã báo thành công nhưng app vẫn chờ | Kiểm tra tên miền, đường dẫn IPN, nhật ký phản hồi và mã hóa đơn. Không thanh toán lại trước khi đối soát. |

## Nhóm thực hiện

| Thành viên | Phụ trách | Đóng góp |
| --- | --- | ---: |
| Lưu Khánh Toàn | Chức năng khách hàng | 36% |
| Đỗ Ngọc Ngài | Chức năng chủ sân | 32% |
| Đoàn Hoàng Nam | Chức năng nhân viên | 32% |

# Sân cầu lông và pickleball Hà Nội

Danh mục ngày 18/12/2026 dùng cho EasySport local. Tệp CSV lưu đường dẫn nguồn theo từng dòng từ [LOOL cầu lông](https://lool.vn/san/cau-long-ha-noi) và [LOOL pickleball](https://lool.vn/san/pickleball-ha-noi).

- 613 dòng `insert` gồm 116 mục cầu lông và 497 mục pickleball. Có 602 đường dẫn địa điểm riêng biệt. 11 địa điểm có hai môn nên mỗi môn có một mã sân.
- 28 dòng `coordinates` dành cho các sân cũ khớp tên và địa chỉ sau khi chuẩn hóa, cùng quận/huyện và môn. Chỉ bổ sung khi cả hai tọa độ còn trống.
- Chọn mục có đặt trực tuyến ở nguồn, có địa chỉ và tọa độ trong Hà Nội. Lọc các tên thử nghiệm, sân nội bộ, so khớp tên và địa chỉ với danh mục cũ, loại các điểm mới cùng môn cách nhau dưới 60 m. Cách lọc này có thể bỏ sót sân gần nhau hoặc còn trùng khi nguồn ghi khác tên và tọa độ.
- Quận/huyện dùng để lọc theo danh mục cũ của ứng dụng. Suy ra từ tọa độ và ranh giới giản lược [geoBoundaries gbOpen VNM ADM2](https://www.geoboundaries.org/api/current/gbOpen/VNM/ADM2/) của OCHA ROAP và Chính phủ Việt Nam, [CC BY 3.0 IGO](https://creativecommons.org/licenses/by/3.0/igo/). Khu vực gần ranh giới có thể khác địa chỉ nguồn. Giữ địa chỉ nguồn để đối chiếu.

Mỗi mục mới có một sân con và một tài nguyên để thử giữ chỗ. Giá mẫu mỗi giờ là 80.000 đồng cho cầu lông và 150.000 đồng cho pickleball. Lịch trống do EasySport local quản lý. Chưa xác minh giá, số sân, mái che hoặc lịch thực với chủ sân. Không tạo đánh giá hay tài khoản chủ sân. Ứng dụng nhận diện giá mẫu theo tiền tố `hn_l_`.

## Nhập lại trên bản sao MySQL dùng cùng danh mục gốc

Sao lưu trước khi chạy. Từ thư mục dự án, dùng Command Prompt trên Windows với Python 3 và MySQL CLI trong PATH.

```bat
python database/import_hanoi_racket.py > hanoi-import.sql && mysql -u easysport_local -p --default-character-set=utf8mb4 easysport_railway_local < hanoi-import.sql
```

Chạy trong một giao dịch. MySQL bỏ qua mã sân đã có, kể cả sân đã được chỉnh sửa sau lần nhập trước. Không dùng tùy chọn `--force`. Trên cơ sở dữ liệu khác, đối chiếu lại mã, tên và địa chỉ trước khi chạy vì mã sân có thể khác.

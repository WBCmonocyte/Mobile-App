-- EasySport | Dữ liệu kiểm thử Đặt sân cho bóng đá, cầu lông và Pickleball.
-- Chọn schema MySQL 8+ đã có courts, court_fields, court_resources và các cột city, district.
-- Xem booking_catalog_hanoi.md để biết nguồn, giả định và cách nghiệm thu.
SET NAMES utf8mb4;

DROP TEMPORARY TABLE IF EXISTS es_bc_venues, es_bc_fields, es_bc_resources, es_bc_missing, es_bc_aliases, es_bc_targets;
CREATE TEMPORARY TABLE es_bc_venues LIKE courts;
CREATE TEMPORARY TABLE es_bc_fields LIKE court_fields;
CREATE TEMPORARY TABLE es_bc_resources LIKE court_resources;
CREATE TEMPORARY TABLE es_bc_missing AS SELECT id FROM courts WHERE FALSE;
CREATE TEMPORARY TABLE es_bc_aliases AS SELECT id AS alias_id, id AS source_id FROM courts WHERE FALSE;
CREATE TEMPORARY TABLE es_bc_targets AS SELECT id AS court_id, id AS source_id FROM courts WHERE FALSE;

-- Tên và địa chỉ lấy từ các bộ nguồn đã thu thập. Giờ nguồn trong chú thích dùng để đối soát.


INSERT INTO es_bc_venues (id, name, address, city, district, sport_type, indoor, price_per_hour, morning_price, afternoon_price, evening_price, latitude, longitude, image_res_name) VALUES
    ('hanoi_fb_hoang_cau', 'Sân bóng đá Hoàng Cầu', 'Số 69 Phố Hoàng Cầu, Phường Ô Chợ Dừa, Quận Đống Đa, Hà Nội', 'Hà Nội', 'Đống Đa', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 21.0189, 105.8236, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_thuy_loi', 'Sân bóng đá Đại học Thủy Lợi', 'Số 175 Phố Tây Sơn, Phường Trung Liệt, Quận Đống Đa, Hà Nội', 'Hà Nội', 'Đống Đa', 'Bóng đá', 0, 550000, 350000, 550000, 650000, 21.0076, 105.8247, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_y_ha_noi', 'Sân bóng Đại học Y Hà Nội', 'Số 1 Phố Tôn Thất Tùng, Phường Kim Liên, Quận Đống Đa, Hà Nội', 'Hà Nội', 'Đống Đa', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 21.0033, 105.8318, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_cong_doan', 'Sân bóng Đại học Công Đoàn', 'Số 169 Phố Tây Sơn, Phường Quang Trung, Quận Đống Đa, Hà Nội', 'Hà Nội', 'Đống Đa', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 21.0102, 105.8239, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_phuc_xa', 'Sân bóng đá Phúc Xá', 'Khu thể thao bãi Phúc Xá, Phường Phúc Xá, Quận Ba Đình, Hà Nội', 'Hà Nội', 'Ba Đình', 'Bóng đá', 0, 400000, 250000, 400000, 500000, 21.0468, 105.8485, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_bach_khoa', 'Sân vận động Bách Khoa', 'Số 1 Phố Tạ Quang Bửu, Phường Bách Khoa, Quận Hai Bà Trưng, Hà Nội', 'Hà Nội', 'Hai Bà Trưng', 'Bóng đá', 0, 550000, 350000, 550000, 650000, 21.0049, 105.8447, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_kinh_te_quoc_dan', 'Sân bóng Đại học Kinh Tế Quốc Dân', 'Số 207 Đường Giải Phóng, Phường Đồng Tâm, Quận Hai Bà Trưng, Hà Nội', 'Hà Nội', 'Hai Bà Trưng', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 21.0012, 105.8425, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_vo_thi_sau', 'Sân bóng đá Công viên Tuổi Trẻ', 'Số 99 Phố Võ Thị Sáu, Phường Thanh Nhàn, Quận Hai Bà Trưng, Hà Nội', 'Hà Nội', 'Hai Bà Trưng', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 21.0084, 105.8529, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_nguyen_khoai', 'Sân bóng đá Hồng Hà Nguyễn Khoái', 'Số 463 Đường Nguyễn Khoái, Phường Vĩnh Tuy, Quận Hai Bà Trưng, Hà Nội', 'Hà Nội', 'Hai Bà Trưng', 'Bóng đá', 0, 400000, 250000, 400000, 500000, 21.0019, 105.8715, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_ha_noi_water_khu_lien_hop', 'Sân bóng Công ty Cấp nước Hà Nội', 'Số 44 Phố Yên Phụ, Phường Trúc Bạch, Quận Ba Đình, Hà Nội', 'Hà Nội', 'Ba Đình', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 21.0492, 105.8421, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_dong_da_dang_tien_dong', 'Sân bóng Đặng Tiến Đông', 'Ngõ 178 Phố Đặng Tiến Đông, Phường Trung Liệt, Quận Đống Đa, Hà Nội', 'Hà Nội', 'Đống Đa', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 21.0125, 105.8214, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_dong_da_hao_nam', 'Sân bóng Hào Nam', 'Ngõ 8A Phố Vũ Thạnh, Phường Ô Chợ Dừa, Quận Đống Đa, Hà Nội', 'Hà Nội', 'Đống Đa', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 21.0264, 105.8276, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_dong_da_hao_nam_cat_linh', 'Sân bóng Cát Linh', 'Ngõ 33 Phố Cát Linh, Phường Cát Linh, Quận Đống Đa, Hà Nội', 'Hà Nội', 'Đống Đa', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 21.0312, 105.8315, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_ba_dinh_doi_can', 'Sân bóng Đội Cấn', 'Ngõ 279 Phố Đội Cấn, Phường Liễu Giai, Quận Ba Đình, Hà Nội', 'Hà Nội', 'Ba Đình', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 21.0365, 105.8184, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_dong_da_chua_boc', 'Sân bóng Học viện Ngân Hàng', 'Số 12 Phố Chùa Bộc, Phường Quang Trung, Quận Đống Đa, Hà Nội', 'Hà Nội', 'Đống Đa', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 21.0089, 105.8294, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_phong_khong_khong_quan', 'Sân bóng Phòng Không Không Quân', 'Số 3 Đường Lê Trọng Tấn, Phường Khương Mai, Quận Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Bóng đá', 0, 600000, 400000, 600000, 700000, 20.9997, 105.8336, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_khuong_dinh', 'Sân bóng đá Khương Đình', 'Ngõ 460 Đường Khương Đình, Phường Hạ Đình, Quận Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 20.9882, 105.8153, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_thuong_dinh', 'Sân bóng Thượng Đình', 'Số 129 Phố Nguyễn Trãi, Phường Thượng Đình, Quận Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 21.0008, 105.8164, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_ha_dinh', 'Sân bóng Hạ Đình', 'Ngõ 342 Đường Khương Đình, Phường Hạ Đình, Quận Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 20.9912, 105.8128, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_quan_he_giao_thong', 'Sân bóng Đại học Giao Thông Vận Tải', 'Số 3 Phố Cầu Giấy, Phường Láng Thượng, Quận Đống Đa, Hà Nội', 'Hà Nội', 'Đống Đa', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 21.0284, 105.8028, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_chua_lang', 'Sân bóng Chùa Láng', 'Số 112 Phố Chùa Láng, Phường Láng Thượng, Quận Đống Đa, Hà Nội', 'Hà Nội', 'Đống Đa', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 21.0232, 105.8016, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_su_pham', 'Sân vận động Đại học Sư Phạm Hà Nội', 'Số 136 Đường Xuân Thủy, Phường Dịch Vọng Hậu, Quận Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Bóng đá', 0, 550000, 350000, 550000, 650000, 21.0374, 105.7836, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_nghia_do', 'Sân bóng đá Nghĩa Đô', 'Số 100 Phố Nghĩa Dũng, Phường Phúc Xá, Quận Ba Đình, Hà Nội', 'Hà Nội', 'Ba Đình', 'Bóng đá', 0, 400000, 250000, 400000, 500000, 21.0487, 105.8456, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_quan_ngua', 'Sân bóng Cung thể thao Quần Ngựa', 'Số 30 Phố Văn Cao, Phường Liễu Giai, Quận Ba Đình, Hà Nội', 'Hà Nội', 'Ba Đình', 'Bóng đá', 0, 550000, 350000, 550000, 650000, 21.0396, 105.8174, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_nhat_tan_an_duong_vuong', 'Sân bóng Nhật Tân', 'Ngõ 464 Đường Âu Cơ, Phường Nhật Tân, Quận Tây Hồ, Hà Nội', 'Hà Nội', 'Tây Hồ', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 21.0821, 105.8239, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_xuan_la', 'Sân bóng Xuân La', 'Ngõ 36 Phố Xuân La, Phường Xuân La, Quận Tây Hồ, Hà Nội', 'Hà Nội', 'Tây Hồ', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 21.0573, 105.8032, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_thanh_xuan_khuong_trung', 'Sân bóng Đầm Hồng 1 Khương Trung', 'Ngõ 93 Phố Hoàng Văn Thái, Phường Khương Trung, Quận Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 20.9908, 105.8236, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_tay_ho_an_duong_nghi_tam', 'Sân bóng Nghi Tàm An Dương', 'Ngách 35 Ngõ 76 Đường An Dương, Phường Yên Phụ, Quận Tây Hồ, Hà Nội', 'Hà Nội', 'Tây Hồ', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 21.0558, 105.8398, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_hoang_mai_kim_luy_tan_mai', 'Sân bóng Tân Mai', 'Đường Tân Mai, Phường Tân Mai, Quận Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 20.9882, 105.8524, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_hoang_mai_den_lu', 'Sân bóng Công viên Đền Lừ', 'Khu công viên Đền Lừ, Phường Hoàng Văn Thụ, Quận Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 20.9859, 105.8582, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_hoang_mai_vinh_tuy_linh_nam', 'Sân bóng Vĩnh Hưng Lĩnh Nam', 'Số 126 Phố Vĩnh Hưng, Phường Vĩnh Hưng, Quận Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Bóng đá', 0, 400000, 250000, 400000, 500000, 20.9935, 105.8778, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_hai_ba_trung_vinh_tuy_time_city', 'Sân bóng Times City Minh Khai', 'Số 458 Đường Minh Khai, Phường Vĩnh Tuy, Quận Hai Bà Trưng, Hà Nội', 'Hà Nội', 'Hai Bà Trưng', 'Bóng đá', 0, 550000, 350000, 550000, 650000, 20.9961, 105.8672, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_ba_dinh_hoang_hoa_tham', 'Sân bóng Hoàng Hoa Thám', 'Số 262 Phố Hoàng Hoa Thám, Phường Thụy Khuê, Quận Ba Đình, Hà Nội', 'Hà Nội', 'Ba Đình', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 21.0421, 105.8198, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_thanh_lam_green_park', 'Sân bóng Thành Lâm Green Park', 'Lô C4 Khu đô thị mới Dịch Vọng, Phường Dịch Vọng, Quận Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Bóng đá', 0, 550000, 350000, 550000, 650000, 21.0269, 105.7925, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_mai_dich', 'Sân bóng Trường Múa Mai Dịch', 'Khu văn hóa nghệ thuật Mai Dịch, Đường Hồ Tùng Mậu, Quận Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 21.0392, 105.7761, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_trung_kinh_ha', 'Sân bóng Trung Kính Hạ', 'Ngõ 43 Đường Trung Kính, Phường Trung Hòa, Quận Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 21.0183, 105.7972, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_nguyen_chanh', 'Sân bóng đá Nguyễn Chánh', 'Lô A4 Phố Nguyễn Chánh, Phường Trung Hòa, Quận Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 21.0118, 105.7938, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_yen_hoa_nam_trung_yen', 'Sân bóng Yên Hòa Nam Trung Yên', 'Khu đô thị Nam Trung Yên, Phường Yên Hòa, Quận Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 21.0163, 105.7891, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_duy_tan', 'Sân bóng Duy Tân', 'Số 78 Phố Duy Tân, Phường Dịch Vọng Hậu, Quận Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 21.0315, 105.7828, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_cuong_quoc', 'Sân bóng đá Cường Quốc', 'Khu đô thị Kiến Hưng, Phường Kiến Hưng, Quận Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 20.9572, 105.7869, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_thanh_phat_hoang_mai', 'Sân bóng đá Thanh Phát Hoàng Mai', 'Số 2 Đường Kim Giang, Phường Đại Kim, Quận Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 20.9825, 105.8196, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_bo_cong_an_nguyen_xien', 'Sân bóng Trung tâm TDTT Bộ Công An', 'Đường Nguyễn Xiển, Phường Đại Kim, Quận Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Bóng đá', 0, 550000, 350000, 550000, 650000, 20.9784, 105.8126, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_dinh_cong', 'Sân bóng Định Công', 'Khu đô thị mới Định Công, Phường Định Công, Quận Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 20.9854, 105.8341, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_linh_dam', 'Sân bóng Bán đảo Linh Đàm', 'Khu đô thị Bán đảo Linh Đàm, Phường Hoàng Liệt, Quận Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 20.9678, 105.8285, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_gamuda', 'Sân bóng Công viên Gamuda', 'Khu đô thị Gamuda Gardens, Phường Trần Phú, Quận Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 20.9734, 105.8647, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_phap_van', 'Sân bóng Khu đô thị Pháp Vân', 'Khu đô thị Pháp Vân - Tứ Hiệp, Phường Hoàng Liệt, Quận Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 20.9632, 105.8458, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_hoang_liet', 'Sân bóng Hoàng Liệt', 'Số 1 Đường Bằng Liệt, Phường Hoàng Liệt, Quận Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Bóng đá', 0, 400000, 250000, 400000, 500000, 20.9658, 105.8234, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_tan_trieu', 'Sân bóng Tổng cục 5 Tân Triều', 'Khu đô thị Tổng cục 5, Xã Tân Triều, Huyện Thanh Trì, Hà Nội (sát VĐ3)', 'Hà Nội', 'Thanh Trì', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 20.9731, 105.8042, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_nguyen_xien_ha_dinh', 'Sân bóng Nguyễn Xiển - Hạ Đình', 'Ngõ 286 Đường Nguyễn Xiển, Phường Hạ Đình, Quận Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 20.9875, 105.8078, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_kim_giang', 'Sân bóng Kim Giang', 'Số 64 Phố Kim Giang, Phường Kim Giang, Quận Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 20.9897, 105.8169, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_khuat_duy_tien', 'Sân bóng Khuất Duy Tiến', 'Số 166 Đường Khuất Duy Tiến, Phường Nhân Chính, Quận Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 20.9972, 105.7978, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_nguyen_tuan', 'Sân bóng số 9 Lê Văn Thiêm - Nguyễn Tuân', 'Số 9 Phố Lê Văn Thiêm, Phường Nhân Chính, Quận Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 21.0028, 105.8009, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_mic_nguyen_trai', 'Sân bóng MIC Nguyễn Trãi', 'Số 1 Đường Lương Thế Vinh, Phường Trung Văn, Quận Nam Từ Liêm, Hà Nội (ngã tư Nguyễn Trãi)', 'Hà Nội', 'Nam Từ Liêm', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 20.9958, 105.7936, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_pham_hung_keangnam', 'Sân bóng Keangnam Phạm Hùng', 'Lô E6 Đường Phạm Hùng, Phường Mễ Trì, Quận Nam Từ Liêm, Hà Nội (sau Keangnam)', 'Hà Nội', 'Nam Từ Liêm', 'Bóng đá', 0, 550000, 350000, 550000, 650000, 21.0185, 105.7821, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_cau_giay_yen_hoa_fpt', 'Sân bóng Đại học FPT Cầu Giấy', 'Số 8 Đường Tôn Thất Thuyết, Phường Dịch Vọng Hậu, Quận Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 21.0289, 105.7865, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_my_dinh_le_quang_dao', 'Sân bóng Mỹ Đình Lê Quang Đạo', 'Số 1 Đường Lê Quang Đạo, Phường Phú Đô, Quận Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Bóng đá', 0, 550000, 350000, 550000, 650000, 21.0128, 105.7686, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_my_dinh_chau_au', 'Sân bóng Châu Âu Mỹ Đình', 'Đường Lê Đức Thọ, Phường Mỹ Đình 2, Quận Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 21.0286, 105.7694, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_me_tri_thuong', 'Sân bóng Mễ Trì Thượng', 'Đường Mễ Trì Thượng, Phường Mễ Trì, Quận Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 21.0112, 105.7745, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_dong_do_trung_van', 'Sân bóng Đông Đô Trung Văn', 'Đường Trung Văn, Phường Trung Văn, Quận Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 20.9964, 105.7825, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hanoi_fb_flc_dai_mo', 'Sân bóng FLC Garden City Đại Mỗ', 'Khu đô thị FLC Garden City, Phường Đại Mỗ, Quận Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Bóng đá', 0, 400000, 250000, 400000, 500000, 20.9986, 105.7582, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_huu_hung_dai_mo', 'Sân bóng Hữu Hưng Đại Mỗ', 'Số 120 Đường Hữu Hưng, Phường Đại Mỗ, Quận Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Bóng đá', 0, 400000, 250000, 400000, 500000, 20.9951, 105.7516, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_ngoc_truc_dai_mo', 'Sân bóng Ngọc Trục Đại Mỗ', 'Khu dân cư Ngọc Trục, Phường Đại Mỗ, Quận Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Bóng đá', 0, 400000, 250000, 400000, 500000, 21.0021, 105.7634, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_tay_mo_viglacera', 'Sân bóng Viglacera Tây Mỗ', 'Khu đô thị chức năng Tây Mỗ, Phường Tây Mỗ, Quận Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Bóng đá', 0, 400000, 250000, 400000, 500000, 21.0075, 105.7482, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_phuong_canh', 'Sân bóng Phương Canh', 'Đường Xuân Phương, Phường Phương Canh, Quận Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Bóng đá', 0, 400000, 250000, 400000, 500000, 21.0368, 105.7429, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_co_nhue_pham_van_dong', 'Sân bóng Cổ Nhuế', 'Ngõ 521 Đường Cổ Nhuế, Phường Cổ Nhuế 2, Quận Bắc Từ Liêm, Hà Nội', 'Hà Nội', 'Bắc Từ Liêm', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 21.0664, 105.7725, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_xuan_dinh', 'Sân bóng Xuân Đỉnh', 'Ngõ 355 Đường Xuân Đỉnh, Phường Xuân Đỉnh, Quận Bắc Từ Liêm, Hà Nội', 'Hà Nội', 'Bắc Từ Liêm', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 21.0692, 105.7894, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_dai_hoc_cong_nghiep', 'Sân bóng Đại học Công Nghiệp Hà Nội', 'Số 298 Đường Cầu Diễn, Phường Minh Khai, Quận Bắc Từ Liêm, Hà Nội', 'Hà Nội', 'Bắc Từ Liêm', 'Bóng đá', 0, 400000, 250000, 400000, 500000, 21.0538, 105.7348, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_phuc_dien', 'Sân bóng Phúc Diễn', 'Đường Phúc Diễn, Phường Phúc Diễn, Quận Bắc Từ Liêm, Hà Nội', 'Hà Nội', 'Bắc Từ Liêm', 'Bóng đá', 0, 400000, 250000, 400000, 500000, 21.0481, 105.7492, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:00
    ('hanoi_fb_ha_dong_van_phuc', 'Sân bóng Vạn Phúc', 'Phố Vạn Phúc, Phường Vạn Phúc, Quận Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Bóng đá', 0, 450000, 300000, 450000, 550000, 20.9782, 105.7724, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 22:30
    ('hanoi_fb_ha_dong_mo_lao', 'Sân bóng Làng Việt Kiều Châu Âu Mỗ Lao', 'Khu đô thị Mỗ Lao, Phường Mộ Lao, Quận Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Bóng đá', 0, 500000, 300000, 500000, 600000, 20.9856, 105.7862, 'court_thanh_phat'), -- hanoi_football_catalog_sources.csv | Giờ nguồn 06:00 - 23:00
    ('hn_cl__trong_nha_thi_dau_truong_dai_hoc_su_pham', 'Sân cầu lông trong Nhà thi đấu Trường Đại học Sư phạm', '136 Xuân Thuỷ, Cầu Giấy', 'Hà Nội', 'Cầu Giấy', 'Cầu lông', 1, 110000, 100000, 110000, 120000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_nha_thi_dau_cau_giay', 'Sân nhà thi đấu Cầu Giấy', '35 Trần Quý Kiên, Cầu Giấy', 'Hà Nội', 'Cầu Giấy', 'Cầu lông', 1, 100000, 100000, 100000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_yen_hoa', 'Sân cầu lông Yên Hòa', '228 Trung Kính, Yên Hoà', 'Hà Nội', 'Cầu Giấy', 'Cầu lông', 1, 65000, 50000, 65000, 80000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_trong_truong_tieu_hoc_an_hoa', 'Sân cầu lông trong trường Tiểu học An Hòa', 'Số 32, Ngõ 381 Nguyễn Khang, Yên Hòa, Cầu Giấy', 'Hà Nội', 'Cầu Giấy', 'Cầu lông', 1, 90000, 80000, 90000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_long_tai_truong_trung_hoc_co_so_trung_hoa', 'Sân cầu lông tại trường Trung học Cơ sở Trung Hòa', 'Số 3, Ngõ 22 Trung Kính, Trung Hòa, Cầu Giấy', 'Hà Nội', 'Cầu Giấy', 'Cầu lông', 1, 100000, 70000, 100000, 130000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_truong_dang_phan_van_truong', 'Sân cầu lông Trường Đảng – Phan Văn Trường', '77 Phan Văn Trường, Cầu Giấy, Hà Nội, Cầu Giấy', 'Hà Nội', 'Cầu Giấy', 'Cầu lông', 1, 100000, 100000, 100000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_an_trong_truong_trung_hoc_co_so_nghia_tan', 'Sân trong trường Trung học Cơ sở Nghĩa Tân', '14 Tô Hiệu, Phường Nghĩa Tân, Cầu Giấy', 'Hà Nội', 'Cầu Giấy', 'Cầu lông', 1, 100000, 70000, 100000, 130000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_truong_thpt_ly_thai_to', 'Sân cầu lông Trường THPT Lý Thái Tổ', 'Ngõ 165, Hoàng Ngân, Trung Hoà, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Cầu lông', 1, 100000, 100000, 100000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_rung_tam_the_duc_the_thao_quan_thanh_xuan', 'Sân Trung tâm thể dục thể thao quận Thanh Xuân', 'Trung tâm TDTT quận Thanh Xuân, nút giao Lê Văn Lương – Phạm Hùng, Nhân Chính, Thanh Xuân', 'Hà Nội', 'Thanh Xuân', 'Cầu lông', 1, 100000, 100000, 100000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_266_pho_vu_huu', 'Sân cầu lông 266 phố Vũ Hữu', 'Khuôn viên trường Cao đẳng Nông nghiệp, số 266 Vũ Hữu, Thanh Xuân', 'Hà Nội', 'Thanh Xuân', 'Cầu lông', 1, 90000, 80000, 90000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_long_doan_thanh_nien_truong_tcsp_mau_giao', 'CLB cầu lông Đoàn Thanh niên trường TCSP Mẫu giáo', '31 Khương Hạ, Khương Đình, Thanh Xuân', 'Hà Nội', 'Thanh Xuân', 'Cầu lông', 1, 90000, 80000, 90000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_trung_hoc_co_so_nhan_chinh', 'Sân cầu lông Trung học cơ sở Nhân Chính', '17 Ngõ 134 Quan Nhân, Nhân Chính, Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Cầu lông', 1, 100000, 70000, 100000, 130000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_truong_thpt_khuong_dinh', 'Sân cầu lông trường THPT Khương Đình', '29/78 Khương Hạ, Khương Đình, Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Cầu lông', 1, 60000, 60000, 60000, 60000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_duong_minh', 'Sân cầu lông Dương Minh', 'Ngõ 286 Nguyễn Xiển, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Cầu lông', 1, 100000, 100000, 100000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_thcs_thanh_xuan_trung', 'Sân cầu lông THCS Thanh Xuân Trung', 'Ngõ  90 Nguyễn Tuân, Phường Thanh Xuân Trung, Quận Thanh Xuân', 'Hà Nội', 'Thanh Xuân', 'Cầu lông', 1, 115000, 100000, 115000, 130000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_phuc_long', 'Sân cầu lông Phúc Long', '27 Lê Văn Lương, Thanh Xuân', 'Hà Nội', 'Thanh Xuân', 'Cầu lông', 1, 115000, 80000, 115000, 150000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_truong_thcs_viet_nam_angieri', 'Sân trường THCS Việt Nam – Angieri', 'Đường Nguyễn Quý Đức, Thanh Xuân Bắc, quận Thanh Xuân', 'Hà Nội', 'Thanh Xuân', 'Cầu lông', 1, 115000, 80000, 115000, 150000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_dai_hoc_cong_doan_victor_', 'Sân cầu lông Đại học Công Đoàn (Victor)', '169 Tây Sơn, Đống Đa', 'Hà Nội', 'Đống Đa', 'Cầu lông', 1, 95000, 90000, 95000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_dai_hoc_thuy_loi', 'Sân cầu lông đại học Thủy lợi', '175 Tây Sơn, Đống Đa', 'Hà Nội', 'Đống Đa', 'Cầu lông', 1, 95000, 90000, 95000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_truong_thpt_quang_trung', 'Trường THPT Quang Trung', '178 Đường Láng, Thịnh Quang, Đống Đa', 'Hà Nội', 'Đống Đa', 'Cầu lông', 1, 65000, 50000, 65000, 80000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_ban_co_yeu_chinh_phu', 'Sân cầu lông Ban cơ yếu Chính phủ', '107 Nguyễn Chí Thanh, Đống Đa', 'Hà Nội', 'Đống Đa', 'Cầu lông', 1, 90000, 90000, 90000, 90000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_tieu_hoc_ly_thuong_kiet', 'Sân tiểu học Lý Thường Kiệt', '104 Nguyễn Khuyến, Văn Miếu, Đống Đa', 'Hà Nội', 'Đống Đa', 'Cầu lông', 1, 120000, 120000, 120000, 120000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_ngoai_thuong', 'Sân cầu lông Ngoại Thương', '91 Chùa Láng, Đống Đa', 'Hà Nội', 'Đống Đa', 'Cầu lông', 1, 95000, 90000, 95000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_hoang_cau', 'Sân cầu lông Hoàng Cầu', '2 Hoàng Cầu, Đống Đa', 'Hà Nội', 'Đống Đa', 'Cầu lông', 1, 130000, 100000, 130000, 160000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_trung_tam_the_thao_ba_dinh', 'Trung tâm thể thao Ba Đình', '115 Quán Thánh, Ba Đình', 'Hà Nội', 'Ba Đình', 'Cầu lông', 1, 115000, 90000, 115000, 140000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_trung_tam_day_cau_long_duc_thao_co_so_1', 'Trung tâm dạy cầu lông Đức Thảo cơ sở 1', '52 Tân Ấp, Ba Đình', 'Hà Nội', 'Ba Đình', 'Cầu lông', 1, 95000, 70000, 95000, 120000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_354', 'Sân cầu lông 354', '120 Đốc Ngữ, Ba Đình', 'Hà Nội', 'Ba Đình', 'Cầu lông', 1, 110000, 100000, 110000, 120000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_danh_cau_long_bao_tang_ho_chi_minh', 'Sân đánh cầu lông Bảo tàng Hồ Chí Minh', '19C, Ngọc Hà, Ba Đình', 'Hà Nội', 'Ba Đình', 'Cầu lông', 1, 90000, 80000, 90000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_bop_pham_hong_thai', 'Sân BOP Phạm Hồng Thái', '01 Nguyễn Văn Ngọc, Ba Đình', 'Hà Nội', 'Ba Đình', 'Cầu lông', 1, 90000, 80000, 90000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_vt_sport', 'Sân cầu lông VT SPORT', '972 Bạch Đằng, Hai Bà Trưng', 'Hà Nội', 'Hai Bà Trưng', 'Cầu lông', 1, 90000, 50000, 90000, 130000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_521_minh_khai', 'Sân cầu lông 521 Minh Khai', '521 Minh Khai, Hai Bà Trưng', 'Hà Nội', 'Hai Bà Trưng', 'Cầu lông', 1, 60000, 40000, 60000, 80000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_n_cau_long_truong_cao_dang_nghe_bach_khoa', 'Sân cầu lông trường cao đẳng nghề Bách Khoa', '92A Lê Thanh Nghị, Hai Bà Trưng', 'Hà Nội', 'Hai Bà Trưng', 'Cầu lông', 1, 60000, 40000, 60000, 80000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_tien_dinh_sport', 'Sân cầu lông Tiến Dinh Sport', '488 Minh Khai, Hai Bà Trưng', 'Hà Nội', 'Hai Bà Trưng', 'Cầu lông', 1, 95000, 70000, 95000, 120000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_ktx_dh_xay_dung', 'Sân KTX ĐH Xây Dựng', '72 Trần Đại Nghĩa, Hai Bà Trưng', 'Hà Nội', 'Hai Bà Trưng', 'Cầu lông', 1, 120000, 100000, 120000, 140000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_tieu_vuong_quoc', 'Sân cầu lông Tiểu vương quốc', 'Ngách 94/89 Tổ 13, Phường Đức Giang, Quận Long Biên', 'Hà Nội', 'Long Biên', 'Cầu lông', 1, 95000, 69000, 95000, 120000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_hung_hai_long_bien', 'Sân cầu lông Hùng Hải Long Biên', 'Phố Hồng Tiến, Ngọc Thụy, Long Biên', 'Hà Nội', 'Long Biên', 'Cầu lông', 1, 105000, 80000, 105000, 130000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_ong_truong_nang_khieu_tdtt_quan_long_bien', 'Sân cầu lông Trường Năng khiếu TDTT quận Long Biên', 'Nguyễn Viết Thụ, Khu đô thị Việt Hưng, Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Cầu lông', 1, 115000, 90000, 115000, 140000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_truong_tieu_hoc_ngoc_lam', 'Sân cầu lông Trường Tiểu học Ngọc Lâm', 'Số 17 phố Hoàng Như Tiếp, Phường Bồ Đề, Quận Long Biên', 'Hà Nội', 'Long Biên', 'Cầu lông', 1, 105000, 80000, 105000, 130000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_an_an', 'Sân cầu lông An An', 'Số 1 ngõ 119/61 Giáp Bát, Hoàng Mai', 'Hà Nội', 'Hoàng Mai', 'Cầu lông', 1, 100000, 80000, 100000, 120000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_kdt_ao_sao', 'Sân cầu lông KĐT Ao Sào', 'Đường TT5, Phường Thịnh Liệt, Quận Hoàng Mai', 'Hà Nội', 'Hoàng Mai', 'Cầu lông', 1, 100000, 80000, 100000, 120000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_thinh_liet', 'Sân cầu lông Thịnh Liệt', '88 Thịnh Liệt, Hoàng Mai', 'Hà Nội', 'Hoàng Mai', 'Cầu lông', 1, 73000, 40000, 73000, 105000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_tien_dinh_sport_tan_mai', 'Sân Cầu Lông Tiến Dinh Sport – Tân Mai', 'Ngách 1 ngõ 147A Tân Mai, Hoàng Mai', 'Hà Nội', 'Hoàng Mai', 'Cầu lông', 1, 95000, 60000, 95000, 130000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_a_c_32_dai_tu', 'Sân cầu lông A&C 32 Đại Từ', '32 Đại Từ, Đại Kim, Hoàng Mai', 'Hà Nội', 'Hoàng Mai', 'Cầu lông', 1, 95000, 60000, 95000, 130000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_clb_cau_long_hai_lam', 'CLB Cầu Lông Hải Lâm', '100 Yên Duyên, Hoàng Mai', 'Hà Nội', 'Hoàng Mai', 'Cầu lông', 1, 85000, 70000, 85000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_bang_b', 'Sân Cầu Lông Bằng B', 'Ngõ 2 phố Bằng B, Hoàng mai', 'Hà Nội', 'Hoàng Mai', 'Cầu lông', 1, 125000, 100000, 125000, 150000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_nha_thi_dau_the_thao_den_lu', 'Sân cầu lông Nhà thi đấu thể thao Đền Lừ', 'Hồ Đền Lừ 3, Hoàng Mai', 'Hà Nội', 'Hoàng Mai', 'Cầu lông', 1, 85000, 80000, 85000, 90000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_to_9_dong_mai', 'Sân cầu lông Tổ 9 Đồng Mai', 'Tổ 9, Y Sơn, Hà Đông', 'Hà Nội', 'Hà Đông', 'Cầu lông', 1, 65000, 60000, 65000, 70000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_truong_tieu_hoc_le_quy_don', 'Sân cầu lông Trường Tiểu Học Lê Quý Đôn', 'Dương Nội, Hà Đông', 'Hà Nội', 'Hà Đông', 'Cầu lông', 1, 80000, 80000, 80000, 80000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_la_duong_sports', 'Sân cầu lông La Dương Sports', '321 DT72 La Dương, Hà Đông', 'Hà Nội', 'Hà Đông', 'Cầu lông', 1, 90000, 80000, 90000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_thang_linh', 'Sân cầu lông Thắng Lĩnh', '948 Quang Trung, Hà Đông', 'Hà Nội', 'Hà Đông', 'Cầu lông', 1, 75000, 49000, 75000, 100000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_hero_sport', 'Sân cầu lông Hero Sport', 'Xã Nguyên Khê, Đông Anh', 'Hà Nội', 'Đông Anh', 'Cầu lông', 1, 65000, 60000, 65000, 70000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_van_loc', 'Sân cầu lông Vạn Lộc', 'Thị trấn Đông Anh, Đông Anh', 'Hà Nội', 'Đông Anh', 'Cầu lông', 1, 65000, 60000, 65000, 70000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl__long_vhh_cao_dang_nghe_viet_nam_han_quoc', 'Sân Cầu Lông CLB Cầu lông VHH Cao đẳng nghề Việt Nam – Hàn Quốc', 'Đường Uy Nỗ, Xã Nguyên Khê, Đông Anh', 'Hà Nội', 'Đông Anh', 'Cầu lông', 1, 70000, 60000, 70000, 80000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_cl_san_cau_long_an_huy_lai_xa', 'Sân cầu lông An Huy – Lai Xá', '68 QL32, Khu Định Cư Lai Xá, Hoài Đức', 'Hà Nội', 'Hoài Đức', 'Cầu lông', 1, 95000, 80000, 95000, 110000, NULL, NULL, 'court_badminton'), -- hanoi_badminton_catalog.csv
    ('hn_pb_pickleball_cau_do', 'Pickleball Cầu Đơ', '46 Lê Hồng Phong, P. Nguyễn Trãi, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Pickleball', NULL, 155000, 90000, 155000, 220000, NULL, NULL, 'court_pickleball'); -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 23:00

INSERT INTO es_bc_venues (id, name, address, city, district, sport_type, indoor, price_per_hour, morning_price, afternoon_price, evening_price, latitude, longitude, image_res_name) VALUES
    ('hn_pb_urban_pickleball_02', 'URBAN PICKLEBALL 02', 'Thanh Lâm, Mê Linh, Hà Nội', 'Hà Nội', 'Mê Linh', 'Pickleball', NULL, 100000, 50000, 100000, 150000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 23:00
    ('hn_pb_clb_pickleball_1982', 'CLB Pickleball 1982', 'Cột 68 Phường Minh Khai, Quận Bắc Từ Liêm, Hà Nội', 'Hà Nội', 'Bắc Từ Liêm', 'Pickleball', NULL, 115000, 80000, 115000, 150000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 8:00 - 22:00
    ('hn_pb_aloha_pickleball_club', 'ALOHA PICKLEBALL CLUB', 'Đường Vũ Lăng, Thanh Trì, Hà Nội', 'Hà Nội', 'Thanh Trì', 'Pickleball', NULL, 120000, 60000, 120000, 180000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 6:00 - 23:00
    ('hn_pb_hoang_chop_pickleball', 'Hoàng Chốp Pickleball', 'Chung cư Bắc Hà C14 tháp CT1 đường Trung Văn, Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Pickleball', NULL, 120000, 100000, 120000, 140000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 22:00
    ('hn_pb_ocean_park_pickleball', 'Ocean Park Pickleball', 'Đường Làng Nghề, Liêu Lỵ, Gia Lâm, Hà Nội', 'Hà Nội', 'Gia Lâm', 'Pickleball', NULL, 150000, 120000, 150000, 180000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 23:00
    ('hn_pb_moc_pickleball', 'Mộc Pickleball', 'Xứ Đồng Xoài (đối diện cổng trường Sona) Thôn Đoài, xã Nam Hồng, Đông Anh, Hà Nội', 'Hà Nội', 'Đông Anh', 'Pickleball', NULL, 95000, 60000, 95000, 130000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 23:00
    ('hn_pb_maxping_pickleball', 'Maxping Pickleball', '120 Định Công, Phương Liệt, Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Pickleball', NULL, 188000, 75000, 188000, 300000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 00:00 - 24:00
    ('hn_pb_gvm_pickleball', 'GVM Pickleball', '199 Đường Ngõ Hồi, Hoàng Liệt, Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Pickleball', NULL, 120000, 60000, 120000, 180000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 6:30 - 23:00
    ('hn_pb_pickleball_vu_loc', 'Pickleball Vũ Lộc', 'chung cư Sunshine đường Dương Văn Bé, quận Hai Bà Trưng, Hà Nội', 'Hà Nội', 'Hai Bà Trưng', 'Pickleball', NULL, 150000, 100000, 150000, 200000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_city_pickleball_chua_boc', 'City Pickleball Chùa Bộc', 'số 1 ngõ 165 Chùa Bộc, Đống Đa, Hà Nội', 'Hà Nội', 'Đống Đa', 'Pickleball', NULL, 240000, 180000, 240000, 300000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 6:00 - 22:00
    ('hn_pb_san_125_hoang_ngan', 'Sân 125 Hoàng Ngân', '2R54+MJH Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Pickleball', NULL, 185000, 120000, 185000, 250000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_pickleball_house', 'Pickleball House', 'Đường Cự Khối, phường Cự Khối, quận Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Pickleball', NULL, 105000, 80000, 105000, 130000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_pickleball_yen_phuc_ha_dong', 'Pickleball Yên Phúc - Hà Đông', 'Khu thể thao Yên Phúc, Phúc La, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Pickleball', NULL, 150000, 100000, 150000, 200000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 23:00
    ('hn_pb_lu_doan_28_pkkq_xuan_phuong', 'Lữ Đoàn 28 PKKQ Xuân Phương', '2PXP+C6V Bắc Từ Liêm, Hà Nội', 'Hà Nội', 'Bắc Từ Liêm', 'Pickleball', NULL, 110000, 70000, 110000, 150000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 6:00 - 22:00
    ('hn_pb_pick_512_ngoc_hoi', 'Pick 512 Ngọc Hồi', 'Tập Thể 810 ngõ 512 Ngọc Hồi, Văn Điền, Thanh Trì, Hà Nội', 'Hà Nội', 'Thanh Trì', 'Pickleball', NULL, 140000, 100000, 140000, 180000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_game_on', 'Game on', '387A Lương Thế Vinh, Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Pickleball', NULL, 138000, 75000, 138000, 200000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_pickleball_giap_hai_san_bat_den_ca_ngay_', 'Pickleball Giáp Hải (Sân bật đèn cả ngày)', 'Ng. 51 Đ. Đa Tấn, Thuận Tốn, Gia Lâm, Hà Nội', 'Hà Nội', 'Gia Lâm', 'Pickleball', NULL, 160000, 130000, 160000, 190000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 23:00
    ('hn_pb_pickleball_land', 'Pickleball Land', 'Ngõ 9B Xóm Phó, Thôn Đoài, xã Nam Hồng, huyện Đông Anh, Hà Nội', 'Hà Nội', 'Đông Anh', 'Pickleball', NULL, 95000, 70000, 95000, 120000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 22:00
    ('hn_pb_vicem_pickleball', 'VICEM Pickleball', 'Ngõ 1 Phan Đình Giót, Phường Phương Liệt, Quận Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Pickleball', NULL, 130000, 80000, 130000, 180000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 6:00 - 22:00
    ('hn_pb_taydo_pickleball', 'Taydo Pickleball', 'Khu X2A, phường Yên Sở, quận Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Pickleball', NULL, 135000, 100000, 135000, 170000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 23:00
    ('hn_pb_san_pickleball_mai_che_ngoc_vu_6', 'Sân Pickleball Mái Che Ngọc Vũ 6', '129 Trương Định, quận Hai Bà Trưng, Hà Nội', 'Hà Nội', 'Hai Bà Trưng', 'Pickleball', 1, 195000, 140000, 195000, 250000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 00:00 - 24:00
    ('hn_pb_coco_pickleball_club', 'Coco Pickleball Club', 'số 16, ngách 4A/4, Đặng Văn Ngữ, Đống Đa, Hà Nội', 'Hà Nội', 'Đống Đa', 'Pickleball', NULL, 170000, 120000, 170000, 220000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 6:00 - 22:30
    ('hn_pb_baca_pickleball_nguyen_chanh', 'Baca Pickleball Nguyễn Chánh', '96 Nguyễn Chánh, phường Trung Hòa, Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Pickleball', NULL, 188000, 125000, 188000, 250000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 6:00 - 22:00
    ('hn_pb_pickleball_ho_thach_ban', 'Pickleball Hồ Thạch Bàn', 'P. Đồng Dinh, Thạch Bàn, Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Pickleball', NULL, 135000, 100000, 135000, 170000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_san_pickleball_viethan_geleximco', 'Sân Pickleball VietHan-Geleximco', 'Khu D, Geleximco, Lê Trọng Tấn, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Pickleball', NULL, 135000, 50000, 135000, 220000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_abukhazit_pickleball', 'Abukhazit pickleball', 'Đường Trại Gà, Phường Cổ Nhuế 2, Quận Bắc Từ Liêm, Hà Nội', 'Hà Nội', 'Bắc Từ Liêm', 'Pickleball', NULL, 170000, 150000, 170000, 190000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 7:00 - 23:00
    ('hn_pb_pickle_pit_phap_van_thanh_tri', 'Pickle Pit Pháp Vân Thanh Trì', '210 Nguyễn Bồ, Tứ Hiệp, Thanh Trì, Hà Nội (Gần bệnh viện Nội Tiết Trung Ưowng và Hồng Hà Eco city)', 'Hà Nội', 'Thanh Trì', 'Pickleball', NULL, 185000, 150000, 185000, 220000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_ringo_club', 'Ringo Club', '499 Lương Thế Vinh, Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Pickleball', NULL, 150000, 100000, 150000, 200000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 6:00 - 23:00
    ('hn_pb_xoan_pickleball_kcn_ninh_hiep', 'Xoăn Pickleball - KCN Ninh Hiệp', 'Lô CN 02-1- cụm CN Ninh Hiệp, xã Ninh Hiệp, huyện Gia Lâm, Thành phố Hà Nội', 'Hà Nội', 'Gia Lâm', 'Pickleball', NULL, 105000, 90000, 105000, 120000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_clb_pickleball_viet_hung', 'CLB PICKLEBALL VIỆT HƯNG', 'Bắc Hồng, Đông Anh, Hà Nội', 'Hà Nội', 'Đông Anh', 'Pickleball', NULL, 105000, 80000, 105000, 130000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_pickleball_x20', 'Pickleball X20', '35 Phan Đình Giót, Phương Liệt, Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Pickleball', NULL, 130000, 80000, 130000, 180000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_san_pickleball_minh_duc_so_1_tran_thu_do', 'Sân Pickleball Minh Đức Số 1 Trần Thủ Độ', 'Số 1 Trần Thủ Độ, Hoang Liệt, Hoàng Mai, TP. Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Pickleball', NULL, 150000, 100000, 150000, 200000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_stamina_pickleball_18_tam_trinh', 'Stamina Pickleball 18 Tam Trinh', '18 Tam Trinh, Mai Động, quận Hai Bà Trưng, Hà Nội', 'Hà Nội', 'Hai Bà Trưng', 'Pickleball', NULL, 210000, 160000, 210000, 260000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_pickleball_nam_dong', 'Pickleball Nam Đồng', 'Ngõ 2 Tây Sơn, Quang Trung, Đống Đa, Hà Nội', 'Hà Nội', 'Đống Đa', 'Pickleball', NULL, 200000, 150000, 200000, 250000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_namtrangpickleball_club', 'Namtrangpickleball Club', '22 Đ. Trần Duy Hưng, Trung Hòa, Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Pickleball', NULL, 130000, 120000, 130000, 140000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 6:00 - 22:00
    ('hn_pb_pickleball_tu_dinh_full_mai_che_', 'Pickleball Tư Đình (Full mái che)', 'Số 1 Cổ Linh, Tư Đình, Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Pickleball', 1, 130000, 100000, 130000, 160000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_hena_pickleball_huu_hung', 'HENA PICKLEBALL Hữu Hưng', '325 TL70A, Dương Nội, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Pickleball', NULL, 130000, 100000, 130000, 160000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 23:00
    ('hn_pb_ppa_pickleball', 'PPA Pickleball', 'Sân PPA pickleball Học viện Cảnh sát nhân dân, phường Cổ Nhuế 2, Bắc Từ Liêm, Hà Nội', 'Hà Nội', 'Bắc Từ Liêm', 'Pickleball', NULL, 150000, 100000, 150000, 200000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 22:00
    ('hn_pb_velosar_pickleball_pham_tu_thanh_tri', 'Velosar Pickleball Phạm Tu - Thanh Trì', 'Số 228 Đường Phan Trọng Tuệ, Thanh Trì, Hà Nội', 'Hà Nội', 'Thanh Trì', 'Pickleball', NULL, 160000, 120000, 160000, 200000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 23:00
    ('hn_pb_pickleball_228_cau_coc', 'Pickleball 228 Cầu Cốc', '228 Cầu Cốc, Tây mỗ, Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Pickleball', NULL, 140000, 100000, 140000, 180000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_dumbo_pickleball', 'Dumbo Pickleball', 'Ninh Hiệp, Gia Lâm, Hà Nội', 'Hà Nội', 'Gia Lâm', 'Pickleball', NULL, 150000, 100000, 150000, 200000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 6:00 - 24:00
    ('hn_pb_lucky_pickleball_club', 'Lucky Pickleball Club', 'Nhà văn hoá Phường Khương Đình, Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Pickleball', NULL, 160000, 120000, 160000, 200000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 6:00 - 23:00
    ('hn_pb_pickleball_gamuda_sky', 'Pickleball Gamuda Sky', 'Đường 2.4 Gamuda, phường Trần Phú, Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Pickleball', NULL, 140000, 100000, 140000, 180000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_san_tap_luyen_trong_nha_pickleball_488_min', 'Sân tập luyện trong nhà PICKLEBALL 488 Minh Khai cạnh cổng times', '488 Minh Khai, Vĩnh Tuy, quận Hai Bà Trưng, Hà Nội', 'Hà Nội', 'Hai Bà Trưng', 'Pickleball', NULL, 190000, 150000, 190000, 230000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_city_pickleball_kham_thien', 'City Pickleball Khâm Thiên', '2D P. Khâm Thiên, Thổ Quan, Đống Đa, Hà Nội', 'Hà Nội', 'Đống Đa', 'Pickleball', NULL, 220000, 160000, 220000, 280000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 23:00
    ('hn_pb_thanh_dat_pickleball', 'Thành Đạt Pickleball', 'Số 3 Thành Thái, Dịch Vọng, Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Pickleball', NULL, 135000, 100000, 135000, 170000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 23:00
    ('hn_pb_dink_den_pickleball', 'Dink Den Pickleball', 'Ngách 2 ngõ 461 Nguyễn Văn Linh, Sài Đồng, Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Pickleball', NULL, 100000, 80000, 100000, 120000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 22:00
    ('hn_pb_789_pickleball_club', '789 Pickleball Club', '151 đường Xuân Đỉnh, Bắc Từ Liêm, Hà Nội', 'Hà Nội', 'Bắc Từ Liêm', 'Pickleball', NULL, 150000, 110000, 150000, 190000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_pickleball_918_kim_giang', 'Pickleball 918 Kim Giang', '918 Đ. Kim Giang, Thanh Liệt, Thanh Trì, Hà Nội', 'Hà Nội', 'Thanh Trì', 'Pickleball', NULL, 165000, 120000, 165000, 210000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_star_club_pickleball', 'Star Club Pickleball', 'Số 181 P. Cầu Cốc, Tây Mỗ, Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Pickleball', NULL, 140000, 100000, 140000, 180000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 6:00 - 23:00
    ('hn_pb_san_1986', 'Sân 1986', '508 Hà Huy Tập, Yên Viên, Gia Lâm, Hà Nội', 'Hà Nội', 'Gia Lâm', 'Pickleball', NULL, 175000, 150000, 175000, 200000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 23:00
    ('hn_pb_top_pickleball', 'Top Pickleball', 'Ngõ 14 Hồ Rùa, Nguyễn Lân, Phương Liệt, Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Pickleball', NULL, 160000, 120000, 160000, 200000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 24:00
    ('hn_pb_pickleball_hoang_mai_sau_lung_ubnd_quan_ho', 'Pickleball Hoàng Mai (Sau lưng UBND quận Hoàng Mai)', 'Số 3 ngõ 2 Bùi Huy Bích, quận Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Pickleball', NULL, 180000, 140000, 180000, 220000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 5:00 - 23:00
    ('hn_pb_3c_pickleball', '3C Pickleball', 'Số 22 Ngõ 339 Minh Khai, Vĩnh Tuy, quận Hai Bà Trưng, Hà Nội', 'Hà Nội', 'Hai Bà Trưng', 'Pickleball', NULL, 175000, 100000, 175000, 250000, NULL, NULL, 'court_pickleball'), -- hanoi_pickleball_nov28.csv | Giờ nguồn 6:00 - 22:00
    ('hn_fb_san_bong_vien_rau_qua', 'Sân bóng Viện Rau Quả', 'Viện nghiên cứu Rau Quả, Thị trấn Trâu Quỳ, Gia Lâm, Hà Nội', 'Hà Nội', 'Gia Lâm', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0117557, 105.9252204, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_ngoc_lan', 'Sân bóng Ngọc Lan', 'Khu Ngọc Lan, KĐT, Xã Đặng Xá, Gia Lâm, Hà Nội', 'Hà Nội', 'Gia Lâm', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0166584, 105.9550243, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_tung_lam', 'Sân bóng Tùng Lâm', 'T82A, Lô B3-21, Khu đấu giá 31ha, Thị trấn Trâu Quỳ, Gia Lâm, Hà Nội', 'Hà Nội', 'Gia Lâm', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0161875, 105.9395625, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_cong_dinh', 'Sân bóng Công Đình', 'Thôn Công Đình, Xã Đình Xuyên, Gia Lâm, Hà Nội', 'Hà Nội', 'Gia Lâm', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0725095, 105.9387468, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_yen_vien', 'Sân bóng Yên Viên', '544 Đ. Hà Huy Tập, Xã Yên Viên, Gia Lâm, Hà Nội', 'Hà Nội', 'Gia Lâm', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0898639, 105.9221012, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_da_nhan_tao_xuan_duc', 'Sân bóng đá nhân tạo Xuân Dục', 'Xóm 3, Xuân Dục, Xã Yên Thường, Gia Lâm, Hà Nội', 'Hà Nội', 'Gia Lâm', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0944648, 105.9044699, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_hong_anh', 'Sân bóng Hồng Anh', 'Đại Độ,, Xã Võng La, Đông Anh, Hà Nội', 'Hà Nội', 'Đông Anh', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.103409, 105.775304, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_co_hoi_phu', 'Sân cỏ Hội Phụ', 'thôn Hội Phụ, Xã Đông Hội, Đông Anh, Hà Nội', 'Hà Nội', 'Đông Anh', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0858496, 105.8716981, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_nhan_tao_co_loa', 'Sân bóng nhân tạo Cổ Loa', 'xóm GÀ, Xã Cổ Loa, Đông Anh, Hà Nội', 'Hà Nội', 'Đông Anh', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.1147495, 105.8664693, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_lan_tri', 'Sân bóng Lan Trì', 'thôn Lan Trì, Xã Cổ Loa, Đông Anh, Hà Nội', 'Hà Nội', 'Đông Anh', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.1137146, 105.8708198, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_da_phuc_loc', 'Sân bóng đá Phúc Lộc', 'thôn Phúc Lộc, Xã Uy Nỗ, Đông Anh, Hà Nội', 'Hà Nội', 'Đông Anh', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.1334139, 105.8460114, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_co_nhan_tao_ngai_cau', 'Sân cỏ nhân tạo Ngãi Cầu', 'Ngãi Cầu, An Khánh, Hoài Đức, Hà Nội', 'Hà Nội', 'Hoài Đức', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 20.9904221, 105.7239662, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_an_trai', 'Sân bóng An Trai', '10 Ng. 82 Đường Kim Hoàng, Xã Vân Canh, Hoài Đức, Hà Nội', 'Hà Nội', 'Hoài Đức', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0288082, 105.7331803, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_phu_vinh', 'Sân bóng Phú Vinh', 'Chân cầu vượt An Khánh, An Phú, Xã An Khánh, Hoài Đức, Hà Nội', 'Hà Nội', 'Hoài Đức', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0124844, 105.7221929, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_da_lai_xa', 'Sân bóng đá Lai Xá', 'Lai Xá, Xã Kim Chung, Hoài Đức, Hà Nội', 'Hà Nội', 'Hoài Đức', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0584407, 105.7224989, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_van_dong_huyen_hoai_duc', 'Sân vận động huyện Hoài Đức', 'Khu 6, Thị trấn trạm trôi, Hoài Đức, Hà Nội', 'Hà Nội', 'Hoài Đức', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0673456, 105.7096298, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_ven_de_2', 'Sân bóng Ven Đê 2', 'Số 302 Phú Viên, Phường Bồ Đề, Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.030232, 105.8725857, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_dac_so', 'Sân bóng Đắc Sở', '2 Đê Song Phương, Ngã 3, Xã Đắc Sở, Hoài Đức, Hà Nội', 'Hà Nội', 'Hoài Đức', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0354954, 105.6780096, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_237_phu_vien', 'Sân bóng 237 Phú Viên', '237 P. Phú Viên, Phường Bồ Đề, Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0319279, 105.873371, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_thanh_nien_thuong_thanh', 'Sân bóng Thanh niên Thượng Thanh', '163 Thanh Am, Phường Thượng Thanh, Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0708936, 105.8998078, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_garden_city', 'Sân bóng Garden City', 'P. Vũ Đình Tụng, Phường Thạch Bàn, Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0189247, 105.9172485, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_ven_de_1', 'Sân bóng Ven Đê 1', '138 Phú Viên, Phường Bồ Đề, Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0334127, 105.8744991, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_gia_quat', 'Sân bóng Gia Quất', '54 Ngách 268/58, Phường Ngọc Thụy, Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, NULL, NULL, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_truong_phap_alexandre_yersin_ha_no', 'Sân bóng trường Pháp Alexandre Yersin Hà Nội', '44 P. Gia Thượng, Phường Ngọc Thụy, Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 21.0591202, 105.8690847, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_van_la', 'Sân bóng Văn La', 'X2 P. Văn La, Khu đô thị Văn Phú, Phường Phú La, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, NULL, NULL, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_an_hung', 'Sân bóng An Hưng', 'Khu đô thị An Hưng, Phường Dương Nội, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 20.9744258, 105.7519827, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_da_sy', 'Sân bóng Đa Sỹ', 'Tổ 5 Đa Sỹ, Phường Kiến Hưng, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 20.9570028, 105.7829208, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_da_mau_luong', 'Sân bóng đá Mậu Lương', 'Phố Hoàng Công, Phường Kiến Hưng, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 20.9562711, 105.7935563, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_san_bong_bac_viet_3', 'Sân bóng Bắc Việt 3', '3 Kiến Hưng, Tổ DP5, Phường Kiến Hưng, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, 20.9554989, 105.7807575, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_fit_max_hud', 'FIT MAX HUD Vân Canh', 'Lô CC3, KĐT HUD Vân Canh, Hoài Đức, Hà Nội', 'Hà Nội', 'Hoài Đức', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, NULL, NULL, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_mh_vinh_quynh', 'MH Sport Vĩnh Quỳnh', 'Khu Bãi Đá, Vĩnh Quỳnh, Thanh Trì, Hà Nội', 'Hà Nội', 'Thanh Trì', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, NULL, NULL, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_dao_sen_2', 'Sân bóng Đảo Sen 2', '125 Nguyễn Sơn, Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, NULL, NULL, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_hai_dang_to_huu', 'Sân bóng Hải Đăng', '56 Tố Hữu, Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, NULL, NULL, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_phuc_thanh_me_tri', 'Sân bóng Phúc Thanh Mễ Trì', 'Ngõ 14 phố Mễ Trì Hạ, Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, NULL, NULL, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_phuc_la', 'Sân bóng nhân tạo Phúc La', 'Yên Phúc, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, NULL, NULL, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_phu_dong_dong_do', 'Sân bóng Phù Đổng – Đông Đồ', 'Ngõ Đìa, thôn Đìa, Đông Anh, Hà Nội', 'Hà Nội', 'Đông Anh', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, NULL, NULL, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_mh_duyen_ha', 'MH Sport Duyên Hà', 'Thôn Văn Uyên, Duyên Hà, Hà Nội', 'Hà Nội', 'Thanh Trì', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, NULL, NULL, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_kien_cuong', 'Sân bóng Kiên Cường', 'Ngõ 300 Nguyễn Xiển, Tân Triều, Hà Nội', 'Hà Nội', 'Thanh Trì', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, NULL, NULL, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_b5_mai_dich', 'Sân bóng B5', 'Ngõ 5 Phạm Thận Duật, Mai Dịch, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, NULL, NULL, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_nhat_minh_linh_dam', 'Sân bóng Nhật Minh – Linh Đàm', '32 Linh Đường, Hoàng Liệt, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, NULL, NULL, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('hn_fb_dai_tu_trinh_dinh_cuu', 'Sân bóng Đại Từ', 'Đường Trịnh Đình Cửu, Đại Kim, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Bóng đá', NULL, 450000, 300000, 450000, 550000, NULL, NULL, 'court_thanh_phat'), -- Danh mục ứng viên bóng đá, giá mẫu
    ('alobo_sport_htl_pickleball_ham_tu_quan', 'HTL Pickleball Hàm Tử Quan', '44/7 Hàm Tử Quan, Hoàn Kiếm, Hà Nội', 'Hà Nội', 'Hoàn Kiếm', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.031313, 105.858363, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 23:00
    ('alobo_sport_3t_pickleball', '3T Pickleball', 'Số 7 Đào Duy Anh, Phương Mai, Đống Đa, Hà Nội', 'Hà Nội', 'Đống Đa', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.006857, 105.839193, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 23:00
    ('alobo_sport_an_duong_badminton', 'Sân cầu lông An Dương', '10 ngách 35 Ng. 76 An Dương, Yên Phụ, Tây Hồ, Hà Nội', 'Hà Nội', 'Tây Hồ', 'Cầu lông', 1, 120000, 70000, 100000, 140000, 21.05644, 105.84065, 'court_badminton'), -- alobo_hanoi_courts.csv | Giờ nguồn 0:00 - 24:00
    ('alobo_sport_canh_ho_badminton', 'Sân cầu lông 173B Trường Trinh', '173B Đ. Trường Chinh, Khương Mai, Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Cầu lông', 1, 120000, 70000, 100000, 140000, 20.99933, 105.83057, 'court_badminton'), -- alobo_hanoi_courts.csv | Giờ nguồn 0:00 - 24:00
    ('alobo_sport_ninex_pickleball_club', 'NineX Pickleball Club', '237 P. Phú Viên, Bồ Đề, Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.029188, 105.875005, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 6:00 - 24:00
    ('alobo_sport_pickleba_vu_dai_kim', 'CLB Pickleball Vũ Đại Kim', '166 Hoàng Văn Thái, Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Pickleball', 0, 180000, 120000, 150000, 200000, 20.998527, 105.824298, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 6:00 - 23:00
    ('alobo_sport_luxury', 'Luxury', '19 Đ. Trần Duy Hưng, Trung Hoà, Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.013959, 105.804261, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 6:00 - 24:00
    ('alobo_sport_pickleball_345_khuong_trung', 'Pickleball 345 Khương Trung', 'Ngõ 345 Khương Trung, phường Khương Đình, quận Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Pickleball', 0, 180000, 120000, 150000, 200000, 20.993276, 105.818924, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 0:00 - 24:00
    ('alobo_sport_pickleball_dam_hong_2', 'Pickleball Đầm Hồng 2 (có mái che)', 'Ngõ 93 Hoàng Văn Thái, Khương Trung, Thanh Xuân, HN', 'Hà Nội', 'Thanh Xuân', 'Pickleball', 1, 180000, 120000, 150000, 200000, 20.989905, 105.824128, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 0:00 - 24:00
    ('alobo_sport_sixtyninetree_pickleball', 'SixtyNineTree Pickleball', '6 ngách 11 ngõ 69 Tứ Liên, Hồng Hà, Hà Nội', 'Hà Nội', 'Tây Hồ', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.06888, 105.832249, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 6:00 - 23:00
    ('alobo_sport_hcci_stadium', 'HCCI STADIUM', '74 Định Công, Thanh xuân, Hà nội', 'Hà Nội', 'Thanh Xuân', 'Pickleball', 0, 180000, 120000, 150000, 200000, 20.985035, 105.839031, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 24:00
    ('alobo_gia_thuy_pick', 'Sân Gia Thuỵ Pickleball', 'số 38 đường Hoàng Minh Đạo-Phường Gia Thuỵ - Quận Long Biên - Tp. Hà Nội', 'Hà Nội', 'Long Biên', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.047472, 105.886806, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 23:00
    ('alobo_sport_forheads_pickleball_club', 'Forheads Pickleball Club', '564 Đ. Nguyễn Văn Cừ, Ngọc Lâm, Long Biên, Hà Nội, Việt Nam', 'Hà Nội', 'Long Biên', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.05031, 105.885244, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 23:00
    ('alobo_sport_pickleball_yen_hoa', 'Pickleball Yên Hòa', '228 P. Trung Kính, Yên Hoà, Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.023358, 105.790849, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5.5:00 - 24:00
    ('alobo_sport_tttt_z133_pickleball', 'Trung tâm thể thao Z133', 'Ngõ 103, đường Lý Sơn, tổ 32, phường Ngọc Thụy, Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.06384, 105.87951, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 23:00
    ('alobo_sport_pick_vinh_hoang', 'Sân Pick VĨNH HOÀNG', 'Phường Hoàng Văn Thụ, Quận Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Pickleball', 0, 180000, 120000, 150000, 200000, 20.983477, 105.867647, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 6:00 - 23:00
    ('alobo_sport_ton_that_thuyet_badminton', 'Sân cầu lông Tôn Thất Thuyết', '1 Tôn Thất Thuyết, Dịch Vọng Hậu, Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Cầu lông', 1, 120000, 70000, 100000, 140000, 21.026494, 105.7871, 'court_badminton'), -- alobo_hanoi_courts.csv | Giờ nguồn 0:00 - 24:00
    ('alobo_sport_pick360_dai_tu', 'Sân Pick360 Đại Từ', 'Số 32 Đại Từ, Đại Kim, Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Pickleball', 0, 180000, 120000, 150000, 200000, 20.974069, 105.839227, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 24:00
    ('alobo_sport_vnpickleball_khanh_duy', 'VNPickleball Khánh Duy', 'XVG6+C59, Thịnh Liệt, Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Pickleball', 0, 180000, 120000, 150000, 200000, 20.976037, 105.860474, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 24:00
    ('alobo_sport_swin_214_nguyen_xien_badminton', 'Sân cầu lông SWIN 214 Nguyễn Xiển', 'ngõ 214 Nguyễn Xiển, Thanh xuân trung, Thanh Xuân, Hà Nội', 'Hà Nội', 'Thanh Xuân', 'Cầu lông', 1, 120000, 70000, 100000, 140000, 20.98642, 105.803938, 'court_badminton'), -- alobo_hanoi_courts.csv | Giờ nguồn 5.5:00 - 22:00
    ('alobo_sport_hippi_club_badminton', 'Hippi Club', '464 Đ. Âu Cơ, thôn Bắc, Tây Hồ, Hà Nội', 'Hà Nội', 'Tây Hồ', 'Cầu lông', 1, 120000, 70000, 100000, 140000, 21.08323, 105.82202, 'court_badminton'), -- alobo_hanoi_courts.csv | Giờ nguồn 6:00 - 23:00
    ('alobo_sport_pickleball_kings_club', 'Kings Pickleball Club', 'Số 47 Ngõ 53 Phố Đức Giang, Phường Đức Giang, Quận Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.06575, 105.890671, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 24:00
    ('alobo_sport_le_nguyen_cn3', 'Số 1 Trần Bình', '1 P. Trần Bình, Mai Dịch, Cầu Giấy, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Cầu lông', 1, 120000, 70000, 100000, 140000, 21.035453, 105.779432, 'court_badminton'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 23.983333333333334:00
    ('alobo_sport_sky_pickle_club', 'Sky-Pickle Club', '42 Phạm Hùng - Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.025999, 105.778484, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 23:00
    ('alobo_sport_songxanh_pickleball', 'Sóng Xanh Pickleball', 'Số 53, phố Đức Giang, phường Việt Hưng, Hà Nội', 'Hà Nội', 'Long Biên', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.066074, 105.892328, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 23:00
    ('alobo_sport_pickleball_cong_vien_bac_linh_dam_nhat', 'Sân Pickleball Công Viên Bắc Linh Đàm', 'Số 2 Nguyễn Hữu Thọ, Linh Đàm, Hoàng Liệt, Hoàng Mai, Hà Nội', 'Hà Nội', 'Hoàng Mai', 'Pickleball', 0, 180000, 120000, 150000, 200000, 20.968189, 105.828108, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 24:00
    ('alobo_sport_pickleball_182_dinhthon_cum3', 'Pickleball 182 Đình Thôn Cụm 3 Sân', 'Ngõ 182 Đình Thôn, Mỹ Đình Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.01648, 105.773652, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 24:00
    ('alobo_sport_pickleball_182_dinhthon_cum4', 'Pickleball 182 Đình Thôn Cụm 4 Sân', 'Ngõ 182 Đình Thôn, Mỹ Đình Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.01636, 105.773223, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 24:00
    ('alobo_sport_clb_pickleball_189_pham_tu', 'CLB Pickleball 189 Phạm Tu', '189 Đường Phạm Tu, Thanh Liệt, Thanh Trì, Hà Nội', 'Hà Nội', 'Thanh Trì', 'Pickleball', 0, 180000, 120000, 150000, 200000, 20.970499, 105.806642, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5.5:00 - 23:00
    ('alobo_sport_tay_ho_pickleball', 'SPORT Tây Hồ', '41 phú thượng trường THPT Tây Hồ', 'Hà Nội', 'Tây Hồ', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.08727, 105.809124, 'court_pickleball'); -- alobo_hanoi_courts.csv | Giờ nguồn 6:00 - 22:30

INSERT INTO es_bc_venues (id, name, address, city, district, sport_type, indoor, price_per_hour, morning_price, afternoon_price, evening_price, latitude, longitude, image_res_name) VALUES
    ('alobo_sport_win_pickleball_club', 'Win Pickleball Club', 'Số 6 Châu Văn Liêm, P.Phú Đô, Q.Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.009616, 105.77038, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 23.5:00
    ('alobo_sport_the_pickleball_lounge_2', 'The Pickleball Lounge 2', 'Trường Quốc tế Anh BIS Hà Nội, Vinhomes Riverside, đường Hoa Lan, Long Biên, Hà Nội', 'Hà Nội', 'Long Biên', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.044369, 105.919035, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 7:00 - 21:00
    ('alobo_sport_the_pickleball_lounge', 'The Pickleball Lounge', 'Trường Quốc tế Anh BIS Hà Nội, Vinhomes Riverside, đường Hoa Lan, Quận Long Biên, Thủ đô Hà Nội', 'Hà Nội', 'Long Biên', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.044533, 105.919015, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 7:00 - 21:00
    ('alobo_sport_linh_dong_pickleball_cn2', 'Linh Đông Pickleball', '22 Trung Kính, P. Yên Hòa, Hà Nội', 'Hà Nội', 'Cầu Giấy', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.036741, 105.764035, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 0:00 - 0:00 (chưa rõ giờ hoạt động)
    ('alobo_sport_tuktuk_pickleball', 'Tuktuk Pickleball', 'Chợ Yên Xá, Đường Yên Xá, Thanh Trì, TP Hà Nội', 'Hà Nội', 'Thanh Trì', 'Pickleball', 0, 180000, 120000, 150000, 200000, 20.966438, 105.795342, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 23:00
    ('alobo_sport_aiko_pickleball_phu_do', 'Aiko Pickleball Phú Đô', 'Ng. 87 P. Phú Đô, Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.008369, 105.763813, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 6:00 - 22:00
    ('alobo_sport_drop_shots', 'DROP SHOTS PICKLEBALL', 'Ngõ 64 Xuân Quảng, Gia Lâm, Hà Nội', 'Hà Nội', 'Gia Lâm', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.017052, 105.927111, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 6:00 - 24:00
    ('alobo_sport_nfs_arena_dong_ngac', 'NFS Arena Đông Ngạc', '20 Đông Thắng - Đông Ngạc Bắc Từ Liêm - HN - (Phố Kẻ Vẽ đi vào 100m) (cách Ciputra 1,5 Km)(cổng sau chung cư Eco Home 123)', 'Hà Nội', 'Bắc Từ Liêm', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.087779, 105.781553, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 7:00 - 22:00
    ('alobo_sport_pickleball_ha_dong_cn1', 'SÂN CẦU LÔNG VB - VẠN PHÚC', 'Trường tiểu học Vạn Bảo, Vạn Phúc, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Cầu lông', 1, 120000, 70000, 100000, 140000, 20.978219, 105.769692, 'court_badminton'), -- alobo_hanoi_courts.csv | Giờ nguồn 18:00 - 22:00
    ('alobo_sport_vnpickleball_truong_ban_mai__6a21d0300', 'Sân PickleBall trường Ban Mai Vạn Phúc Hà Đông', 'Đ.C7, Vạn Phúc, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Pickleball', 0, 180000, 120000, 150000, 200000, 20.979113, 105.768008, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 24:00
    ('alobo_sport_nam_hai_phong_cn_2', 'Sân cầu lông Nam Hải Phong', 'Ngõ 15, Đa tốn, Gia lâm', 'Hà Nội', 'Gia Lâm', 'Cầu lông', 1, 120000, 70000, 100000, 140000, 20.983614, 105.920631, 'court_badminton'), -- alobo_hanoi_courts.csv | Giờ nguồn 19.25:00 - 23.25:00
    ('alobo_sport_lotus_pickleball_gia_lam', 'Lotus Pickleball Gia Lâm', 'Ngõ 234 Ngô Xuân Quảng, Trâu Quỳ, Gia Lâm, Hà Nội', 'Hà Nội', 'Gia Lâm', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.01475, 105.933949, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 24:00
    ('alobo_sport_trang_trang_arena_pickleball_club', 'Trang Trang Arena Pickleball Club', 'Tập Thể 810 ngõ 512 Ngọc Hồi, Văn Điển, Thanh Trì, TP Hà Nội', 'Hà Nội', 'Thanh Trì', 'Pickleball', 0, 180000, 120000, 150000, 200000, 20.938278, 105.842476, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 24:00
    ('alobo_sport_tm_coma5_sport_badminton', 'Tm  COMA5 Sport', 'Coma 5-70 Đ. Tây Mỗ, Tây Mỗ, Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Cầu lông', 1, 120000, 70000, 100000, 140000, 21.017557, 105.746826, 'court_badminton'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 24:00
    ('alobo_sport_nam_hai_phong_cn_1', 'Sân cầu lông Nam Hải Phong', 'Đường Ngô Xuân Quảng, Gia Lâm, Hà Nội.', 'Hà Nội', 'Gia Lâm', 'Cầu lông', 1, 120000, 70000, 100000, 140000, 21.004812, 105.935469, 'court_badminton'), -- alobo_hanoi_courts.csv | Giờ nguồn 19.25:00 - 23.25:00
    ('alobo_sport_dinh_le_hoc_vien_nong_nghiep_viet_nam', 'Sân cầu lông Đĩnh Lê - Học Viện Nông Nghiệp Việt Nam', 'Đường Ngô Xuân Quảng, Gia Lâm, Hà Nội', 'Hà Nội', 'Gia Lâm', 'Cầu lông', 1, 120000, 70000, 100000, 140000, 21.004756, 105.935466, 'court_badminton'), -- alobo_hanoi_courts.csv | Giờ nguồn 19.25:00 - 23.25:00
    ('alobo_tam_luu_sports', 'Tam Lưu Sports', '55 Đường Y,Đào Nguyên, tt. Trâu Quỳ, Gia Lâm Ng. 86 Đ. Trâu Quỳ, Trâu Quỳ, Gia Lâm, Hà Nội', 'Hà Nội', 'Gia Lâm', 'Cầu lông', 1, 120000, 70000, 100000, 140000, 21.004812, 105.935566, 'court_badminton'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 22:00
    ('alobo_sport_khu_the_thao_van_phu_san_pic_a45c47276', 'KHU THỂ THAO VĂN PHÚ,  SÂN PICKLEBALL X7 VĂN PHÚ, SÂN BÓNG ĐÁ X7 VĂN PHÚ', 'số 9 phố Hà Cầu, phường Phú La, Hà Đông', 'Hà Nội', 'Hà Đông', 'Pickleball', 0, 180000, 120000, 150000, 200000, 20.962152, 105.768218, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 24:00
    ('alobo_pickleball_pho_mieu', 'Pickle Ball Phố Miêu', 'Cafe & Tea 1982 Khu chợ Miêu Nha, P. Do Nha, Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.015802, 105.738034, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 23:00
    ('alobo_sport_pickleball_ha_dong_cn2', 'SÂN CẦU LÔNG TQT - DƯƠNG NỘI', 'Trường tiểu học Trần Quốc Toản, Dương Nội, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Cầu lông', 1, 120000, 70000, 100000, 140000, 20.988575, 105.744722, 'court_badminton'), -- alobo_hanoi_courts.csv | Giờ nguồn 7:00 - 23.5:00
    ('alobo_sport_pickleball_la_khe', 'Pickleball La Khê', 'Số 55 xóm ngõ đồi, tổ dân phố 4, phường La Khê, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Pickleball', 0, 180000, 120000, 150000, 200000, 20.95687, 105.766905, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 22:00
    ('alobo_sport_aba_fit_max_hud', 'ABA FIT MAX HUD', 'Lô đất CC3 Dự án Khu đô thị mới Vân Canh, Xã Vân Canh, Huyện Hoài Đức, Thành phố Hà Nội, Việt Nam', 'Hà Nội', 'Hoài Đức', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.042862, 105.72989, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5.5:00 - 22:00
    ('alobo_sport_pickleball_vietgangz', 'Vietgangz Pickleball', 'Kiêu Kỵ, Gia Lâm, Hà Nội', 'Hà Nội', 'Gia Lâm', 'Pickleball', 0, 180000, 120000, 150000, 200000, 20.985075, 105.946774, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 22:00
    ('alobo_sport_pickball_khanh_hoi', 'Pickleball Khánh Hội', '804 Quang Trung, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Pickleball', 0, 180000, 120000, 150000, 200000, 20.957074, 105.756266, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 22:00
    ('alobo_sport_clb_cau_long_44_bala', 'CLB Cầu Lông 44 Bala', '44 P. Ba La, Phú Lương, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Cầu lông', 1, 120000, 70000, 100000, 140000, 20.954675, 105.757094, 'court_badminton'), -- alobo_hanoi_courts.csv | Giờ nguồn 0:00 - 24:00
    ('alobo_sport_an_khanh_batminton', 'An Khánh Badminton', 'Ô A3.1 khu nhà kho - xưởng lô An Khánh - Thôn 1 xã Lại Yên - Hoài Đức - Hà Nội', 'Hà Nội', 'Hoài Đức', 'Cầu lông', 1, 120000, 70000, 100000, 140000, 21.019871, 105.716678, 'court_badminton'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 24:00
    ('alobo_sport_cm_pickleball', 'CM Pickleball', 'Khu đô thị mới Nguyên Khê, Đông Anh, Hà Nội', 'Hà Nội', 'Đông Anh', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.178944, 105.84036, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 24:00
    ('alobo_sport_urban_pickleball', 'URBAN PICKLEBALL 01', '5PQC+C5V Mê Linh, Hà Nội', 'Hà Nội', 'Mê Linh', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.188616, 105.720407, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 24:00
    ('alobo_sport_puzolan_pickleball', 'PUZOLAN CAFE & PICK', 'Sơn Lộc P. Tùng Thiện, Trung Sơn Trầm, Sơn Tây, Hà Nội', 'Hà Nội', 'Sơn Tây', 'Pickleball', 0, 180000, 120000, 150000, 200000, 21.114809, 105.492183, 'court_pickleball'), -- alobo_hanoi_courts.csv | Giờ nguồn 5:00 - 22:00
    ('alobo_fb_dinhthon_2', 'Sân bóng Đình Thôn 2', '15 Ngõ 180 Đường Đình Thôn, Mỹ Đình, Nam Từ Liêm, Hà Nội', 'Hà Nội', 'Nam Từ Liêm', 'Bóng đá', 0, 450000, 300000, 400000, 550000, 21.018973, 105.776613, 'court_soccer_field'), -- alobo_football_hanoi.sql | Giờ nguồn 5.5:00 - 22:00
    ('alobo_fb_thang_dung', 'Sân bóng Thành Dũng', '100 Đại lộ Chu Văn An cũ, Thanh Liệt, Thanh Trì, Hà Nội', 'Hà Nội', 'Thanh Trì', 'Bóng đá', 0, 500000, 350000, 450000, 600000, 20.976073, 105.816439, 'court_san_bong_da'), -- alobo_football_hanoi.sql | Giờ nguồn 5:00 - 22.25:00
    ('alobo_fb_van_phu_x7', 'Khu thể thao Văn Phú - Sân bóng đá X7', 'Số 9 phố Hà Cầu, phường Phú La, Hà Đông, Hà Nội', 'Hà Nội', 'Hà Đông', 'Bóng đá', 0, 450000, 300000, 400000, 550000, 20.962152, 105.768218, 'court_soccer_field'); -- alobo_football_hanoi.sql

-- Bí danh đã đối chiếu. Khi bí danh có trên máy đích, giữ ID đó và tránh thêm địa điểm thứ hai.
INSERT INTO es_bc_aliases (alias_id, source_id) VALUES
    ('hn_fb_san_bong_van_phu', 'alobo_fb_van_phu_x7'),
    ('alobo_sport_bongda_dinhthon_2', 'alobo_fb_dinhthon_2'),
    ('alobo_sport_san_bong_thang_dung', 'alobo_fb_thang_dung'),
    ('alobo_sport_san_cau_long_ton_that_thuyet_cn2', 'alobo_sport_pickleball_yen_hoa'),
    ('alobo_sport_pickleball_cong_vien_bac_linh_dam_', 'alobo_sport_pickleball_cong_vien_bac_linh_dam_nhat'),
    ('alobo_sport_win_pickleball_club_ha_noi', 'alobo_sport_win_pickleball_club'),
    ('alobo_sport_pickleball_the_pickleball_lounge', 'alobo_sport_the_pickleball_lounge'),
    ('alobo_sport_nam_hai_phong_badminton', 'alobo_sport_nam_hai_phong_cn_1');

-- Sân con dùng ID và cách ghép sân của cấu hình có sẵn. Sân thiếu sơ đồ dùng một mặt sân thử nghiệm.
INSERT INTO es_bc_fields (id, court_id, field_label, field_detail, field_type, resource_keys, is_active) VALUES
    ('hanoi_fb_hoang_cau_7_1', 'hanoi_fb_hoang_cau', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_hoang_cau:g1', 1),
    ('hanoi_fb_hoang_cau_7_2', 'hanoi_fb_hoang_cau', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_hoang_cau:g2', 1),
    ('hanoi_fb_hoang_cau_7_3', 'hanoi_fb_hoang_cau', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_hoang_cau:g3', 1),
    ('hanoi_fb_hoang_cau_7_4', 'hanoi_fb_hoang_cau', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_hoang_cau:g4', 1),
    ('hanoi_fb_thuy_loi_7_1', 'hanoi_fb_thuy_loi', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo có khán đài A-B', '7_VS_7', 'hanoi_fb_thuy_loi:g1', 1),
    ('hanoi_fb_thuy_loi_7_2', 'hanoi_fb_thuy_loi', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo có khán đài A-B', '7_VS_7', 'hanoi_fb_thuy_loi:g2', 1),
    ('hanoi_fb_thuy_loi_7_3', 'hanoi_fb_thuy_loi', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo có khán đài A-B', '7_VS_7', 'hanoi_fb_thuy_loi:g3', 1),
    ('hanoi_fb_thuy_loi_7_4', 'hanoi_fb_thuy_loi', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo có khán đài A-B', '7_VS_7', 'hanoi_fb_thuy_loi:g4', 1),
    ('hanoi_fb_thuy_loi_11', 'hanoi_fb_thuy_loi', 'Sân 11', 'Sân 11 người ghép · cấu hình thử nghiệm', '11_VS_11', 'hanoi_fb_thuy_loi:g1,hanoi_fb_thuy_loi:g2,hanoi_fb_thuy_loi:g3,hanoi_fb_thuy_loi:g4', 1),
    ('hanoi_fb_y_ha_noi_7_1', 'hanoi_fb_y_ha_noi', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo sợi đệm cao su', '7_VS_7', 'hanoi_fb_y_ha_noi:g1', 1),
    ('hanoi_fb_y_ha_noi_7_2', 'hanoi_fb_y_ha_noi', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo sợi đệm cao su', '7_VS_7', 'hanoi_fb_y_ha_noi:g2', 1),
    ('hanoi_fb_y_ha_noi_7_3', 'hanoi_fb_y_ha_noi', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo sợi đệm cao su', '7_VS_7', 'hanoi_fb_y_ha_noi:g3', 1),
    ('hanoi_fb_y_ha_noi_7_4', 'hanoi_fb_y_ha_noi', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo sợi đệm cao su', '7_VS_7', 'hanoi_fb_y_ha_noi:g4', 1),
    ('hanoi_fb_cong_doan_7_1', 'hanoi_fb_cong_doan', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_cong_doan:g1', 1),
    ('hanoi_fb_cong_doan_7_2', 'hanoi_fb_cong_doan', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_cong_doan:g2', 1),
    ('hanoi_fb_phuc_xa_7_1', 'hanoi_fb_phuc_xa', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_phuc_xa:g1', 1),
    ('hanoi_fb_phuc_xa_7_2', 'hanoi_fb_phuc_xa', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_phuc_xa:g2', 1),
    ('hanoi_fb_phuc_xa_7_3', 'hanoi_fb_phuc_xa', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_phuc_xa:g3', 1),
    ('hanoi_fb_bach_khoa_7_1', 'hanoi_fb_bach_khoa', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo tiêu chuẩn thi đấu sinh viên', '7_VS_7', 'hanoi_fb_bach_khoa:g1', 1),
    ('hanoi_fb_bach_khoa_7_2', 'hanoi_fb_bach_khoa', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo tiêu chuẩn thi đấu sinh viên', '7_VS_7', 'hanoi_fb_bach_khoa:g2', 1),
    ('hanoi_fb_bach_khoa_7_3', 'hanoi_fb_bach_khoa', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo tiêu chuẩn thi đấu sinh viên', '7_VS_7', 'hanoi_fb_bach_khoa:g3', 1),
    ('hanoi_fb_bach_khoa_7_4', 'hanoi_fb_bach_khoa', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo tiêu chuẩn thi đấu sinh viên', '7_VS_7', 'hanoi_fb_bach_khoa:g4', 1),
    ('hanoi_fb_bach_khoa_7_5', 'hanoi_fb_bach_khoa', 'Sân 7 số 5', 'Sân 7 người số 5 · Cỏ nhân tạo tiêu chuẩn thi đấu sinh viên', '7_VS_7', 'hanoi_fb_bach_khoa:g5', 1),
    ('hanoi_fb_bach_khoa_7_6', 'hanoi_fb_bach_khoa', 'Sân 7 số 6', 'Sân 7 người số 6 · Cỏ nhân tạo tiêu chuẩn thi đấu sinh viên', '7_VS_7', 'hanoi_fb_bach_khoa:g6', 1),
    ('hanoi_fb_bach_khoa_11', 'hanoi_fb_bach_khoa', 'Sân 11', 'Sân 11 người ghép · cấu hình thử nghiệm', '11_VS_11', 'hanoi_fb_bach_khoa:g1,hanoi_fb_bach_khoa:g2,hanoi_fb_bach_khoa:g3,hanoi_fb_bach_khoa:g4,hanoi_fb_bach_khoa:g5,hanoi_fb_bach_khoa:g6', 1),
    ('hanoi_fb_kinh_te_quoc_dan_7_1', 'hanoi_fb_kinh_te_quoc_dan', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_kinh_te_quoc_dan:g1', 1),
    ('hanoi_fb_kinh_te_quoc_dan_7_2', 'hanoi_fb_kinh_te_quoc_dan', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_kinh_te_quoc_dan:g2', 1),
    ('hanoi_fb_kinh_te_quoc_dan_7_3', 'hanoi_fb_kinh_te_quoc_dan', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_kinh_te_quoc_dan:g3', 1),
    ('hanoi_fb_vo_thi_sau_7_1', 'hanoi_fb_vo_thi_sau', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_vo_thi_sau:g1', 1),
    ('hanoi_fb_vo_thi_sau_7_2', 'hanoi_fb_vo_thi_sau', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_vo_thi_sau:g2', 1),
    ('hanoi_fb_vo_thi_sau_7_3', 'hanoi_fb_vo_thi_sau', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_vo_thi_sau:g3', 1),
    ('hanoi_fb_vo_thi_sau_7_4', 'hanoi_fb_vo_thi_sau', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_vo_thi_sau:g4', 1),
    ('hanoi_fb_nguyen_khoai_7_1', 'hanoi_fb_nguyen_khoai', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo ngoài bãi sông', '7_VS_7', 'hanoi_fb_nguyen_khoai:g1', 1),
    ('hanoi_fb_nguyen_khoai_7_2', 'hanoi_fb_nguyen_khoai', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo ngoài bãi sông', '7_VS_7', 'hanoi_fb_nguyen_khoai:g2', 1),
    ('hanoi_fb_nguyen_khoai_7_3', 'hanoi_fb_nguyen_khoai', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo ngoài bãi sông', '7_VS_7', 'hanoi_fb_nguyen_khoai:g3', 1),
    ('hanoi_fb_ha_noi_water_khu_lien_hop_7_1', 'hanoi_fb_ha_noi_water_khu_lien_hop', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ha_noi_water_khu_lien_hop:g1', 1),
    ('hanoi_fb_ha_noi_water_khu_lien_hop_7_2', 'hanoi_fb_ha_noi_water_khu_lien_hop', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ha_noi_water_khu_lien_hop:g2', 1),
    ('hanoi_fb_dong_da_dang_tien_dong_7_1', 'hanoi_fb_dong_da_dang_tien_dong', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dong_da_dang_tien_dong:g1', 1),
    ('hanoi_fb_dong_da_dang_tien_dong_7_2', 'hanoi_fb_dong_da_dang_tien_dong', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dong_da_dang_tien_dong:g2', 1),
    ('hanoi_fb_dong_da_dang_tien_dong_7_3', 'hanoi_fb_dong_da_dang_tien_dong', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dong_da_dang_tien_dong:g3', 1),
    ('hanoi_fb_dong_da_hao_nam_7_1', 'hanoi_fb_dong_da_hao_nam', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dong_da_hao_nam:g1', 1),
    ('hanoi_fb_dong_da_hao_nam_7_2', 'hanoi_fb_dong_da_hao_nam', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dong_da_hao_nam:g2', 1),
    ('hanoi_fb_dong_da_hao_nam_cat_linh_7_1', 'hanoi_fb_dong_da_hao_nam_cat_linh', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dong_da_hao_nam_cat_linh:g1', 1),
    ('hanoi_fb_dong_da_hao_nam_cat_linh_7_2', 'hanoi_fb_dong_da_hao_nam_cat_linh', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dong_da_hao_nam_cat_linh:g2', 1),
    ('hanoi_fb_ba_dinh_doi_can_7_1', 'hanoi_fb_ba_dinh_doi_can', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ba_dinh_doi_can:g1', 1),
    ('hanoi_fb_ba_dinh_doi_can_7_2', 'hanoi_fb_ba_dinh_doi_can', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ba_dinh_doi_can:g2', 1),
    ('hanoi_fb_dong_da_chua_boc_7_1', 'hanoi_fb_dong_da_chua_boc', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo trong trường HVNH', '7_VS_7', 'hanoi_fb_dong_da_chua_boc:g1', 1),
    ('hanoi_fb_dong_da_chua_boc_7_2', 'hanoi_fb_dong_da_chua_boc', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo trong trường HVNH', '7_VS_7', 'hanoi_fb_dong_da_chua_boc:g2', 1),
    ('hanoi_fb_dong_da_chua_boc_7_3', 'hanoi_fb_dong_da_chua_boc', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo trong trường HVNH', '7_VS_7', 'hanoi_fb_dong_da_chua_boc:g3', 1),
    ('hanoi_fb_phong_khong_khong_quan_7_1', 'hanoi_fb_phong_khong_khong_quan', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo chất lượng cao', '7_VS_7', 'hanoi_fb_phong_khong_khong_quan:g1', 1),
    ('hanoi_fb_phong_khong_khong_quan_7_2', 'hanoi_fb_phong_khong_khong_quan', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo chất lượng cao', '7_VS_7', 'hanoi_fb_phong_khong_khong_quan:g2', 1),
    ('hanoi_fb_phong_khong_khong_quan_7_3', 'hanoi_fb_phong_khong_khong_quan', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo chất lượng cao', '7_VS_7', 'hanoi_fb_phong_khong_khong_quan:g3', 1),
    ('hanoi_fb_phong_khong_khong_quan_7_4', 'hanoi_fb_phong_khong_khong_quan', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo chất lượng cao', '7_VS_7', 'hanoi_fb_phong_khong_khong_quan:g4', 1),
    ('hanoi_fb_phong_khong_khong_quan_7_5', 'hanoi_fb_phong_khong_khong_quan', 'Sân 7 số 5', 'Sân 7 người số 5 · Cỏ nhân tạo chất lượng cao', '7_VS_7', 'hanoi_fb_phong_khong_khong_quan:g5', 1),
    ('hanoi_fb_phong_khong_khong_quan_7_6', 'hanoi_fb_phong_khong_khong_quan', 'Sân 7 số 6', 'Sân 7 người số 6 · Cỏ nhân tạo chất lượng cao', '7_VS_7', 'hanoi_fb_phong_khong_khong_quan:g6', 1),
    ('hanoi_fb_phong_khong_khong_quan_7_7', 'hanoi_fb_phong_khong_khong_quan', 'Sân 7 số 7', 'Sân 7 người số 7 · Cỏ nhân tạo chất lượng cao', '7_VS_7', 'hanoi_fb_phong_khong_khong_quan:g7', 1),
    ('hanoi_fb_phong_khong_khong_quan_11', 'hanoi_fb_phong_khong_khong_quan', 'Sân 11', 'Sân 11 người ghép · cấu hình thử nghiệm', '11_VS_11', 'hanoi_fb_phong_khong_khong_quan:g1,hanoi_fb_phong_khong_khong_quan:g2,hanoi_fb_phong_khong_khong_quan:g3,hanoi_fb_phong_khong_khong_quan:g4,hanoi_fb_phong_khong_khong_quan:g5,hanoi_fb_phong_khong_khong_quan:g6,hanoi_fb_phong_khong_khong_quan:g7', 1),
    ('hanoi_fb_khuong_dinh_7_1', 'hanoi_fb_khuong_dinh', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_khuong_dinh:g1', 1),
    ('hanoi_fb_khuong_dinh_7_2', 'hanoi_fb_khuong_dinh', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_khuong_dinh:g2', 1),
    ('hanoi_fb_khuong_dinh_7_3', 'hanoi_fb_khuong_dinh', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_khuong_dinh:g3', 1),
    ('hanoi_fb_khuong_dinh_7_4', 'hanoi_fb_khuong_dinh', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_khuong_dinh:g4', 1),
    ('hanoi_fb_thuong_dinh_7_1', 'hanoi_fb_thuong_dinh', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_thuong_dinh:g1', 1),
    ('hanoi_fb_thuong_dinh_7_2', 'hanoi_fb_thuong_dinh', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_thuong_dinh:g2', 1),
    ('hanoi_fb_thuong_dinh_7_3', 'hanoi_fb_thuong_dinh', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_thuong_dinh:g3', 1),
    ('hanoi_fb_ha_dinh_7_1', 'hanoi_fb_ha_dinh', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ha_dinh:g1', 1),
    ('hanoi_fb_ha_dinh_7_2', 'hanoi_fb_ha_dinh', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ha_dinh:g2', 1),
    ('hanoi_fb_ha_dinh_7_3', 'hanoi_fb_ha_dinh', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ha_dinh:g3', 1),
    ('hanoi_fb_ha_dinh_7_4', 'hanoi_fb_ha_dinh', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ha_dinh:g4', 1),
    ('hanoi_fb_quan_he_giao_thong_7_1', 'hanoi_fb_quan_he_giao_thong', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_quan_he_giao_thong:g1', 1),
    ('hanoi_fb_quan_he_giao_thong_7_2', 'hanoi_fb_quan_he_giao_thong', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_quan_he_giao_thong:g2', 1),
    ('hanoi_fb_quan_he_giao_thong_7_3', 'hanoi_fb_quan_he_giao_thong', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_quan_he_giao_thong:g3', 1),
    ('hanoi_fb_chua_lang_7_1', 'hanoi_fb_chua_lang', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_chua_lang:g1', 1),
    ('hanoi_fb_chua_lang_7_2', 'hanoi_fb_chua_lang', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_chua_lang:g2', 1),
    ('hanoi_fb_su_pham_7_1', 'hanoi_fb_su_pham', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo tiêu chuẩn VFF', '7_VS_7', 'hanoi_fb_su_pham:g1', 1),
    ('hanoi_fb_su_pham_7_2', 'hanoi_fb_su_pham', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo tiêu chuẩn VFF', '7_VS_7', 'hanoi_fb_su_pham:g2', 1),
    ('hanoi_fb_su_pham_7_3', 'hanoi_fb_su_pham', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo tiêu chuẩn VFF', '7_VS_7', 'hanoi_fb_su_pham:g3', 1),
    ('hanoi_fb_su_pham_7_4', 'hanoi_fb_su_pham', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo tiêu chuẩn VFF', '7_VS_7', 'hanoi_fb_su_pham:g4', 1),
    ('hanoi_fb_su_pham_7_5', 'hanoi_fb_su_pham', 'Sân 7 số 5', 'Sân 7 người số 5 · Cỏ nhân tạo tiêu chuẩn VFF', '7_VS_7', 'hanoi_fb_su_pham:g5', 1),
    ('hanoi_fb_su_pham_7_6', 'hanoi_fb_su_pham', 'Sân 7 số 6', 'Sân 7 người số 6 · Cỏ nhân tạo tiêu chuẩn VFF', '7_VS_7', 'hanoi_fb_su_pham:g6', 1),
    ('hanoi_fb_su_pham_11', 'hanoi_fb_su_pham', 'Sân 11', 'Sân 11 người ghép · cấu hình thử nghiệm', '11_VS_11', 'hanoi_fb_su_pham:g1,hanoi_fb_su_pham:g2,hanoi_fb_su_pham:g3,hanoi_fb_su_pham:g4,hanoi_fb_su_pham:g5,hanoi_fb_su_pham:g6', 1),
    ('hanoi_fb_nghia_do_7_1', 'hanoi_fb_nghia_do', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_nghia_do:g1', 1),
    ('hanoi_fb_nghia_do_7_2', 'hanoi_fb_nghia_do', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_nghia_do:g2', 1),
    ('hanoi_fb_nghia_do_7_3', 'hanoi_fb_nghia_do', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_nghia_do:g3', 1),
    ('hanoi_fb_quan_ngua_7_1', 'hanoi_fb_quan_ngua', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo trong khuôn viên thể thao', '7_VS_7', 'hanoi_fb_quan_ngua:g1', 1),
    ('hanoi_fb_quan_ngua_7_2', 'hanoi_fb_quan_ngua', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo trong khuôn viên thể thao', '7_VS_7', 'hanoi_fb_quan_ngua:g2', 1),
    ('hanoi_fb_quan_ngua_7_3', 'hanoi_fb_quan_ngua', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo trong khuôn viên thể thao', '7_VS_7', 'hanoi_fb_quan_ngua:g3', 1),
    ('hanoi_fb_quan_ngua_7_4', 'hanoi_fb_quan_ngua', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo trong khuôn viên thể thao', '7_VS_7', 'hanoi_fb_quan_ngua:g4', 1),
    ('hanoi_fb_nhat_tan_an_duong_vuong_7_1', 'hanoi_fb_nhat_tan_an_duong_vuong', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo ven hồ', '7_VS_7', 'hanoi_fb_nhat_tan_an_duong_vuong:g1', 1),
    ('hanoi_fb_nhat_tan_an_duong_vuong_7_2', 'hanoi_fb_nhat_tan_an_duong_vuong', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo ven hồ', '7_VS_7', 'hanoi_fb_nhat_tan_an_duong_vuong:g2', 1),
    ('hanoi_fb_nhat_tan_an_duong_vuong_7_3', 'hanoi_fb_nhat_tan_an_duong_vuong', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo ven hồ', '7_VS_7', 'hanoi_fb_nhat_tan_an_duong_vuong:g3', 1),
    ('hanoi_fb_nhat_tan_an_duong_vuong_7_4', 'hanoi_fb_nhat_tan_an_duong_vuong', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo ven hồ', '7_VS_7', 'hanoi_fb_nhat_tan_an_duong_vuong:g4', 1),
    ('hanoi_fb_xuan_la_7_1', 'hanoi_fb_xuan_la', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_xuan_la:g1', 1),
    ('hanoi_fb_xuan_la_7_2', 'hanoi_fb_xuan_la', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_xuan_la:g2', 1),
    ('hanoi_fb_xuan_la_7_3', 'hanoi_fb_xuan_la', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_xuan_la:g3', 1),
    ('hanoi_fb_xuan_la_7_4', 'hanoi_fb_xuan_la', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_xuan_la:g4', 1),
    ('hanoi_fb_thanh_xuan_khuong_trung_7_1', 'hanoi_fb_thanh_xuan_khuong_trung', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo quanh hồ Đầm Hồng', '7_VS_7', 'hanoi_fb_thanh_xuan_khuong_trung:g1', 1),
    ('hanoi_fb_thanh_xuan_khuong_trung_7_2', 'hanoi_fb_thanh_xuan_khuong_trung', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo quanh hồ Đầm Hồng', '7_VS_7', 'hanoi_fb_thanh_xuan_khuong_trung:g2', 1),
    ('hanoi_fb_thanh_xuan_khuong_trung_7_3', 'hanoi_fb_thanh_xuan_khuong_trung', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo quanh hồ Đầm Hồng', '7_VS_7', 'hanoi_fb_thanh_xuan_khuong_trung:g3', 1),
    ('hanoi_fb_thanh_xuan_khuong_trung_7_4', 'hanoi_fb_thanh_xuan_khuong_trung', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo quanh hồ Đầm Hồng', '7_VS_7', 'hanoi_fb_thanh_xuan_khuong_trung:g4', 1),
    ('hanoi_fb_thanh_xuan_khuong_trung_7_5', 'hanoi_fb_thanh_xuan_khuong_trung', 'Sân 7 số 5', 'Sân 7 người số 5 · Cỏ nhân tạo quanh hồ Đầm Hồng', '7_VS_7', 'hanoi_fb_thanh_xuan_khuong_trung:g5', 1),
    ('hanoi_fb_tay_ho_an_duong_nghi_tam_7_1', 'hanoi_fb_tay_ho_an_duong_nghi_tam', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo bãi An Dương', '7_VS_7', 'hanoi_fb_tay_ho_an_duong_nghi_tam:g1', 1),
    ('hanoi_fb_tay_ho_an_duong_nghi_tam_7_2', 'hanoi_fb_tay_ho_an_duong_nghi_tam', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo bãi An Dương', '7_VS_7', 'hanoi_fb_tay_ho_an_duong_nghi_tam:g2', 1),
    ('hanoi_fb_tay_ho_an_duong_nghi_tam_7_3', 'hanoi_fb_tay_ho_an_duong_nghi_tam', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo bãi An Dương', '7_VS_7', 'hanoi_fb_tay_ho_an_duong_nghi_tam:g3', 1),
    ('hanoi_fb_hoang_mai_kim_luy_tan_mai_7_1', 'hanoi_fb_hoang_mai_kim_luy_tan_mai', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_hoang_mai_kim_luy_tan_mai:g1', 1),
    ('hanoi_fb_hoang_mai_kim_luy_tan_mai_7_2', 'hanoi_fb_hoang_mai_kim_luy_tan_mai', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_hoang_mai_kim_luy_tan_mai:g2', 1),
    ('hanoi_fb_hoang_mai_kim_luy_tan_mai_7_3', 'hanoi_fb_hoang_mai_kim_luy_tan_mai', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_hoang_mai_kim_luy_tan_mai:g3', 1),
    ('hanoi_fb_hoang_mai_kim_luy_tan_mai_7_4', 'hanoi_fb_hoang_mai_kim_luy_tan_mai', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_hoang_mai_kim_luy_tan_mai:g4', 1),
    ('hanoi_fb_hoang_mai_den_lu_7_1', 'hanoi_fb_hoang_mai_den_lu', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo quanh hồ', '7_VS_7', 'hanoi_fb_hoang_mai_den_lu:g1', 1),
    ('hanoi_fb_hoang_mai_den_lu_7_2', 'hanoi_fb_hoang_mai_den_lu', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo quanh hồ', '7_VS_7', 'hanoi_fb_hoang_mai_den_lu:g2', 1),
    ('hanoi_fb_hoang_mai_den_lu_7_3', 'hanoi_fb_hoang_mai_den_lu', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo quanh hồ', '7_VS_7', 'hanoi_fb_hoang_mai_den_lu:g3', 1),
    ('hanoi_fb_hoang_mai_den_lu_7_4', 'hanoi_fb_hoang_mai_den_lu', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo quanh hồ', '7_VS_7', 'hanoi_fb_hoang_mai_den_lu:g4', 1),
    ('hanoi_fb_hoang_mai_vinh_tuy_linh_nam_7_1', 'hanoi_fb_hoang_mai_vinh_tuy_linh_nam', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_hoang_mai_vinh_tuy_linh_nam:g1', 1),
    ('hanoi_fb_hoang_mai_vinh_tuy_linh_nam_7_2', 'hanoi_fb_hoang_mai_vinh_tuy_linh_nam', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_hoang_mai_vinh_tuy_linh_nam:g2', 1),
    ('hanoi_fb_hoang_mai_vinh_tuy_linh_nam_7_3', 'hanoi_fb_hoang_mai_vinh_tuy_linh_nam', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_hoang_mai_vinh_tuy_linh_nam:g3', 1),
    ('hanoi_fb_hai_ba_trung_vinh_tuy_time_city_7_1', 'hanoi_fb_hai_ba_trung_vinh_tuy_time_city', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo trong KĐT Times City', '7_VS_7', 'hanoi_fb_hai_ba_trung_vinh_tuy_time_city:g1', 1),
    ('hanoi_fb_hai_ba_trung_vinh_tuy_time_city_7_2', 'hanoi_fb_hai_ba_trung_vinh_tuy_time_city', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo trong KĐT Times City', '7_VS_7', 'hanoi_fb_hai_ba_trung_vinh_tuy_time_city:g2', 1),
    ('hanoi_fb_hai_ba_trung_vinh_tuy_time_city_7_3', 'hanoi_fb_hai_ba_trung_vinh_tuy_time_city', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo trong KĐT Times City', '7_VS_7', 'hanoi_fb_hai_ba_trung_vinh_tuy_time_city:g3', 1),
    ('hanoi_fb_hai_ba_trung_vinh_tuy_time_city_7_4', 'hanoi_fb_hai_ba_trung_vinh_tuy_time_city', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo trong KĐT Times City', '7_VS_7', 'hanoi_fb_hai_ba_trung_vinh_tuy_time_city:g4', 1),
    ('hanoi_fb_ba_dinh_hoang_hoa_tham_7_1', 'hanoi_fb_ba_dinh_hoang_hoa_tham', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ba_dinh_hoang_hoa_tham:g1', 1),
    ('hanoi_fb_ba_dinh_hoang_hoa_tham_7_2', 'hanoi_fb_ba_dinh_hoang_hoa_tham', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ba_dinh_hoang_hoa_tham:g2', 1),
    ('hanoi_fb_ba_dinh_hoang_hoa_tham_7_3', 'hanoi_fb_ba_dinh_hoang_hoa_tham', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ba_dinh_hoang_hoa_tham:g3', 1),
    ('hanoi_fb_thanh_lam_green_park_7_1', 'hanoi_fb_thanh_lam_green_park', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo sợi đệm cao su tiêu chuẩn FIFA', '7_VS_7', 'hanoi_fb_thanh_lam_green_park:g1', 1),
    ('hanoi_fb_thanh_lam_green_park_7_2', 'hanoi_fb_thanh_lam_green_park', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo sợi đệm cao su tiêu chuẩn FIFA', '7_VS_7', 'hanoi_fb_thanh_lam_green_park:g2', 1),
    ('hanoi_fb_thanh_lam_green_park_7_3', 'hanoi_fb_thanh_lam_green_park', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo sợi đệm cao su tiêu chuẩn FIFA', '7_VS_7', 'hanoi_fb_thanh_lam_green_park:g3', 1),
    ('hanoi_fb_thanh_lam_green_park_7_4', 'hanoi_fb_thanh_lam_green_park', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo sợi đệm cao su tiêu chuẩn FIFA', '7_VS_7', 'hanoi_fb_thanh_lam_green_park:g4', 1);

INSERT INTO es_bc_fields (id, court_id, field_label, field_detail, field_type, resource_keys, is_active) VALUES
    ('hanoi_fb_thanh_lam_green_park_7_5', 'hanoi_fb_thanh_lam_green_park', 'Sân 7 số 5', 'Sân 7 người số 5 · Cỏ nhân tạo sợi đệm cao su tiêu chuẩn FIFA', '7_VS_7', 'hanoi_fb_thanh_lam_green_park:g5', 1),
    ('hanoi_fb_thanh_lam_green_park_7_6', 'hanoi_fb_thanh_lam_green_park', 'Sân 7 số 6', 'Sân 7 người số 6 · Cỏ nhân tạo sợi đệm cao su tiêu chuẩn FIFA', '7_VS_7', 'hanoi_fb_thanh_lam_green_park:g6', 1),
    ('hanoi_fb_mai_dich_7_1', 'hanoi_fb_mai_dich', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_mai_dich:g1', 1),
    ('hanoi_fb_mai_dich_7_2', 'hanoi_fb_mai_dich', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_mai_dich:g2', 1),
    ('hanoi_fb_mai_dich_7_3', 'hanoi_fb_mai_dich', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_mai_dich:g3', 1),
    ('hanoi_fb_mai_dich_7_4', 'hanoi_fb_mai_dich', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_mai_dich:g4', 1),
    ('hanoi_fb_trung_kinh_ha_7_1', 'hanoi_fb_trung_kinh_ha', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_trung_kinh_ha:g1', 1),
    ('hanoi_fb_trung_kinh_ha_7_2', 'hanoi_fb_trung_kinh_ha', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_trung_kinh_ha:g2', 1),
    ('hanoi_fb_trung_kinh_ha_7_3', 'hanoi_fb_trung_kinh_ha', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_trung_kinh_ha:g3', 1),
    ('hanoi_fb_trung_kinh_ha_7_4', 'hanoi_fb_trung_kinh_ha', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_trung_kinh_ha:g4', 1),
    ('hanoi_fb_nguyen_chanh_7_1', 'hanoi_fb_nguyen_chanh', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_nguyen_chanh:g1', 1),
    ('hanoi_fb_nguyen_chanh_7_2', 'hanoi_fb_nguyen_chanh', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_nguyen_chanh:g2', 1),
    ('hanoi_fb_nguyen_chanh_7_3', 'hanoi_fb_nguyen_chanh', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_nguyen_chanh:g3', 1),
    ('hanoi_fb_nguyen_chanh_7_4', 'hanoi_fb_nguyen_chanh', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_nguyen_chanh:g4', 1),
    ('hanoi_fb_yen_hoa_nam_trung_yen_7_1', 'hanoi_fb_yen_hoa_nam_trung_yen', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_yen_hoa_nam_trung_yen:g1', 1),
    ('hanoi_fb_yen_hoa_nam_trung_yen_7_2', 'hanoi_fb_yen_hoa_nam_trung_yen', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_yen_hoa_nam_trung_yen:g2', 1),
    ('hanoi_fb_yen_hoa_nam_trung_yen_7_3', 'hanoi_fb_yen_hoa_nam_trung_yen', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_yen_hoa_nam_trung_yen:g3', 1),
    ('hanoi_fb_yen_hoa_nam_trung_yen_7_4', 'hanoi_fb_yen_hoa_nam_trung_yen', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_yen_hoa_nam_trung_yen:g4', 1),
    ('hanoi_fb_yen_hoa_nam_trung_yen_7_5', 'hanoi_fb_yen_hoa_nam_trung_yen', 'Sân 7 số 5', 'Sân 7 người số 5 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_yen_hoa_nam_trung_yen:g5', 1),
    ('hanoi_fb_duy_tan_7_1', 'hanoi_fb_duy_tan', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_duy_tan:g1', 1),
    ('hanoi_fb_duy_tan_7_2', 'hanoi_fb_duy_tan', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_duy_tan:g2', 1),
    ('hanoi_fb_duy_tan_7_3', 'hanoi_fb_duy_tan', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_duy_tan:g3', 1),
    ('hanoi_fb_cuong_quoc_7_1', 'hanoi_fb_cuong_quoc', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo tiêu chuẩn HPL bóng đá phủi', '7_VS_7', 'hanoi_fb_cuong_quoc:g1', 1),
    ('hanoi_fb_cuong_quoc_7_2', 'hanoi_fb_cuong_quoc', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo tiêu chuẩn HPL bóng đá phủi', '7_VS_7', 'hanoi_fb_cuong_quoc:g2', 1),
    ('hanoi_fb_cuong_quoc_7_3', 'hanoi_fb_cuong_quoc', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo tiêu chuẩn HPL bóng đá phủi', '7_VS_7', 'hanoi_fb_cuong_quoc:g3', 1),
    ('hanoi_fb_cuong_quoc_7_4', 'hanoi_fb_cuong_quoc', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo tiêu chuẩn HPL bóng đá phủi', '7_VS_7', 'hanoi_fb_cuong_quoc:g4', 1),
    ('hanoi_fb_cuong_quoc_7_5', 'hanoi_fb_cuong_quoc', 'Sân 7 số 5', 'Sân 7 người số 5 · Cỏ nhân tạo tiêu chuẩn HPL bóng đá phủi', '7_VS_7', 'hanoi_fb_cuong_quoc:g5', 1),
    ('hanoi_fb_cuong_quoc_7_6', 'hanoi_fb_cuong_quoc', 'Sân 7 số 6', 'Sân 7 người số 6 · Cỏ nhân tạo tiêu chuẩn HPL bóng đá phủi', '7_VS_7', 'hanoi_fb_cuong_quoc:g6', 1),
    ('hanoi_fb_cuong_quoc_11', 'hanoi_fb_cuong_quoc', 'Sân 11', 'Sân 11 người ghép · cấu hình thử nghiệm', '11_VS_11', 'hanoi_fb_cuong_quoc:g1,hanoi_fb_cuong_quoc:g2,hanoi_fb_cuong_quoc:g3,hanoi_fb_cuong_quoc:g4,hanoi_fb_cuong_quoc:g5,hanoi_fb_cuong_quoc:g6', 1),
    ('hanoi_fb_thanh_phat_hoang_mai_7_1', 'hanoi_fb_thanh_phat_hoang_mai', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo chất lượng cao', '7_VS_7', 'hanoi_fb_thanh_phat_hoang_mai:g1', 1),
    ('hanoi_fb_thanh_phat_hoang_mai_7_2', 'hanoi_fb_thanh_phat_hoang_mai', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo chất lượng cao', '7_VS_7', 'hanoi_fb_thanh_phat_hoang_mai:g2', 1),
    ('hanoi_fb_thanh_phat_hoang_mai_7_3', 'hanoi_fb_thanh_phat_hoang_mai', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo chất lượng cao', '7_VS_7', 'hanoi_fb_thanh_phat_hoang_mai:g3', 1),
    ('hanoi_fb_thanh_phat_hoang_mai_7_4', 'hanoi_fb_thanh_phat_hoang_mai', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo chất lượng cao', '7_VS_7', 'hanoi_fb_thanh_phat_hoang_mai:g4', 1),
    ('hanoi_fb_thanh_phat_hoang_mai_7_5', 'hanoi_fb_thanh_phat_hoang_mai', 'Sân 7 số 5', 'Sân 7 người số 5 · Cỏ nhân tạo chất lượng cao', '7_VS_7', 'hanoi_fb_thanh_phat_hoang_mai:g5', 1),
    ('hanoi_fb_bo_cong_an_nguyen_xien_7_1', 'hanoi_fb_bo_cong_an_nguyen_xien', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo trong liên hợp thể thao BCA', '7_VS_7', 'hanoi_fb_bo_cong_an_nguyen_xien:g1', 1),
    ('hanoi_fb_bo_cong_an_nguyen_xien_7_2', 'hanoi_fb_bo_cong_an_nguyen_xien', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo trong liên hợp thể thao BCA', '7_VS_7', 'hanoi_fb_bo_cong_an_nguyen_xien:g2', 1),
    ('hanoi_fb_bo_cong_an_nguyen_xien_7_3', 'hanoi_fb_bo_cong_an_nguyen_xien', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo trong liên hợp thể thao BCA', '7_VS_7', 'hanoi_fb_bo_cong_an_nguyen_xien:g3', 1),
    ('hanoi_fb_bo_cong_an_nguyen_xien_7_4', 'hanoi_fb_bo_cong_an_nguyen_xien', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo trong liên hợp thể thao BCA', '7_VS_7', 'hanoi_fb_bo_cong_an_nguyen_xien:g4', 1),
    ('hanoi_fb_bo_cong_an_nguyen_xien_7_5', 'hanoi_fb_bo_cong_an_nguyen_xien', 'Sân 7 số 5', 'Sân 7 người số 5 · Cỏ nhân tạo trong liên hợp thể thao BCA', '7_VS_7', 'hanoi_fb_bo_cong_an_nguyen_xien:g5', 1),
    ('hanoi_fb_bo_cong_an_nguyen_xien_7_6', 'hanoi_fb_bo_cong_an_nguyen_xien', 'Sân 7 số 6', 'Sân 7 người số 6 · Cỏ nhân tạo trong liên hợp thể thao BCA', '7_VS_7', 'hanoi_fb_bo_cong_an_nguyen_xien:g6', 1),
    ('hanoi_fb_bo_cong_an_nguyen_xien_11', 'hanoi_fb_bo_cong_an_nguyen_xien', 'Sân 11', 'Sân 11 người ghép · cấu hình thử nghiệm', '11_VS_11', 'hanoi_fb_bo_cong_an_nguyen_xien:g1,hanoi_fb_bo_cong_an_nguyen_xien:g2,hanoi_fb_bo_cong_an_nguyen_xien:g3,hanoi_fb_bo_cong_an_nguyen_xien:g4,hanoi_fb_bo_cong_an_nguyen_xien:g5,hanoi_fb_bo_cong_an_nguyen_xien:g6', 1),
    ('hanoi_fb_dinh_cong_7_1', 'hanoi_fb_dinh_cong', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dinh_cong:g1', 1),
    ('hanoi_fb_dinh_cong_7_2', 'hanoi_fb_dinh_cong', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dinh_cong:g2', 1),
    ('hanoi_fb_dinh_cong_7_3', 'hanoi_fb_dinh_cong', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dinh_cong:g3', 1),
    ('hanoi_fb_dinh_cong_7_4', 'hanoi_fb_dinh_cong', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dinh_cong:g4', 1),
    ('hanoi_fb_linh_dam_7_1', 'hanoi_fb_linh_dam', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo quanh hồ', '7_VS_7', 'hanoi_fb_linh_dam:g1', 1),
    ('hanoi_fb_linh_dam_7_2', 'hanoi_fb_linh_dam', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo quanh hồ', '7_VS_7', 'hanoi_fb_linh_dam:g2', 1),
    ('hanoi_fb_linh_dam_7_3', 'hanoi_fb_linh_dam', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo quanh hồ', '7_VS_7', 'hanoi_fb_linh_dam:g3', 1),
    ('hanoi_fb_linh_dam_7_4', 'hanoi_fb_linh_dam', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo quanh hồ', '7_VS_7', 'hanoi_fb_linh_dam:g4', 1),
    ('hanoi_fb_linh_dam_7_5', 'hanoi_fb_linh_dam', 'Sân 7 số 5', 'Sân 7 người số 5 · Cỏ nhân tạo quanh hồ', '7_VS_7', 'hanoi_fb_linh_dam:g5', 1),
    ('hanoi_fb_linh_dam_7_6', 'hanoi_fb_linh_dam', 'Sân 7 số 6', 'Sân 7 người số 6 · Cỏ nhân tạo quanh hồ', '7_VS_7', 'hanoi_fb_linh_dam:g6', 1),
    ('hanoi_fb_gamuda_7_1', 'hanoi_fb_gamuda', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_gamuda:g1', 1),
    ('hanoi_fb_gamuda_7_2', 'hanoi_fb_gamuda', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_gamuda:g2', 1),
    ('hanoi_fb_gamuda_7_3', 'hanoi_fb_gamuda', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_gamuda:g3', 1),
    ('hanoi_fb_gamuda_7_4', 'hanoi_fb_gamuda', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_gamuda:g4', 1),
    ('hanoi_fb_phap_van_7_1', 'hanoi_fb_phap_van', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_phap_van:g1', 1),
    ('hanoi_fb_phap_van_7_2', 'hanoi_fb_phap_van', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_phap_van:g2', 1),
    ('hanoi_fb_phap_van_7_3', 'hanoi_fb_phap_van', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_phap_van:g3', 1),
    ('hanoi_fb_phap_van_7_4', 'hanoi_fb_phap_van', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_phap_van:g4', 1),
    ('hanoi_fb_hoang_liet_7_1', 'hanoi_fb_hoang_liet', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_hoang_liet:g1', 1),
    ('hanoi_fb_hoang_liet_7_2', 'hanoi_fb_hoang_liet', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_hoang_liet:g2', 1),
    ('hanoi_fb_hoang_liet_7_3', 'hanoi_fb_hoang_liet', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_hoang_liet:g3', 1),
    ('hanoi_fb_tan_trieu_7_1', 'hanoi_fb_tan_trieu', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_tan_trieu:g1', 1),
    ('hanoi_fb_tan_trieu_7_2', 'hanoi_fb_tan_trieu', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_tan_trieu:g2', 1),
    ('hanoi_fb_tan_trieu_7_3', 'hanoi_fb_tan_trieu', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_tan_trieu:g3', 1),
    ('hanoi_fb_tan_trieu_7_4', 'hanoi_fb_tan_trieu', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_tan_trieu:g4', 1),
    ('hanoi_fb_tan_trieu_7_5', 'hanoi_fb_tan_trieu', 'Sân 7 số 5', 'Sân 7 người số 5 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_tan_trieu:g5', 1),
    ('hanoi_fb_tan_trieu_7_6', 'hanoi_fb_tan_trieu', 'Sân 7 số 6', 'Sân 7 người số 6 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_tan_trieu:g6', 1),
    ('hanoi_fb_nguyen_xien_ha_dinh_7_1', 'hanoi_fb_nguyen_xien_ha_dinh', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_nguyen_xien_ha_dinh:g1', 1),
    ('hanoi_fb_nguyen_xien_ha_dinh_7_2', 'hanoi_fb_nguyen_xien_ha_dinh', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_nguyen_xien_ha_dinh:g2', 1),
    ('hanoi_fb_nguyen_xien_ha_dinh_7_3', 'hanoi_fb_nguyen_xien_ha_dinh', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_nguyen_xien_ha_dinh:g3', 1),
    ('hanoi_fb_nguyen_xien_ha_dinh_7_4', 'hanoi_fb_nguyen_xien_ha_dinh', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_nguyen_xien_ha_dinh:g4', 1),
    ('hanoi_fb_kim_giang_7_1', 'hanoi_fb_kim_giang', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_kim_giang:g1', 1),
    ('hanoi_fb_kim_giang_7_2', 'hanoi_fb_kim_giang', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_kim_giang:g2', 1),
    ('hanoi_fb_kim_giang_7_3', 'hanoi_fb_kim_giang', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_kim_giang:g3', 1),
    ('hanoi_fb_khuat_duy_tien_7_1', 'hanoi_fb_khuat_duy_tien', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_khuat_duy_tien:g1', 1),
    ('hanoi_fb_khuat_duy_tien_7_2', 'hanoi_fb_khuat_duy_tien', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_khuat_duy_tien:g2', 1),
    ('hanoi_fb_khuat_duy_tien_7_3', 'hanoi_fb_khuat_duy_tien', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_khuat_duy_tien:g3', 1),
    ('hanoi_fb_khuat_duy_tien_7_4', 'hanoi_fb_khuat_duy_tien', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_khuat_duy_tien:g4', 1),
    ('hanoi_fb_nguyen_tuan_7_1', 'hanoi_fb_nguyen_tuan', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_nguyen_tuan:g1', 1),
    ('hanoi_fb_nguyen_tuan_7_2', 'hanoi_fb_nguyen_tuan', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_nguyen_tuan:g2', 1),
    ('hanoi_fb_nguyen_tuan_7_3', 'hanoi_fb_nguyen_tuan', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_nguyen_tuan:g3', 1),
    ('hanoi_fb_mic_nguyen_trai_7_1', 'hanoi_fb_mic_nguyen_trai', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_mic_nguyen_trai:g1', 1),
    ('hanoi_fb_mic_nguyen_trai_7_2', 'hanoi_fb_mic_nguyen_trai', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_mic_nguyen_trai:g2', 1),
    ('hanoi_fb_mic_nguyen_trai_7_3', 'hanoi_fb_mic_nguyen_trai', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_mic_nguyen_trai:g3', 1),
    ('hanoi_fb_mic_nguyen_trai_7_4', 'hanoi_fb_mic_nguyen_trai', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_mic_nguyen_trai:g4', 1),
    ('hanoi_fb_mic_nguyen_trai_7_5', 'hanoi_fb_mic_nguyen_trai', 'Sân 7 số 5', 'Sân 7 người số 5 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_mic_nguyen_trai:g5', 1),
    ('hanoi_fb_pham_hung_keangnam_7_1', 'hanoi_fb_pham_hung_keangnam', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_pham_hung_keangnam:g1', 1),
    ('hanoi_fb_pham_hung_keangnam_7_2', 'hanoi_fb_pham_hung_keangnam', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_pham_hung_keangnam:g2', 1),
    ('hanoi_fb_pham_hung_keangnam_7_3', 'hanoi_fb_pham_hung_keangnam', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_pham_hung_keangnam:g3', 1),
    ('hanoi_fb_pham_hung_keangnam_7_4', 'hanoi_fb_pham_hung_keangnam', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_pham_hung_keangnam:g4', 1),
    ('hanoi_fb_cau_giay_yen_hoa_fpt_7_1', 'hanoi_fb_cau_giay_yen_hoa_fpt', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_cau_giay_yen_hoa_fpt:g1', 1),
    ('hanoi_fb_cau_giay_yen_hoa_fpt_7_2', 'hanoi_fb_cau_giay_yen_hoa_fpt', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_cau_giay_yen_hoa_fpt:g2', 1),
    ('hanoi_fb_cau_giay_yen_hoa_fpt_7_3', 'hanoi_fb_cau_giay_yen_hoa_fpt', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_cau_giay_yen_hoa_fpt:g3', 1),
    ('hanoi_fb_cau_giay_yen_hoa_fpt_7_4', 'hanoi_fb_cau_giay_yen_hoa_fpt', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_cau_giay_yen_hoa_fpt:g4', 1),
    ('hanoi_fb_my_dinh_le_quang_dao_7_1', 'hanoi_fb_my_dinh_le_quang_dao', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo sát sân vận động Mỹ Đình', '7_VS_7', 'hanoi_fb_my_dinh_le_quang_dao:g1', 1),
    ('hanoi_fb_my_dinh_le_quang_dao_7_2', 'hanoi_fb_my_dinh_le_quang_dao', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo sát sân vận động Mỹ Đình', '7_VS_7', 'hanoi_fb_my_dinh_le_quang_dao:g2', 1),
    ('hanoi_fb_my_dinh_le_quang_dao_7_3', 'hanoi_fb_my_dinh_le_quang_dao', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo sát sân vận động Mỹ Đình', '7_VS_7', 'hanoi_fb_my_dinh_le_quang_dao:g3', 1),
    ('hanoi_fb_my_dinh_le_quang_dao_7_4', 'hanoi_fb_my_dinh_le_quang_dao', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo sát sân vận động Mỹ Đình', '7_VS_7', 'hanoi_fb_my_dinh_le_quang_dao:g4', 1),
    ('hanoi_fb_my_dinh_le_quang_dao_7_5', 'hanoi_fb_my_dinh_le_quang_dao', 'Sân 7 số 5', 'Sân 7 người số 5 · Cỏ nhân tạo sát sân vận động Mỹ Đình', '7_VS_7', 'hanoi_fb_my_dinh_le_quang_dao:g5', 1),
    ('hanoi_fb_my_dinh_le_quang_dao_7_6', 'hanoi_fb_my_dinh_le_quang_dao', 'Sân 7 số 6', 'Sân 7 người số 6 · Cỏ nhân tạo sát sân vận động Mỹ Đình', '7_VS_7', 'hanoi_fb_my_dinh_le_quang_dao:g6', 1),
    ('hanoi_fb_my_dinh_le_quang_dao_11', 'hanoi_fb_my_dinh_le_quang_dao', 'Sân 11', 'Sân 11 người ghép · cấu hình thử nghiệm', '11_VS_11', 'hanoi_fb_my_dinh_le_quang_dao:g1,hanoi_fb_my_dinh_le_quang_dao:g2,hanoi_fb_my_dinh_le_quang_dao:g3,hanoi_fb_my_dinh_le_quang_dao:g4,hanoi_fb_my_dinh_le_quang_dao:g5,hanoi_fb_my_dinh_le_quang_dao:g6', 1),
    ('hanoi_fb_my_dinh_chau_au_7_1', 'hanoi_fb_my_dinh_chau_au', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_my_dinh_chau_au:g1', 1),
    ('hanoi_fb_my_dinh_chau_au_7_2', 'hanoi_fb_my_dinh_chau_au', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_my_dinh_chau_au:g2', 1),
    ('hanoi_fb_my_dinh_chau_au_7_3', 'hanoi_fb_my_dinh_chau_au', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_my_dinh_chau_au:g3', 1),
    ('hanoi_fb_my_dinh_chau_au_7_4', 'hanoi_fb_my_dinh_chau_au', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_my_dinh_chau_au:g4', 1),
    ('hanoi_fb_my_dinh_chau_au_7_5', 'hanoi_fb_my_dinh_chau_au', 'Sân 7 số 5', 'Sân 7 người số 5 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_my_dinh_chau_au:g5', 1),
    ('hanoi_fb_me_tri_thuong_7_1', 'hanoi_fb_me_tri_thuong', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_me_tri_thuong:g1', 1),
    ('hanoi_fb_me_tri_thuong_7_2', 'hanoi_fb_me_tri_thuong', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_me_tri_thuong:g2', 1),
    ('hanoi_fb_me_tri_thuong_7_3', 'hanoi_fb_me_tri_thuong', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_me_tri_thuong:g3', 1),
    ('hanoi_fb_me_tri_thuong_7_4', 'hanoi_fb_me_tri_thuong', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_me_tri_thuong:g4', 1),
    ('hanoi_fb_dong_do_trung_van_7_1', 'hanoi_fb_dong_do_trung_van', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dong_do_trung_van:g1', 1),
    ('hanoi_fb_dong_do_trung_van_7_2', 'hanoi_fb_dong_do_trung_van', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dong_do_trung_van:g2', 1),
    ('hanoi_fb_dong_do_trung_van_7_3', 'hanoi_fb_dong_do_trung_van', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dong_do_trung_van:g3', 1),
    ('hanoi_fb_dong_do_trung_van_7_4', 'hanoi_fb_dong_do_trung_van', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dong_do_trung_van:g4', 1),
    ('hanoi_fb_dong_do_trung_van_7_5', 'hanoi_fb_dong_do_trung_van', 'Sân 7 số 5', 'Sân 7 người số 5 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_dong_do_trung_van:g5', 1),
    ('hanoi_fb_flc_dai_mo_7_1', 'hanoi_fb_flc_dai_mo', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo khu đô thị', '7_VS_7', 'hanoi_fb_flc_dai_mo:g1', 1),
    ('hanoi_fb_flc_dai_mo_7_2', 'hanoi_fb_flc_dai_mo', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo khu đô thị', '7_VS_7', 'hanoi_fb_flc_dai_mo:g2', 1),
    ('hanoi_fb_flc_dai_mo_7_3', 'hanoi_fb_flc_dai_mo', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo khu đô thị', '7_VS_7', 'hanoi_fb_flc_dai_mo:g3', 1),
    ('hanoi_fb_flc_dai_mo_7_4', 'hanoi_fb_flc_dai_mo', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo khu đô thị', '7_VS_7', 'hanoi_fb_flc_dai_mo:g4', 1),
    ('hanoi_fb_huu_hung_dai_mo_7_1', 'hanoi_fb_huu_hung_dai_mo', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_huu_hung_dai_mo:g1', 1),
    ('hanoi_fb_huu_hung_dai_mo_7_2', 'hanoi_fb_huu_hung_dai_mo', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_huu_hung_dai_mo:g2', 1),
    ('hanoi_fb_huu_hung_dai_mo_7_3', 'hanoi_fb_huu_hung_dai_mo', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_huu_hung_dai_mo:g3', 1),
    ('hanoi_fb_ngoc_truc_dai_mo_7_1', 'hanoi_fb_ngoc_truc_dai_mo', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ngoc_truc_dai_mo:g1', 1),
    ('hanoi_fb_ngoc_truc_dai_mo_7_2', 'hanoi_fb_ngoc_truc_dai_mo', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ngoc_truc_dai_mo:g2', 1);

INSERT INTO es_bc_fields (id, court_id, field_label, field_detail, field_type, resource_keys, is_active) VALUES
    ('hanoi_fb_ngoc_truc_dai_mo_7_3', 'hanoi_fb_ngoc_truc_dai_mo', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ngoc_truc_dai_mo:g3', 1),
    ('hanoi_fb_tay_mo_viglacera_7_1', 'hanoi_fb_tay_mo_viglacera', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_tay_mo_viglacera:g1', 1),
    ('hanoi_fb_tay_mo_viglacera_7_2', 'hanoi_fb_tay_mo_viglacera', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_tay_mo_viglacera:g2', 1),
    ('hanoi_fb_tay_mo_viglacera_7_3', 'hanoi_fb_tay_mo_viglacera', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_tay_mo_viglacera:g3', 1),
    ('hanoi_fb_tay_mo_viglacera_7_4', 'hanoi_fb_tay_mo_viglacera', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_tay_mo_viglacera:g4', 1),
    ('hanoi_fb_phuong_canh_7_1', 'hanoi_fb_phuong_canh', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_phuong_canh:g1', 1),
    ('hanoi_fb_phuong_canh_7_2', 'hanoi_fb_phuong_canh', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_phuong_canh:g2', 1),
    ('hanoi_fb_phuong_canh_7_3', 'hanoi_fb_phuong_canh', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_phuong_canh:g3', 1),
    ('hanoi_fb_co_nhue_pham_van_dong_7_1', 'hanoi_fb_co_nhue_pham_van_dong', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_co_nhue_pham_van_dong:g1', 1),
    ('hanoi_fb_co_nhue_pham_van_dong_7_2', 'hanoi_fb_co_nhue_pham_van_dong', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_co_nhue_pham_van_dong:g2', 1),
    ('hanoi_fb_co_nhue_pham_van_dong_7_3', 'hanoi_fb_co_nhue_pham_van_dong', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_co_nhue_pham_van_dong:g3', 1),
    ('hanoi_fb_co_nhue_pham_van_dong_7_4', 'hanoi_fb_co_nhue_pham_van_dong', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_co_nhue_pham_van_dong:g4', 1),
    ('hanoi_fb_xuan_dinh_7_1', 'hanoi_fb_xuan_dinh', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_xuan_dinh:g1', 1),
    ('hanoi_fb_xuan_dinh_7_2', 'hanoi_fb_xuan_dinh', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_xuan_dinh:g2', 1),
    ('hanoi_fb_xuan_dinh_7_3', 'hanoi_fb_xuan_dinh', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_xuan_dinh:g3', 1),
    ('hanoi_fb_xuan_dinh_7_4', 'hanoi_fb_xuan_dinh', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_xuan_dinh:g4', 1),
    ('hanoi_fb_dai_hoc_cong_nghiep_7_1', 'hanoi_fb_dai_hoc_cong_nghiep', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo trong khuôn viên ĐHCN', '7_VS_7', 'hanoi_fb_dai_hoc_cong_nghiep:g1', 1),
    ('hanoi_fb_dai_hoc_cong_nghiep_7_2', 'hanoi_fb_dai_hoc_cong_nghiep', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo trong khuôn viên ĐHCN', '7_VS_7', 'hanoi_fb_dai_hoc_cong_nghiep:g2', 1),
    ('hanoi_fb_dai_hoc_cong_nghiep_7_3', 'hanoi_fb_dai_hoc_cong_nghiep', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo trong khuôn viên ĐHCN', '7_VS_7', 'hanoi_fb_dai_hoc_cong_nghiep:g3', 1),
    ('hanoi_fb_dai_hoc_cong_nghiep_7_4', 'hanoi_fb_dai_hoc_cong_nghiep', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo trong khuôn viên ĐHCN', '7_VS_7', 'hanoi_fb_dai_hoc_cong_nghiep:g4', 1),
    ('hanoi_fb_phuc_dien_7_1', 'hanoi_fb_phuc_dien', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_phuc_dien:g1', 1),
    ('hanoi_fb_phuc_dien_7_2', 'hanoi_fb_phuc_dien', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_phuc_dien:g2', 1),
    ('hanoi_fb_phuc_dien_7_3', 'hanoi_fb_phuc_dien', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_phuc_dien:g3', 1),
    ('hanoi_fb_ha_dong_van_phuc_7_1', 'hanoi_fb_ha_dong_van_phuc', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ha_dong_van_phuc:g1', 1),
    ('hanoi_fb_ha_dong_van_phuc_7_2', 'hanoi_fb_ha_dong_van_phuc', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ha_dong_van_phuc:g2', 1),
    ('hanoi_fb_ha_dong_van_phuc_7_3', 'hanoi_fb_ha_dong_van_phuc', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ha_dong_van_phuc:g3', 1),
    ('hanoi_fb_ha_dong_van_phuc_7_4', 'hanoi_fb_ha_dong_van_phuc', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ha_dong_van_phuc:g4', 1),
    ('hanoi_fb_ha_dong_mo_lao_7_1', 'hanoi_fb_ha_dong_mo_lao', 'Sân 7 số 1', 'Sân 7 người số 1 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ha_dong_mo_lao:g1', 1),
    ('hanoi_fb_ha_dong_mo_lao_7_2', 'hanoi_fb_ha_dong_mo_lao', 'Sân 7 số 2', 'Sân 7 người số 2 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ha_dong_mo_lao:g2', 1),
    ('hanoi_fb_ha_dong_mo_lao_7_3', 'hanoi_fb_ha_dong_mo_lao', 'Sân 7 số 3', 'Sân 7 người số 3 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ha_dong_mo_lao:g3', 1),
    ('hanoi_fb_ha_dong_mo_lao_7_4', 'hanoi_fb_ha_dong_mo_lao', 'Sân 7 số 4', 'Sân 7 người số 4 · Cỏ nhân tạo', '7_VS_7', 'hanoi_fb_ha_dong_mo_lao:g4', 1),
    ('field_ab_fb_dt_1', 'alobo_fb_dinhthon_2', 'Sân 7A', 'Sân cỏ nhân tạo Đình Thôn 7 người A', '7_VS_7', 'alobo_fb_dt:res_1', 1),
    ('field_ab_fb_dt_2', 'alobo_fb_dinhthon_2', 'Sân 7B', 'Sân cỏ nhân tạo Đình Thôn 7 người B', '7_VS_7', 'alobo_fb_dt:res_2', 1),
    ('field_ab_fb_td_1', 'alobo_fb_thang_dung', 'Sân 7A', 'Sân cỏ nhân tạo Thành Dũng 7 người A', '7_VS_7', 'alobo_fb_td:res_1', 1),
    ('field_ab_fb_td_2', 'alobo_fb_thang_dung', 'Sân 7B', 'Sân cỏ nhân tạo Thành Dũng 7 người B', '7_VS_7', 'alobo_fb_td:res_2', 1),
    ('field_ab_fb_vp_1', 'alobo_fb_van_phu_x7', 'Sân 7A', 'Sân cỏ nhân tạo X7 Văn Phú 7 người A', '7_VS_7', 'alobo_fb_vp:res_1', 1),
    ('field_ab_fb_vp_2', 'alobo_fb_van_phu_x7', 'Sân 7B', 'Sân cỏ nhân tạo X7 Văn Phú 7 người B', '7_VS_7', 'alobo_fb_vp:res_2', 1),
    ('field_alobo_pb_1', 'alobo_sport_htl_pickleball_ham_tu_quan', 'Sân P1', 'Sân Pickleball tiêu chuẩn HTL 1', 'PICKLEBALL', 'alobo_pb:res_1', 1),
    ('field_alobo_pb_2', 'alobo_sport_htl_pickleball_ham_tu_quan', 'Sân P2', 'Sân Pickleball tiêu chuẩn HTL 2', 'PICKLEBALL', 'alobo_pb:res_2', 1),
    ('field_alobo_bm_1', 'alobo_sport_an_duong_badminton', 'Sân Cầu Lông 1', 'Sân thảm tiêu chuẩn BWF An Dương 1', 'BADMINTON', 'alobo_bm:res_1', 1),
    ('field_alobo_bm_2', 'alobo_sport_an_duong_badminton', 'Sân Cầu Lông 2', 'Sân thảm tiêu chuẩn BWF An Dương 2', 'BADMINTON', 'alobo_bm:res_2', 1),
    ('bc_0e7de73f6f10335c5ce0ebf22c35a040', 'hn_cl__trong_nha_thi_dau_truong_dai_hoc_su_pham', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl__trong_nha_thi_dau_truong_dai_hoc_su_pham:g1', 1),
    ('bc_2e585fb615c331a1a788e237bfaca4cb', 'hn_cl_san_nha_thi_dau_cau_giay', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_nha_thi_dau_cau_giay:g1', 1),
    ('bc_9e8021f94b4fecd25419bfb4f4ad11ec', 'hn_cl_san_cau_long_yen_hoa', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_yen_hoa:g1', 1),
    ('bc_5b3763060e44e8dfbc8fa593b88d2da0', 'hn_cl_san_cau_long_trong_truong_tieu_hoc_an_hoa', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_trong_truong_tieu_hoc_an_hoa:g1', 1),
    ('bc_e9d7889d8c5bacceae915aafe0e9544c', 'hn_cl_long_tai_truong_trung_hoc_co_so_trung_hoa', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_long_tai_truong_trung_hoc_co_so_trung_hoa:g1', 1),
    ('bc_4f50612d18835583dd79388c2f4aaf02', 'hn_cl_san_cau_long_truong_dang_phan_van_truong', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_truong_dang_phan_van_truong:g1', 1),
    ('bc_cfed4188ada0dc4947469508505c779e', 'hn_cl_an_trong_truong_trung_hoc_co_so_nghia_tan', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_an_trong_truong_trung_hoc_co_so_nghia_tan:g1', 1),
    ('bc_90615145198af7f8143578fded38cb69', 'hn_cl_san_cau_long_truong_thpt_ly_thai_to', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_truong_thpt_ly_thai_to:g1', 1),
    ('bc_88f266da2fe900e24bb6123d7a2739c2', 'hn_cl_rung_tam_the_duc_the_thao_quan_thanh_xuan', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_rung_tam_the_duc_the_thao_quan_thanh_xuan:g1', 1),
    ('bc_56a94a3614490c343f7992320c1327ad', 'hn_cl_san_cau_long_266_pho_vu_huu', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_266_pho_vu_huu:g1', 1),
    ('bc_4579410f6a7a237a088259c8b2bacd4d', 'hn_cl_long_doan_thanh_nien_truong_tcsp_mau_giao', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_long_doan_thanh_nien_truong_tcsp_mau_giao:g1', 1),
    ('bc_b57ad1e788b2f8f69b5a3736611e1c32', 'hn_cl_san_cau_long_trung_hoc_co_so_nhan_chinh', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_trung_hoc_co_so_nhan_chinh:g1', 1),
    ('bc_af9d9c46cbc4ef8d92be6c3f6446b111', 'hn_cl_san_cau_long_truong_thpt_khuong_dinh', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_truong_thpt_khuong_dinh:g1', 1),
    ('bc_145fae1f80bdb88960c85a039cc961d0', 'hn_cl_san_cau_long_duong_minh', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_duong_minh:g1', 1),
    ('bc_91946d9f060a8347c0439ad215a6a37b', 'hn_cl_san_cau_long_thcs_thanh_xuan_trung', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_thcs_thanh_xuan_trung:g1', 1),
    ('bc_67a02ddb9f179aba2dea3642ba8a34c4', 'hn_cl_san_cau_long_phuc_long', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_phuc_long:g1', 1),
    ('bc_e51bccd982746a6ed67d8bab491c9852', 'hn_cl_san_truong_thcs_viet_nam_angieri', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_truong_thcs_viet_nam_angieri:g1', 1),
    ('bc_05ce7a7c2e197c19949bb02d789314f2', 'hn_cl_san_cau_long_dai_hoc_cong_doan_victor_', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_dai_hoc_cong_doan_victor_:g1', 1),
    ('bc_ca91efd77bcf316c37318a60e3ddb339', 'hn_cl_san_cau_long_dai_hoc_thuy_loi', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_dai_hoc_thuy_loi:g1', 1),
    ('bc_1884aa2ff6038c1238bc44b1f649f79a', 'hn_cl_truong_thpt_quang_trung', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_truong_thpt_quang_trung:g1', 1),
    ('bc_79cc62be3e4816237f2dfa869e72d70a', 'hn_cl_san_cau_long_ban_co_yeu_chinh_phu', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_ban_co_yeu_chinh_phu:g1', 1),
    ('bc_12b33ab87192b946e8c4b8f5241c8d00', 'hn_cl_san_tieu_hoc_ly_thuong_kiet', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_tieu_hoc_ly_thuong_kiet:g1', 1),
    ('bc_e54451788872ec4d81bd3ff00782b9a9', 'hn_cl_san_cau_long_ngoai_thuong', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_ngoai_thuong:g1', 1),
    ('bc_ee15340d1f0ba6598a59b8369ffb261c', 'hn_cl_san_cau_long_hoang_cau', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_hoang_cau:g1', 1),
    ('bc_fb54f727978b1216ab73f538e31a0a48', 'hn_cl_trung_tam_the_thao_ba_dinh', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_trung_tam_the_thao_ba_dinh:g1', 1),
    ('bc_f53cf5897fb32cf02fac150eecef0673', 'hn_cl_trung_tam_day_cau_long_duc_thao_co_so_1', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_trung_tam_day_cau_long_duc_thao_co_so_1:g1', 1),
    ('bc_7937fc5e555fe43f068ef91c5e1a8f60', 'hn_cl_san_cau_long_354', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_354:g1', 1),
    ('bc_7e9e288998630173dedea58de47142e2', 'hn_cl_san_danh_cau_long_bao_tang_ho_chi_minh', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_danh_cau_long_bao_tang_ho_chi_minh:g1', 1),
    ('bc_3676ae89910c4cc48533edec1108711d', 'hn_cl_san_bop_pham_hong_thai', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_bop_pham_hong_thai:g1', 1),
    ('bc_fe7ee78ca4fa003cadf2266db6dad77e', 'hn_cl_san_cau_long_vt_sport', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_vt_sport:g1', 1),
    ('bc_c478b305ce1f328a9f11483c005752e0', 'hn_cl_san_cau_long_521_minh_khai', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_521_minh_khai:g1', 1),
    ('bc_52f75554052f1ebbbaddd82f57cfa24c', 'hn_cl_n_cau_long_truong_cao_dang_nghe_bach_khoa', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_n_cau_long_truong_cao_dang_nghe_bach_khoa:g1', 1),
    ('bc_145f7a18e62429aa3877ade48fa66281', 'hn_cl_san_cau_long_tien_dinh_sport', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_tien_dinh_sport:g1', 1),
    ('bc_fa88914f55207b1379aef8b8039512a2', 'hn_cl_san_ktx_dh_xay_dung', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_ktx_dh_xay_dung:g1', 1),
    ('bc_e0d2f889506adceaa375709ca13ccf93', 'hn_cl_san_cau_long_tieu_vuong_quoc', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_tieu_vuong_quoc:g1', 1),
    ('bc_154fa0f16075eaee1a0708063d33e5c3', 'hn_cl_san_cau_long_hung_hai_long_bien', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_hung_hai_long_bien:g1', 1),
    ('bc_a72a7fe885d56f7c9193de98fe85fe83', 'hn_cl_ong_truong_nang_khieu_tdtt_quan_long_bien', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_ong_truong_nang_khieu_tdtt_quan_long_bien:g1', 1),
    ('bc_2efdfe82b79d918357f88027a3f2cf86', 'hn_cl_san_cau_long_truong_tieu_hoc_ngoc_lam', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_truong_tieu_hoc_ngoc_lam:g1', 1),
    ('bc_dc3c2ced91e1ea747c146a3dda1c75ed', 'hn_cl_san_cau_long_an_an', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_an_an:g1', 1),
    ('bc_c65f7e0ca3a16d517d14741773377b85', 'hn_cl_san_cau_long_kdt_ao_sao', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_kdt_ao_sao:g1', 1),
    ('bc_fda12573dcae248f11e7d095084c4793', 'hn_cl_san_cau_long_thinh_liet', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_thinh_liet:g1', 1),
    ('bc_c48a22a65171786ac1087ae07da7a73a', 'hn_cl_san_cau_long_tien_dinh_sport_tan_mai', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_tien_dinh_sport_tan_mai:g1', 1),
    ('bc_346a3037b583c5a8ca2cff3ce2be8490', 'hn_cl_san_cau_long_a_c_32_dai_tu', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_a_c_32_dai_tu:g1', 1),
    ('bc_6372d61a09a66c237de1054ae7f11be0', 'hn_cl_clb_cau_long_hai_lam', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_clb_cau_long_hai_lam:g1', 1),
    ('bc_73c3f8da3cb03ccfcc6c26b598c226b1', 'hn_cl_san_cau_long_bang_b', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_bang_b:g1', 1),
    ('bc_02adc4c9b25e4367c7aa8836da4d37d6', 'hn_cl_san_cau_long_nha_thi_dau_the_thao_den_lu', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_nha_thi_dau_the_thao_den_lu:g1', 1),
    ('bc_31db94c5122472e3b1be31ab47cf442f', 'hn_cl_san_cau_long_to_9_dong_mai', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_to_9_dong_mai:g1', 1),
    ('bc_147f2fde326fc585bad41605a8b72821', 'hn_cl_san_cau_long_truong_tieu_hoc_le_quy_don', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_truong_tieu_hoc_le_quy_don:g1', 1),
    ('bc_bcf6b8fb680f2a2c93ff360e33c7af8c', 'hn_cl_san_cau_long_la_duong_sports', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_la_duong_sports:g1', 1),
    ('bc_128fa471d724f181c5ee64cbff67634f', 'hn_cl_san_cau_long_thang_linh', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_thang_linh:g1', 1),
    ('bc_cd1b79b67c80b837c1a0df9dec97034a', 'hn_cl_san_cau_long_hero_sport', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_hero_sport:g1', 1),
    ('bc_d996d14f838ad447dd03a1ae796a291a', 'hn_cl_san_cau_long_van_loc', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_van_loc:g1', 1),
    ('bc_4195fa0c4d7c7d9fc01d74a738a0f542', 'hn_cl__long_vhh_cao_dang_nghe_viet_nam_han_quoc', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl__long_vhh_cao_dang_nghe_viet_nam_han_quoc:g1', 1),
    ('bc_e78bbe024250009bb7ec1347fc5d3313', 'hn_cl_san_cau_long_an_huy_lai_xa', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'hn_cl_san_cau_long_an_huy_lai_xa:g1', 1),
    ('bc_9c6600316e7347119afaf4715640ab65', 'hn_pb_pickleball_cau_do', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pickleball_cau_do:g1', 1),
    ('bc_72e908242a36650066bbf9289edc228c', 'hn_pb_urban_pickleball_02', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_urban_pickleball_02:g1', 1),
    ('bc_72ff2f4e0ae8703fb9f930815103bf94', 'hn_pb_clb_pickleball_1982', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_clb_pickleball_1982:g1', 1),
    ('bc_6828698ac45861f78d4552d73fc31906', 'hn_pb_aloha_pickleball_club', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_aloha_pickleball_club:g1', 1),
    ('bc_17fbaa0411e5712e2389568928539608', 'hn_pb_hoang_chop_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_hoang_chop_pickleball:g1', 1),
    ('bc_7e8b3bd19daa40e67b0622f33a37b7a1', 'hn_pb_ocean_park_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_ocean_park_pickleball:g1', 1),
    ('bc_f9e460c0fe116a96abf353abbb088d77', 'hn_pb_moc_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_moc_pickleball:g1', 1),
    ('bc_7e000a3f8c7fdfe1f280171b22420350', 'hn_pb_maxping_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_maxping_pickleball:g1', 1),
    ('bc_2db5b1a123a830538a57cbf4542401f8', 'hn_pb_gvm_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_gvm_pickleball:g1', 1),
    ('bc_acf81b7454f32827724e68a2f1b9ceb9', 'hn_pb_pickleball_vu_loc', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pickleball_vu_loc:g1', 1),
    ('bc_c3967fa8d2b791c75f4272ccf7c05e1c', 'hn_pb_city_pickleball_chua_boc', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_city_pickleball_chua_boc:g1', 1),
    ('bc_6fe8cfdf10fe104ff4de50aef78b9e90', 'hn_pb_san_125_hoang_ngan', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_san_125_hoang_ngan:g1', 1),
    ('bc_62bc88f96590be0aad8f2a1b19fcbf63', 'hn_pb_pickleball_house', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pickleball_house:g1', 1),
    ('bc_8e14013f29395ce55cdc231fc3b997f8', 'hn_pb_pickleball_yen_phuc_ha_dong', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pickleball_yen_phuc_ha_dong:g1', 1),
    ('bc_87b627e9cd2fb2f04fe81aa5c0282c20', 'hn_pb_lu_doan_28_pkkq_xuan_phuong', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_lu_doan_28_pkkq_xuan_phuong:g1', 1),
    ('bc_24aeb766ccc0d6c0517ddee5cfa71bfc', 'hn_pb_pick_512_ngoc_hoi', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pick_512_ngoc_hoi:g1', 1),
    ('bc_cf5f1af5ebb065908ff092680067c817', 'hn_pb_game_on', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_game_on:g1', 1),
    ('bc_06d19ce49aa048bab337b0dafd4fd478', 'hn_pb_pickleball_giap_hai_san_bat_den_ca_ngay_', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pickleball_giap_hai_san_bat_den_ca_ngay_:g1', 1),
    ('bc_acbee99cbe4036c1f53596502f0a5ad4', 'hn_pb_pickleball_land', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pickleball_land:g1', 1),
    ('bc_e35bf9cc0b12f84492bf3c198773450d', 'hn_pb_vicem_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_vicem_pickleball:g1', 1),
    ('bc_5e7d6057199e7606a467fb70bfb8b329', 'hn_pb_taydo_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_taydo_pickleball:g1', 1),
    ('bc_98a91a8a340cf19dba00be875c852f99', 'hn_pb_san_pickleball_mai_che_ngoc_vu_6', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_san_pickleball_mai_che_ngoc_vu_6:g1', 1),
    ('bc_17d5092ef4971b8740991f8ab25e779a', 'hn_pb_coco_pickleball_club', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_coco_pickleball_club:g1', 1),
    ('bc_84b99e913d5cd9e0b239bac31c7c74d1', 'hn_pb_baca_pickleball_nguyen_chanh', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_baca_pickleball_nguyen_chanh:g1', 1),
    ('bc_d8160401778266327173431dcf1d52ee', 'hn_pb_pickleball_ho_thach_ban', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pickleball_ho_thach_ban:g1', 1),
    ('bc_0ee61afb938069794616852bb589bb54', 'hn_pb_san_pickleball_viethan_geleximco', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_san_pickleball_viethan_geleximco:g1', 1),
    ('bc_a13efe9ab00d695e60ecae86c3f69ede', 'hn_pb_abukhazit_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_abukhazit_pickleball:g1', 1),
    ('bc_279cab49f8a62ed70ff6e7b9bb44340c', 'hn_pb_pickle_pit_phap_van_thanh_tri', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pickle_pit_phap_van_thanh_tri:g1', 1),
    ('bc_33e8455bad49ba085130c0716de9a647', 'hn_pb_ringo_club', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_ringo_club:g1', 1),
    ('bc_b22b06abda0e2fcc66e23c8d3f0697a6', 'hn_pb_xoan_pickleball_kcn_ninh_hiep', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_xoan_pickleball_kcn_ninh_hiep:g1', 1);

INSERT INTO es_bc_fields (id, court_id, field_label, field_detail, field_type, resource_keys, is_active) VALUES
    ('bc_bbaeede2cd52390f7bd4a1e3887c1b23', 'hn_pb_clb_pickleball_viet_hung', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_clb_pickleball_viet_hung:g1', 1),
    ('bc_05207628a8874f54dac4e608bea88c38', 'hn_pb_pickleball_x20', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pickleball_x20:g1', 1),
    ('bc_f25e66442ba336b444c9298de4a315d1', 'hn_pb_san_pickleball_minh_duc_so_1_tran_thu_do', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_san_pickleball_minh_duc_so_1_tran_thu_do:g1', 1),
    ('bc_7da9e166d5792976ecfe7f5f48385c9f', 'hn_pb_stamina_pickleball_18_tam_trinh', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_stamina_pickleball_18_tam_trinh:g1', 1),
    ('bc_e9871ad1b8edf47400dae4d076f5ad1e', 'hn_pb_pickleball_nam_dong', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pickleball_nam_dong:g1', 1),
    ('bc_388738bd1d088becaaff5abb713fe95a', 'hn_pb_namtrangpickleball_club', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_namtrangpickleball_club:g1', 1),
    ('bc_797d3e071e1227dfdee20b523823b32f', 'hn_pb_pickleball_tu_dinh_full_mai_che_', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pickleball_tu_dinh_full_mai_che_:g1', 1),
    ('bc_bc3bb0f35f603e217610a47ac5228ceb', 'hn_pb_hena_pickleball_huu_hung', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_hena_pickleball_huu_hung:g1', 1),
    ('bc_16feae107fe419973eccf890de233e72', 'hn_pb_ppa_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_ppa_pickleball:g1', 1),
    ('bc_449a633d20a3ed06abac5b00f5d74885', 'hn_pb_velosar_pickleball_pham_tu_thanh_tri', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_velosar_pickleball_pham_tu_thanh_tri:g1', 1),
    ('bc_11c1c56ab9c648009425382473152d82', 'hn_pb_pickleball_228_cau_coc', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pickleball_228_cau_coc:g1', 1),
    ('bc_e052ce4e6d9c33836c5e7ceec52a8dae', 'hn_pb_dumbo_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_dumbo_pickleball:g1', 1),
    ('bc_62bde6b6209986ad5246cf594df60503', 'hn_pb_lucky_pickleball_club', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_lucky_pickleball_club:g1', 1),
    ('bc_e3a8bf78d3a13ec90f7e463c81715555', 'hn_pb_pickleball_gamuda_sky', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pickleball_gamuda_sky:g1', 1),
    ('bc_e467398be3bd6a4a9dc02440847559d2', 'hn_pb_san_tap_luyen_trong_nha_pickleball_488_min', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_san_tap_luyen_trong_nha_pickleball_488_min:g1', 1),
    ('bc_a70c7b33a4468be429d18796be320d2e', 'hn_pb_city_pickleball_kham_thien', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_city_pickleball_kham_thien:g1', 1),
    ('bc_8fe1a09ee3d17fe45c02db208ddb2ee3', 'hn_pb_thanh_dat_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_thanh_dat_pickleball:g1', 1),
    ('bc_5040ea2a532171904c66bc125899267f', 'hn_pb_dink_den_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_dink_den_pickleball:g1', 1),
    ('bc_d342ea8269e01b14943767eb477e673c', 'hn_pb_789_pickleball_club', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_789_pickleball_club:g1', 1),
    ('bc_9a17d44734b77437e6d4228ef25e9ea8', 'hn_pb_pickleball_918_kim_giang', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pickleball_918_kim_giang:g1', 1),
    ('bc_a41f5963a75eddab5de829a786c7ed3b', 'hn_pb_star_club_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_star_club_pickleball:g1', 1),
    ('bc_3cbc4d8326f119e4f1b8a9817f1d619a', 'hn_pb_san_1986', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_san_1986:g1', 1),
    ('bc_a6e244b5f82c38632642bc1bffded8b6', 'hn_pb_top_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_top_pickleball:g1', 1),
    ('bc_2e170f26fd38a380c0189991a6e77da7', 'hn_pb_pickleball_hoang_mai_sau_lung_ubnd_quan_ho', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_pickleball_hoang_mai_sau_lung_ubnd_quan_ho:g1', 1),
    ('bc_69cb9cbaf1be8281f6e6e9da26d51fa6', 'hn_pb_3c_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'hn_pb_3c_pickleball:g1', 1),
    ('bc_fc62d80520fce21ac00cae9f79c7e6f6', 'hn_fb_san_bong_vien_rau_qua', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_vien_rau_qua:g1', 1),
    ('bc_ed21151e551b5eece9e16682905d58c9', 'hn_fb_san_bong_ngoc_lan', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_ngoc_lan:g1', 1),
    ('bc_50bb070e7c3e51e49fd4adc101431245', 'hn_fb_san_bong_tung_lam', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_tung_lam:g1', 1),
    ('bc_499ac44c612fdaba49d531867bfece05', 'hn_fb_san_bong_cong_dinh', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_cong_dinh:g1', 1),
    ('bc_00494ab27126190fa62c875cce337b85', 'hn_fb_san_bong_yen_vien', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_yen_vien:g1', 1),
    ('bc_a3b59b433b264e5cc56b7925d3f7cb1b', 'hn_fb_san_bong_da_nhan_tao_xuan_duc', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_da_nhan_tao_xuan_duc:g1', 1),
    ('bc_1932d6a8d0fcff7ccc976e6049f32e89', 'hn_fb_san_bong_hong_anh', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_hong_anh:g1', 1),
    ('bc_95415dc376eae5b9c9d328928d18dfb4', 'hn_fb_san_co_hoi_phu', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_co_hoi_phu:g1', 1),
    ('bc_6d5140e52bd3adb873eab0e60b23ba59', 'hn_fb_san_bong_nhan_tao_co_loa', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_nhan_tao_co_loa:g1', 1),
    ('bc_863dcfd8b5f3a3df6d25988fc7283dd0', 'hn_fb_san_bong_lan_tri', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_lan_tri:g1', 1),
    ('bc_8f336def001be734a9442b405773ec80', 'hn_fb_san_bong_da_phuc_loc', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_da_phuc_loc:g1', 1),
    ('bc_4e8c40de3397c5f4d2e1e703a4400f81', 'hn_fb_san_co_nhan_tao_ngai_cau', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_co_nhan_tao_ngai_cau:g1', 1),
    ('bc_6bb70e67e9c92ab64836e82957d02cc9', 'hn_fb_san_bong_an_trai', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_an_trai:g1', 1),
    ('bc_bfc806c8157707241e589de41cd5aa66', 'hn_fb_san_bong_phu_vinh', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_phu_vinh:g1', 1),
    ('bc_0fb088663b8b60f04bd8c65a6f5789af', 'hn_fb_san_bong_da_lai_xa', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_da_lai_xa:g1', 1),
    ('bc_ce613af8ed44caed02d1ccb8c8b2c5d4', 'hn_fb_san_van_dong_huyen_hoai_duc', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_van_dong_huyen_hoai_duc:g1', 1),
    ('bc_aa6870aa3f10064ea9dc90e2ca1d22f4', 'hn_fb_san_bong_ven_de_2', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_ven_de_2:g1', 1),
    ('bc_0ddb3bc65f2317a643c55c84bfd0624c', 'hn_fb_san_bong_dac_so', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_dac_so:g1', 1),
    ('bc_7b99a312ceec1724bc336ec2b1be0c49', 'hn_fb_san_bong_237_phu_vien', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_237_phu_vien:g1', 1),
    ('bc_acc7416684ee3552dd3faeb0c0db382d', 'hn_fb_san_bong_thanh_nien_thuong_thanh', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_thanh_nien_thuong_thanh:g1', 1),
    ('bc_d8a40bd5eea00f786e2c1fc87bf014d8', 'hn_fb_san_bong_garden_city', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_garden_city:g1', 1),
    ('bc_43531cbb005a76303f50dabc8dffaa3f', 'hn_fb_san_bong_ven_de_1', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_ven_de_1:g1', 1),
    ('bc_bf7cd0fd954841bfb3be16312e01a8fe', 'hn_fb_san_bong_gia_quat', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_gia_quat:g1', 1),
    ('bc_1501649ee19240c509ac9fffa35dcd19', 'hn_fb_san_bong_truong_phap_alexandre_yersin_ha_no', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_truong_phap_alexandre_yersin_ha_no:g1', 1),
    ('bc_ab6fcd4be66bce76bb2870cb1b27d545', 'hn_fb_san_bong_van_la', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_van_la:g1', 1),
    ('bc_c890b6ae6c6e755f00307c30a459eaa9', 'hn_fb_san_bong_an_hung', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_an_hung:g1', 1),
    ('bc_70475680fd6dbdbb97da89067e521dcb', 'hn_fb_san_bong_da_sy', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_da_sy:g1', 1),
    ('bc_51efd86e9b00529e7c63648ce0230053', 'hn_fb_san_bong_da_mau_luong', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_da_mau_luong:g1', 1),
    ('bc_ae65a4b0cb89c9a69bdd5f06649e8ca8', 'hn_fb_san_bong_bac_viet_3', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_san_bong_bac_viet_3:g1', 1),
    ('bc_7e0991a2b7b459941d199f54ad7a4fb4', 'hn_fb_fit_max_hud', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_fit_max_hud:g1', 1),
    ('bc_23d7b3edb80a5f03c42f3218b2e61098', 'hn_fb_mh_vinh_quynh', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_mh_vinh_quynh:g1', 1),
    ('bc_525a59026d7788e1fd3e2b7333dea883', 'hn_fb_dao_sen_2', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_dao_sen_2:g1', 1),
    ('bc_ca52dcd4f86cccda36db131aeb58c00e', 'hn_fb_hai_dang_to_huu', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_hai_dang_to_huu:g1', 1),
    ('bc_cf846c9bb933587daf8f9cb36aacaf10', 'hn_fb_phuc_thanh_me_tri', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_phuc_thanh_me_tri:g1', 1),
    ('bc_fb52fb80b04e1fd3383d0a65f855bfae', 'hn_fb_phuc_la', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_phuc_la:g1', 1),
    ('bc_6b6fb8708491c90656180525a56d8ae9', 'hn_fb_phu_dong_dong_do', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_phu_dong_dong_do:g1', 1),
    ('bc_069dbdaca934ac69d04eb37870c0bce2', 'hn_fb_mh_duyen_ha', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_mh_duyen_ha:g1', 1),
    ('bc_11e70d6a7d97a21e32958b4ab693d592', 'hn_fb_kien_cuong', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_kien_cuong:g1', 1),
    ('bc_a47c9ceed409b9dff1fd835192f1c8d3', 'hn_fb_b5_mai_dich', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_b5_mai_dich:g1', 1),
    ('bc_39f97c87f8948d7ca4a893ba53a08d20', 'hn_fb_nhat_minh_linh_dam', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_nhat_minh_linh_dam:g1', 1),
    ('bc_3c38e4b0fa60b1392229b02e9eac547b', 'hn_fb_dai_tu_trinh_dinh_cuu', 'Sân số 1', 'Mặt sân bóng đá thử nghiệm (Sân 1)', '5_VS_5', 'hn_fb_dai_tu_trinh_dinh_cuu:g1', 1),
    ('bc_d0e39f6c9d18b9d1c09157672a81f04d', 'alobo_sport_3t_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_3t_pickleball:g1', 1),
    ('bc_7c669cedd7b5932fb403395a7ce9a167', 'alobo_sport_canh_ho_badminton', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'alobo_sport_canh_ho_badminton:g1', 1),
    ('bc_e35ac14488cd919683e2e22e634e334d', 'alobo_sport_ninex_pickleball_club', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_ninex_pickleball_club:g1', 1),
    ('bc_af278879de7daf5ebfe0aa8339bb3711', 'alobo_sport_pickleba_vu_dai_kim', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_pickleba_vu_dai_kim:g1', 1),
    ('bc_f9647bae46c024d104c101b3850344ca', 'alobo_sport_luxury', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_luxury:g1', 1),
    ('bc_360dd9bda3a42ce452284324a999ecd9', 'alobo_sport_pickleball_345_khuong_trung', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_pickleball_345_khuong_trung:g1', 1),
    ('bc_9ac079209e887a31ce3c3438856a71d1', 'alobo_sport_pickleball_dam_hong_2', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_pickleball_dam_hong_2:g1', 1),
    ('bc_e095ea89fce8873f02fd0fd97bf8dfbf', 'alobo_sport_sixtyninetree_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_sixtyninetree_pickleball:g1', 1),
    ('bc_1c690d1ba00782bf3e650c11bca07bce', 'alobo_sport_hcci_stadium', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_hcci_stadium:g1', 1),
    ('bc_081664802be30c07df3398641cc389f1', 'alobo_gia_thuy_pick', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_gia_thuy_pick:g1', 1),
    ('bc_321322c4a01c1d1661d8cc200ae7da49', 'alobo_sport_forheads_pickleball_club', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_forheads_pickleball_club:g1', 1),
    ('bc_58908a2dc092531bf0aa7588868b2186', 'alobo_sport_pickleball_yen_hoa', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_pickleball_yen_hoa:g1', 1),
    ('bc_2c3ef4bb4571e39c5b93c53191dbb1fc', 'alobo_sport_tttt_z133_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_tttt_z133_pickleball:g1', 1),
    ('bc_d816928940f471965c846a886381cac3', 'alobo_sport_pick_vinh_hoang', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_pick_vinh_hoang:g1', 1),
    ('bc_aeee80c2870569b3ec30dd9f67927752', 'alobo_sport_ton_that_thuyet_badminton', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'alobo_sport_ton_that_thuyet_badminton:g1', 1),
    ('bc_07749e921834d25c30a82eef6c4358f2', 'alobo_sport_pick360_dai_tu', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_pick360_dai_tu:g1', 1),
    ('bc_8b620781fdedf531f6691333f75c8d74', 'alobo_sport_vnpickleball_khanh_duy', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_vnpickleball_khanh_duy:g1', 1),
    ('bc_6350690504993f04ad7ad58d1185d8e7', 'alobo_sport_swin_214_nguyen_xien_badminton', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'alobo_sport_swin_214_nguyen_xien_badminton:g1', 1),
    ('bc_81a43d10351ea6218d33d4519ca4ef4f', 'alobo_sport_hippi_club_badminton', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'alobo_sport_hippi_club_badminton:g1', 1),
    ('bc_8de53d8b2e1684bd06deb39996b025cc', 'alobo_sport_pickleball_kings_club', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_pickleball_kings_club:g1', 1),
    ('bc_a04becbf60d055d831e055222931d221', 'alobo_sport_le_nguyen_cn3', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'alobo_sport_le_nguyen_cn3:g1', 1),
    ('bc_8ac2a3810093378d4a1d5d58334119cf', 'alobo_sport_sky_pickle_club', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_sky_pickle_club:g1', 1),
    ('bc_f7855049f0cb6ab00f4d333faf7a8d22', 'alobo_sport_songxanh_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_songxanh_pickleball:g1', 1),
    ('bc_e0b835e3f4d0c62e6ad7a7d859e39edc', 'alobo_sport_pickleball_cong_vien_bac_linh_dam_nhat', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_pickleball_cong_vien_bac_linh_dam_nhat:g1', 1),
    ('bc_aa3e452964db3ecb0628cebb8e3d4b73', 'alobo_sport_pickleball_182_dinhthon_cum3', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_pickleball_182_dinhthon_cum3:g1', 1),
    ('bc_9741f5d7c802ebaa55b709fabff59759', 'alobo_sport_pickleball_182_dinhthon_cum4', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_pickleball_182_dinhthon_cum4:g1', 1),
    ('bc_ac9ccfed23e036e3750a51d64f230cc8', 'alobo_sport_clb_pickleball_189_pham_tu', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_clb_pickleball_189_pham_tu:g1', 1),
    ('bc_2131bbe506bc614302209f938d053e9a', 'alobo_sport_tay_ho_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_tay_ho_pickleball:g1', 1),
    ('bc_a5e20e19fbdf6f3412853e05c17c6359', 'alobo_sport_win_pickleball_club', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_win_pickleball_club:g1', 1),
    ('bc_5d9a3765c8708069464df6304008cf6f', 'alobo_sport_the_pickleball_lounge_2', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_the_pickleball_lounge_2:g1', 1),
    ('bc_79dee273c7cf82881848b6318dbcbde7', 'alobo_sport_the_pickleball_lounge', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_the_pickleball_lounge:g1', 1),
    ('bc_86508d7ba461cf563801d5e3cec0d051', 'alobo_sport_linh_dong_pickleball_cn2', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_linh_dong_pickleball_cn2:g1', 1),
    ('bc_34e74df1e59f3c994b1033299c95a7a8', 'alobo_sport_tuktuk_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_tuktuk_pickleball:g1', 1),
    ('bc_5ca94d6873f94d9c7ce5d1ef11d1cea8', 'alobo_sport_aiko_pickleball_phu_do', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_aiko_pickleball_phu_do:g1', 1),
    ('bc_d20b5e2dd86c4403a9978c13f983d67c', 'alobo_sport_drop_shots', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_drop_shots:g1', 1),
    ('bc_3d8cce7128764598255b0de88283ae99', 'alobo_sport_nfs_arena_dong_ngac', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_nfs_arena_dong_ngac:g1', 1),
    ('bc_11730e12c0a5cad21b732fa4f3603379', 'alobo_sport_pickleball_ha_dong_cn1', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'alobo_sport_pickleball_ha_dong_cn1:g1', 1),
    ('bc_69de1c2b6845f1a0827f87788eb808c6', 'alobo_sport_vnpickleball_truong_ban_mai__6a21d0300', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_vnpickleball_truong_ban_mai__6a21d0300:g1', 1),
    ('bc_6e91312dd4672d980ca136b78bbad0b7', 'alobo_sport_nam_hai_phong_cn_2', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'alobo_sport_nam_hai_phong_cn_2:g1', 1),
    ('bc_14045c38f989b595b93c5ce610493407', 'alobo_sport_lotus_pickleball_gia_lam', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_lotus_pickleball_gia_lam:g1', 1),
    ('bc_e93e61d27189ae7fdb334559f78ad64f', 'alobo_sport_trang_trang_arena_pickleball_club', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_trang_trang_arena_pickleball_club:g1', 1),
    ('bc_0b2a38fdc48ceb4a32a820bc756458e3', 'alobo_sport_tm_coma5_sport_badminton', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'alobo_sport_tm_coma5_sport_badminton:g1', 1),
    ('bc_ad1d7a7ba72a555fd08d761f88152564', 'alobo_sport_nam_hai_phong_cn_1', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'alobo_sport_nam_hai_phong_cn_1:g1', 1),
    ('bc_449b6d62f746269e2bf76d2a18fd70e3', 'alobo_sport_dinh_le_hoc_vien_nong_nghiep_viet_nam', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'alobo_sport_dinh_le_hoc_vien_nong_nghiep_viet_nam:g1', 1),
    ('bc_37eaad8bbc08c97a4b4aefaed2973ae8', 'alobo_tam_luu_sports', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'alobo_tam_luu_sports:g1', 1),
    ('bc_d9f6280378848e490abcd21a7d91e960', 'alobo_sport_khu_the_thao_van_phu_san_pic_a45c47276', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_khu_the_thao_van_phu_san_pic_a45c47276:g1', 1),
    ('bc_200bd560d9e6ccf45a7a71637e8ead3c', 'alobo_pickleball_pho_mieu', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_pickleball_pho_mieu:g1', 1),
    ('bc_e33e7ce65310da3c2f37dc42b3e1dbe7', 'alobo_sport_pickleball_ha_dong_cn2', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'alobo_sport_pickleball_ha_dong_cn2:g1', 1),
    ('bc_ddf533bfd078b64bdc2e74e2c0a376bb', 'alobo_sport_pickleball_la_khe', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_pickleball_la_khe:g1', 1),
    ('bc_70ff51048e4ed779cbf17adcdb2db423', 'alobo_sport_aba_fit_max_hud', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_aba_fit_max_hud:g1', 1),
    ('bc_d6daba17f67c7d4c201138510b68f768', 'alobo_sport_pickleball_vietgangz', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_pickleball_vietgangz:g1', 1),
    ('bc_00fbe0b9a33715c3e64d51df024bafbe', 'alobo_sport_pickball_khanh_hoi', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_pickball_khanh_hoi:g1', 1),
    ('bc_68b73168ecdb7c3417bc3f5361404c80', 'alobo_sport_clb_cau_long_44_bala', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'alobo_sport_clb_cau_long_44_bala:g1', 1),
    ('bc_18a945c755ff3933e393fed03591c1a4', 'alobo_sport_an_khanh_batminton', 'Sân số 1', 'Thảm cầu lông thử nghiệm (Sân 1)', 'BADMINTON', 'alobo_sport_an_khanh_batminton:g1', 1),
    ('bc_b322b7fae64d6cabc00966133ae14589', 'alobo_sport_cm_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_cm_pickleball:g1', 1),
    ('bc_06cdde5a49994cb0d63272c25a041565', 'alobo_sport_urban_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_urban_pickleball:g1', 1),
    ('bc_5417259454dca59d1f4cd0f974e71689', 'alobo_sport_puzolan_pickleball', 'Sân P1', 'Mặt sân Pickleball thử nghiệm (Sân 1)', 'PICKLEBALL', 'alobo_sport_puzolan_pickleball:g1', 1);

INSERT INTO es_bc_resources (id, court_id, name, description) VALUES
    ('hanoi_fb_hoang_cau:g1', 'hanoi_fb_hoang_cau', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_cau:g2', 'hanoi_fb_hoang_cau', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_cau:g3', 'hanoi_fb_hoang_cau', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_cau:g4', 'hanoi_fb_hoang_cau', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thuy_loi:g1', 'hanoi_fb_thuy_loi', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thuy_loi:g2', 'hanoi_fb_thuy_loi', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thuy_loi:g3', 'hanoi_fb_thuy_loi', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thuy_loi:g4', 'hanoi_fb_thuy_loi', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_y_ha_noi:g1', 'hanoi_fb_y_ha_noi', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_y_ha_noi:g2', 'hanoi_fb_y_ha_noi', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_y_ha_noi:g3', 'hanoi_fb_y_ha_noi', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_y_ha_noi:g4', 'hanoi_fb_y_ha_noi', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_cong_doan:g1', 'hanoi_fb_cong_doan', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_cong_doan:g2', 'hanoi_fb_cong_doan', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phuc_xa:g1', 'hanoi_fb_phuc_xa', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phuc_xa:g2', 'hanoi_fb_phuc_xa', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phuc_xa:g3', 'hanoi_fb_phuc_xa', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_bach_khoa:g1', 'hanoi_fb_bach_khoa', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_bach_khoa:g2', 'hanoi_fb_bach_khoa', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_bach_khoa:g3', 'hanoi_fb_bach_khoa', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_bach_khoa:g4', 'hanoi_fb_bach_khoa', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_bach_khoa:g5', 'hanoi_fb_bach_khoa', 'Mặt sân 5', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_bach_khoa:g6', 'hanoi_fb_bach_khoa', 'Mặt sân 6', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_kinh_te_quoc_dan:g1', 'hanoi_fb_kinh_te_quoc_dan', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_kinh_te_quoc_dan:g2', 'hanoi_fb_kinh_te_quoc_dan', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_kinh_te_quoc_dan:g3', 'hanoi_fb_kinh_te_quoc_dan', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_vo_thi_sau:g1', 'hanoi_fb_vo_thi_sau', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_vo_thi_sau:g2', 'hanoi_fb_vo_thi_sau', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_vo_thi_sau:g3', 'hanoi_fb_vo_thi_sau', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_vo_thi_sau:g4', 'hanoi_fb_vo_thi_sau', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nguyen_khoai:g1', 'hanoi_fb_nguyen_khoai', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nguyen_khoai:g2', 'hanoi_fb_nguyen_khoai', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nguyen_khoai:g3', 'hanoi_fb_nguyen_khoai', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ha_noi_water_khu_lien_hop:g1', 'hanoi_fb_ha_noi_water_khu_lien_hop', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ha_noi_water_khu_lien_hop:g2', 'hanoi_fb_ha_noi_water_khu_lien_hop', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dong_da_dang_tien_dong:g1', 'hanoi_fb_dong_da_dang_tien_dong', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dong_da_dang_tien_dong:g2', 'hanoi_fb_dong_da_dang_tien_dong', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dong_da_dang_tien_dong:g3', 'hanoi_fb_dong_da_dang_tien_dong', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dong_da_hao_nam:g1', 'hanoi_fb_dong_da_hao_nam', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dong_da_hao_nam:g2', 'hanoi_fb_dong_da_hao_nam', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dong_da_hao_nam_cat_linh:g1', 'hanoi_fb_dong_da_hao_nam_cat_linh', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dong_da_hao_nam_cat_linh:g2', 'hanoi_fb_dong_da_hao_nam_cat_linh', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ba_dinh_doi_can:g1', 'hanoi_fb_ba_dinh_doi_can', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ba_dinh_doi_can:g2', 'hanoi_fb_ba_dinh_doi_can', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dong_da_chua_boc:g1', 'hanoi_fb_dong_da_chua_boc', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dong_da_chua_boc:g2', 'hanoi_fb_dong_da_chua_boc', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dong_da_chua_boc:g3', 'hanoi_fb_dong_da_chua_boc', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phong_khong_khong_quan:g1', 'hanoi_fb_phong_khong_khong_quan', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phong_khong_khong_quan:g2', 'hanoi_fb_phong_khong_khong_quan', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phong_khong_khong_quan:g3', 'hanoi_fb_phong_khong_khong_quan', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phong_khong_khong_quan:g4', 'hanoi_fb_phong_khong_khong_quan', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phong_khong_khong_quan:g5', 'hanoi_fb_phong_khong_khong_quan', 'Mặt sân 5', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phong_khong_khong_quan:g6', 'hanoi_fb_phong_khong_khong_quan', 'Mặt sân 6', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phong_khong_khong_quan:g7', 'hanoi_fb_phong_khong_khong_quan', 'Mặt sân 7', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_khuong_dinh:g1', 'hanoi_fb_khuong_dinh', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_khuong_dinh:g2', 'hanoi_fb_khuong_dinh', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_khuong_dinh:g3', 'hanoi_fb_khuong_dinh', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_khuong_dinh:g4', 'hanoi_fb_khuong_dinh', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thuong_dinh:g1', 'hanoi_fb_thuong_dinh', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thuong_dinh:g2', 'hanoi_fb_thuong_dinh', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thuong_dinh:g3', 'hanoi_fb_thuong_dinh', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ha_dinh:g1', 'hanoi_fb_ha_dinh', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ha_dinh:g2', 'hanoi_fb_ha_dinh', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ha_dinh:g3', 'hanoi_fb_ha_dinh', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ha_dinh:g4', 'hanoi_fb_ha_dinh', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_quan_he_giao_thong:g1', 'hanoi_fb_quan_he_giao_thong', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_quan_he_giao_thong:g2', 'hanoi_fb_quan_he_giao_thong', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_quan_he_giao_thong:g3', 'hanoi_fb_quan_he_giao_thong', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_chua_lang:g1', 'hanoi_fb_chua_lang', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_chua_lang:g2', 'hanoi_fb_chua_lang', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_su_pham:g1', 'hanoi_fb_su_pham', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_su_pham:g2', 'hanoi_fb_su_pham', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_su_pham:g3', 'hanoi_fb_su_pham', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_su_pham:g4', 'hanoi_fb_su_pham', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_su_pham:g5', 'hanoi_fb_su_pham', 'Mặt sân 5', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_su_pham:g6', 'hanoi_fb_su_pham', 'Mặt sân 6', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nghia_do:g1', 'hanoi_fb_nghia_do', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nghia_do:g2', 'hanoi_fb_nghia_do', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nghia_do:g3', 'hanoi_fb_nghia_do', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_quan_ngua:g1', 'hanoi_fb_quan_ngua', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_quan_ngua:g2', 'hanoi_fb_quan_ngua', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_quan_ngua:g3', 'hanoi_fb_quan_ngua', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_quan_ngua:g4', 'hanoi_fb_quan_ngua', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nhat_tan_an_duong_vuong:g1', 'hanoi_fb_nhat_tan_an_duong_vuong', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nhat_tan_an_duong_vuong:g2', 'hanoi_fb_nhat_tan_an_duong_vuong', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nhat_tan_an_duong_vuong:g3', 'hanoi_fb_nhat_tan_an_duong_vuong', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nhat_tan_an_duong_vuong:g4', 'hanoi_fb_nhat_tan_an_duong_vuong', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_xuan_la:g1', 'hanoi_fb_xuan_la', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_xuan_la:g2', 'hanoi_fb_xuan_la', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_xuan_la:g3', 'hanoi_fb_xuan_la', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_xuan_la:g4', 'hanoi_fb_xuan_la', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_xuan_khuong_trung:g1', 'hanoi_fb_thanh_xuan_khuong_trung', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_xuan_khuong_trung:g2', 'hanoi_fb_thanh_xuan_khuong_trung', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_xuan_khuong_trung:g3', 'hanoi_fb_thanh_xuan_khuong_trung', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_xuan_khuong_trung:g4', 'hanoi_fb_thanh_xuan_khuong_trung', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_xuan_khuong_trung:g5', 'hanoi_fb_thanh_xuan_khuong_trung', 'Mặt sân 5', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_tay_ho_an_duong_nghi_tam:g1', 'hanoi_fb_tay_ho_an_duong_nghi_tam', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_tay_ho_an_duong_nghi_tam:g2', 'hanoi_fb_tay_ho_an_duong_nghi_tam', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_tay_ho_an_duong_nghi_tam:g3', 'hanoi_fb_tay_ho_an_duong_nghi_tam', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_mai_kim_luy_tan_mai:g1', 'hanoi_fb_hoang_mai_kim_luy_tan_mai', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_mai_kim_luy_tan_mai:g2', 'hanoi_fb_hoang_mai_kim_luy_tan_mai', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_mai_kim_luy_tan_mai:g3', 'hanoi_fb_hoang_mai_kim_luy_tan_mai', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_mai_kim_luy_tan_mai:g4', 'hanoi_fb_hoang_mai_kim_luy_tan_mai', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_mai_den_lu:g1', 'hanoi_fb_hoang_mai_den_lu', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_mai_den_lu:g2', 'hanoi_fb_hoang_mai_den_lu', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_mai_den_lu:g3', 'hanoi_fb_hoang_mai_den_lu', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_mai_den_lu:g4', 'hanoi_fb_hoang_mai_den_lu', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_mai_vinh_tuy_linh_nam:g1', 'hanoi_fb_hoang_mai_vinh_tuy_linh_nam', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_mai_vinh_tuy_linh_nam:g2', 'hanoi_fb_hoang_mai_vinh_tuy_linh_nam', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_mai_vinh_tuy_linh_nam:g3', 'hanoi_fb_hoang_mai_vinh_tuy_linh_nam', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hai_ba_trung_vinh_tuy_time_city:g1', 'hanoi_fb_hai_ba_trung_vinh_tuy_time_city', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hai_ba_trung_vinh_tuy_time_city:g2', 'hanoi_fb_hai_ba_trung_vinh_tuy_time_city', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hai_ba_trung_vinh_tuy_time_city:g3', 'hanoi_fb_hai_ba_trung_vinh_tuy_time_city', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hai_ba_trung_vinh_tuy_time_city:g4', 'hanoi_fb_hai_ba_trung_vinh_tuy_time_city', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ba_dinh_hoang_hoa_tham:g1', 'hanoi_fb_ba_dinh_hoang_hoa_tham', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ba_dinh_hoang_hoa_tham:g2', 'hanoi_fb_ba_dinh_hoang_hoa_tham', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ba_dinh_hoang_hoa_tham:g3', 'hanoi_fb_ba_dinh_hoang_hoa_tham', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_lam_green_park:g1', 'hanoi_fb_thanh_lam_green_park', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_lam_green_park:g2', 'hanoi_fb_thanh_lam_green_park', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_lam_green_park:g3', 'hanoi_fb_thanh_lam_green_park', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_lam_green_park:g4', 'hanoi_fb_thanh_lam_green_park', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_lam_green_park:g5', 'hanoi_fb_thanh_lam_green_park', 'Mặt sân 5', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_lam_green_park:g6', 'hanoi_fb_thanh_lam_green_park', 'Mặt sân 6', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_mai_dich:g1', 'hanoi_fb_mai_dich', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_mai_dich:g2', 'hanoi_fb_mai_dich', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport');

INSERT INTO es_bc_resources (id, court_id, name, description) VALUES
    ('hanoi_fb_mai_dich:g3', 'hanoi_fb_mai_dich', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_mai_dich:g4', 'hanoi_fb_mai_dich', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_trung_kinh_ha:g1', 'hanoi_fb_trung_kinh_ha', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_trung_kinh_ha:g2', 'hanoi_fb_trung_kinh_ha', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_trung_kinh_ha:g3', 'hanoi_fb_trung_kinh_ha', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_trung_kinh_ha:g4', 'hanoi_fb_trung_kinh_ha', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nguyen_chanh:g1', 'hanoi_fb_nguyen_chanh', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nguyen_chanh:g2', 'hanoi_fb_nguyen_chanh', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nguyen_chanh:g3', 'hanoi_fb_nguyen_chanh', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nguyen_chanh:g4', 'hanoi_fb_nguyen_chanh', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_yen_hoa_nam_trung_yen:g1', 'hanoi_fb_yen_hoa_nam_trung_yen', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_yen_hoa_nam_trung_yen:g2', 'hanoi_fb_yen_hoa_nam_trung_yen', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_yen_hoa_nam_trung_yen:g3', 'hanoi_fb_yen_hoa_nam_trung_yen', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_yen_hoa_nam_trung_yen:g4', 'hanoi_fb_yen_hoa_nam_trung_yen', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_yen_hoa_nam_trung_yen:g5', 'hanoi_fb_yen_hoa_nam_trung_yen', 'Mặt sân 5', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_duy_tan:g1', 'hanoi_fb_duy_tan', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_duy_tan:g2', 'hanoi_fb_duy_tan', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_duy_tan:g3', 'hanoi_fb_duy_tan', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_cuong_quoc:g1', 'hanoi_fb_cuong_quoc', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_cuong_quoc:g2', 'hanoi_fb_cuong_quoc', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_cuong_quoc:g3', 'hanoi_fb_cuong_quoc', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_cuong_quoc:g4', 'hanoi_fb_cuong_quoc', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_cuong_quoc:g5', 'hanoi_fb_cuong_quoc', 'Mặt sân 5', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_cuong_quoc:g6', 'hanoi_fb_cuong_quoc', 'Mặt sân 6', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_phat_hoang_mai:g1', 'hanoi_fb_thanh_phat_hoang_mai', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_phat_hoang_mai:g2', 'hanoi_fb_thanh_phat_hoang_mai', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_phat_hoang_mai:g3', 'hanoi_fb_thanh_phat_hoang_mai', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_phat_hoang_mai:g4', 'hanoi_fb_thanh_phat_hoang_mai', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_thanh_phat_hoang_mai:g5', 'hanoi_fb_thanh_phat_hoang_mai', 'Mặt sân 5', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_bo_cong_an_nguyen_xien:g1', 'hanoi_fb_bo_cong_an_nguyen_xien', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_bo_cong_an_nguyen_xien:g2', 'hanoi_fb_bo_cong_an_nguyen_xien', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_bo_cong_an_nguyen_xien:g3', 'hanoi_fb_bo_cong_an_nguyen_xien', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_bo_cong_an_nguyen_xien:g4', 'hanoi_fb_bo_cong_an_nguyen_xien', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_bo_cong_an_nguyen_xien:g5', 'hanoi_fb_bo_cong_an_nguyen_xien', 'Mặt sân 5', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_bo_cong_an_nguyen_xien:g6', 'hanoi_fb_bo_cong_an_nguyen_xien', 'Mặt sân 6', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dinh_cong:g1', 'hanoi_fb_dinh_cong', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dinh_cong:g2', 'hanoi_fb_dinh_cong', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dinh_cong:g3', 'hanoi_fb_dinh_cong', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dinh_cong:g4', 'hanoi_fb_dinh_cong', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_linh_dam:g1', 'hanoi_fb_linh_dam', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_linh_dam:g2', 'hanoi_fb_linh_dam', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_linh_dam:g3', 'hanoi_fb_linh_dam', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_linh_dam:g4', 'hanoi_fb_linh_dam', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_linh_dam:g5', 'hanoi_fb_linh_dam', 'Mặt sân 5', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_linh_dam:g6', 'hanoi_fb_linh_dam', 'Mặt sân 6', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_gamuda:g1', 'hanoi_fb_gamuda', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_gamuda:g2', 'hanoi_fb_gamuda', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_gamuda:g3', 'hanoi_fb_gamuda', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_gamuda:g4', 'hanoi_fb_gamuda', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phap_van:g1', 'hanoi_fb_phap_van', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phap_van:g2', 'hanoi_fb_phap_van', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phap_van:g3', 'hanoi_fb_phap_van', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phap_van:g4', 'hanoi_fb_phap_van', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_liet:g1', 'hanoi_fb_hoang_liet', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_liet:g2', 'hanoi_fb_hoang_liet', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_hoang_liet:g3', 'hanoi_fb_hoang_liet', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_tan_trieu:g1', 'hanoi_fb_tan_trieu', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_tan_trieu:g2', 'hanoi_fb_tan_trieu', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_tan_trieu:g3', 'hanoi_fb_tan_trieu', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_tan_trieu:g4', 'hanoi_fb_tan_trieu', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_tan_trieu:g5', 'hanoi_fb_tan_trieu', 'Mặt sân 5', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_tan_trieu:g6', 'hanoi_fb_tan_trieu', 'Mặt sân 6', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nguyen_xien_ha_dinh:g1', 'hanoi_fb_nguyen_xien_ha_dinh', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nguyen_xien_ha_dinh:g2', 'hanoi_fb_nguyen_xien_ha_dinh', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nguyen_xien_ha_dinh:g3', 'hanoi_fb_nguyen_xien_ha_dinh', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nguyen_xien_ha_dinh:g4', 'hanoi_fb_nguyen_xien_ha_dinh', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_kim_giang:g1', 'hanoi_fb_kim_giang', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_kim_giang:g2', 'hanoi_fb_kim_giang', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_kim_giang:g3', 'hanoi_fb_kim_giang', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_khuat_duy_tien:g1', 'hanoi_fb_khuat_duy_tien', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_khuat_duy_tien:g2', 'hanoi_fb_khuat_duy_tien', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_khuat_duy_tien:g3', 'hanoi_fb_khuat_duy_tien', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_khuat_duy_tien:g4', 'hanoi_fb_khuat_duy_tien', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nguyen_tuan:g1', 'hanoi_fb_nguyen_tuan', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nguyen_tuan:g2', 'hanoi_fb_nguyen_tuan', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_nguyen_tuan:g3', 'hanoi_fb_nguyen_tuan', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_mic_nguyen_trai:g1', 'hanoi_fb_mic_nguyen_trai', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_mic_nguyen_trai:g2', 'hanoi_fb_mic_nguyen_trai', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_mic_nguyen_trai:g3', 'hanoi_fb_mic_nguyen_trai', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_mic_nguyen_trai:g4', 'hanoi_fb_mic_nguyen_trai', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_mic_nguyen_trai:g5', 'hanoi_fb_mic_nguyen_trai', 'Mặt sân 5', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_pham_hung_keangnam:g1', 'hanoi_fb_pham_hung_keangnam', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_pham_hung_keangnam:g2', 'hanoi_fb_pham_hung_keangnam', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_pham_hung_keangnam:g3', 'hanoi_fb_pham_hung_keangnam', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_pham_hung_keangnam:g4', 'hanoi_fb_pham_hung_keangnam', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_cau_giay_yen_hoa_fpt:g1', 'hanoi_fb_cau_giay_yen_hoa_fpt', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_cau_giay_yen_hoa_fpt:g2', 'hanoi_fb_cau_giay_yen_hoa_fpt', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_cau_giay_yen_hoa_fpt:g3', 'hanoi_fb_cau_giay_yen_hoa_fpt', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_cau_giay_yen_hoa_fpt:g4', 'hanoi_fb_cau_giay_yen_hoa_fpt', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_my_dinh_le_quang_dao:g1', 'hanoi_fb_my_dinh_le_quang_dao', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_my_dinh_le_quang_dao:g2', 'hanoi_fb_my_dinh_le_quang_dao', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_my_dinh_le_quang_dao:g3', 'hanoi_fb_my_dinh_le_quang_dao', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_my_dinh_le_quang_dao:g4', 'hanoi_fb_my_dinh_le_quang_dao', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_my_dinh_le_quang_dao:g5', 'hanoi_fb_my_dinh_le_quang_dao', 'Mặt sân 5', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_my_dinh_le_quang_dao:g6', 'hanoi_fb_my_dinh_le_quang_dao', 'Mặt sân 6', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_my_dinh_chau_au:g1', 'hanoi_fb_my_dinh_chau_au', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_my_dinh_chau_au:g2', 'hanoi_fb_my_dinh_chau_au', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_my_dinh_chau_au:g3', 'hanoi_fb_my_dinh_chau_au', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_my_dinh_chau_au:g4', 'hanoi_fb_my_dinh_chau_au', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_my_dinh_chau_au:g5', 'hanoi_fb_my_dinh_chau_au', 'Mặt sân 5', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_me_tri_thuong:g1', 'hanoi_fb_me_tri_thuong', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_me_tri_thuong:g2', 'hanoi_fb_me_tri_thuong', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_me_tri_thuong:g3', 'hanoi_fb_me_tri_thuong', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_me_tri_thuong:g4', 'hanoi_fb_me_tri_thuong', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dong_do_trung_van:g1', 'hanoi_fb_dong_do_trung_van', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dong_do_trung_van:g2', 'hanoi_fb_dong_do_trung_van', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dong_do_trung_van:g3', 'hanoi_fb_dong_do_trung_van', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dong_do_trung_van:g4', 'hanoi_fb_dong_do_trung_van', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dong_do_trung_van:g5', 'hanoi_fb_dong_do_trung_van', 'Mặt sân 5', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_flc_dai_mo:g1', 'hanoi_fb_flc_dai_mo', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_flc_dai_mo:g2', 'hanoi_fb_flc_dai_mo', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_flc_dai_mo:g3', 'hanoi_fb_flc_dai_mo', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_flc_dai_mo:g4', 'hanoi_fb_flc_dai_mo', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_huu_hung_dai_mo:g1', 'hanoi_fb_huu_hung_dai_mo', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_huu_hung_dai_mo:g2', 'hanoi_fb_huu_hung_dai_mo', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_huu_hung_dai_mo:g3', 'hanoi_fb_huu_hung_dai_mo', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ngoc_truc_dai_mo:g1', 'hanoi_fb_ngoc_truc_dai_mo', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ngoc_truc_dai_mo:g2', 'hanoi_fb_ngoc_truc_dai_mo', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ngoc_truc_dai_mo:g3', 'hanoi_fb_ngoc_truc_dai_mo', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_tay_mo_viglacera:g1', 'hanoi_fb_tay_mo_viglacera', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_tay_mo_viglacera:g2', 'hanoi_fb_tay_mo_viglacera', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_tay_mo_viglacera:g3', 'hanoi_fb_tay_mo_viglacera', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_tay_mo_viglacera:g4', 'hanoi_fb_tay_mo_viglacera', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phuong_canh:g1', 'hanoi_fb_phuong_canh', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phuong_canh:g2', 'hanoi_fb_phuong_canh', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport');

INSERT INTO es_bc_resources (id, court_id, name, description) VALUES
    ('hanoi_fb_phuong_canh:g3', 'hanoi_fb_phuong_canh', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_co_nhue_pham_van_dong:g1', 'hanoi_fb_co_nhue_pham_van_dong', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_co_nhue_pham_van_dong:g2', 'hanoi_fb_co_nhue_pham_van_dong', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_co_nhue_pham_van_dong:g3', 'hanoi_fb_co_nhue_pham_van_dong', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_co_nhue_pham_van_dong:g4', 'hanoi_fb_co_nhue_pham_van_dong', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_xuan_dinh:g1', 'hanoi_fb_xuan_dinh', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_xuan_dinh:g2', 'hanoi_fb_xuan_dinh', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_xuan_dinh:g3', 'hanoi_fb_xuan_dinh', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_xuan_dinh:g4', 'hanoi_fb_xuan_dinh', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dai_hoc_cong_nghiep:g1', 'hanoi_fb_dai_hoc_cong_nghiep', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dai_hoc_cong_nghiep:g2', 'hanoi_fb_dai_hoc_cong_nghiep', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dai_hoc_cong_nghiep:g3', 'hanoi_fb_dai_hoc_cong_nghiep', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_dai_hoc_cong_nghiep:g4', 'hanoi_fb_dai_hoc_cong_nghiep', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phuc_dien:g1', 'hanoi_fb_phuc_dien', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phuc_dien:g2', 'hanoi_fb_phuc_dien', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_phuc_dien:g3', 'hanoi_fb_phuc_dien', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ha_dong_van_phuc:g1', 'hanoi_fb_ha_dong_van_phuc', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ha_dong_van_phuc:g2', 'hanoi_fb_ha_dong_van_phuc', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ha_dong_van_phuc:g3', 'hanoi_fb_ha_dong_van_phuc', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ha_dong_van_phuc:g4', 'hanoi_fb_ha_dong_van_phuc', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ha_dong_mo_lao:g1', 'hanoi_fb_ha_dong_mo_lao', 'Mặt sân 1', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ha_dong_mo_lao:g2', 'hanoi_fb_ha_dong_mo_lao', 'Mặt sân 2', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ha_dong_mo_lao:g3', 'hanoi_fb_ha_dong_mo_lao', 'Mặt sân 3', 'Cấu hình thử nghiệm EasySport'),
    ('hanoi_fb_ha_dong_mo_lao:g4', 'hanoi_fb_ha_dong_mo_lao', 'Mặt sân 4', 'Cấu hình thử nghiệm EasySport'),
    ('alobo_fb_dt:res_1', 'alobo_fb_dinhthon_2', 'Mặt cỏ sân 7A Đình Thôn', 'Tài nguyên vật lý sân 7A Đình Thôn'),
    ('alobo_fb_dt:res_2', 'alobo_fb_dinhthon_2', 'Mặt cỏ sân 7B Đình Thôn', 'Tài nguyên vật lý sân 7B Đình Thôn'),
    ('alobo_fb_td:res_1', 'alobo_fb_thang_dung', 'Mặt cỏ sân 7A Thành Dũng', 'Tài nguyên vật lý sân 7A Thành Dũng'),
    ('alobo_fb_td:res_2', 'alobo_fb_thang_dung', 'Mặt cỏ sân 7B Thành Dũng', 'Tài nguyên vật lý sân 7B Thành Dũng'),
    ('alobo_fb_vp:res_1', 'alobo_fb_van_phu_x7', 'Mặt cỏ sân 7A Văn Phú', 'Tài nguyên vật lý sân 7A Văn Phú'),
    ('alobo_fb_vp:res_2', 'alobo_fb_van_phu_x7', 'Mặt cỏ sân 7B Văn Phú', 'Tài nguyên vật lý sân 7B Văn Phú'),
    ('alobo_pb:res_1', 'alobo_sport_htl_pickleball_ham_tu_quan', 'Mặt sân Pickleball P1', 'Tài nguyên vật lý sân P1'),
    ('alobo_pb:res_2', 'alobo_sport_htl_pickleball_ham_tu_quan', 'Mặt sân Pickleball P2', 'Tài nguyên vật lý sân P2'),
    ('alobo_bm:res_1', 'alobo_sport_an_duong_badminton', 'Thảm cầu lông số 1', 'Tài nguyên vật lý thảm 1'),
    ('alobo_bm:res_2', 'alobo_sport_an_duong_badminton', 'Thảm cầu lông số 2', 'Tài nguyên vật lý thảm 2'),
    ('hn_cl__trong_nha_thi_dau_truong_dai_hoc_su_pham:g1', 'hn_cl__trong_nha_thi_dau_truong_dai_hoc_su_pham', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_nha_thi_dau_cau_giay:g1', 'hn_cl_san_nha_thi_dau_cau_giay', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_yen_hoa:g1', 'hn_cl_san_cau_long_yen_hoa', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_trong_truong_tieu_hoc_an_hoa:g1', 'hn_cl_san_cau_long_trong_truong_tieu_hoc_an_hoa', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_long_tai_truong_trung_hoc_co_so_trung_hoa:g1', 'hn_cl_long_tai_truong_trung_hoc_co_so_trung_hoa', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_truong_dang_phan_van_truong:g1', 'hn_cl_san_cau_long_truong_dang_phan_van_truong', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_an_trong_truong_trung_hoc_co_so_nghia_tan:g1', 'hn_cl_an_trong_truong_trung_hoc_co_so_nghia_tan', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_truong_thpt_ly_thai_to:g1', 'hn_cl_san_cau_long_truong_thpt_ly_thai_to', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_rung_tam_the_duc_the_thao_quan_thanh_xuan:g1', 'hn_cl_rung_tam_the_duc_the_thao_quan_thanh_xuan', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_266_pho_vu_huu:g1', 'hn_cl_san_cau_long_266_pho_vu_huu', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_long_doan_thanh_nien_truong_tcsp_mau_giao:g1', 'hn_cl_long_doan_thanh_nien_truong_tcsp_mau_giao', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_trung_hoc_co_so_nhan_chinh:g1', 'hn_cl_san_cau_long_trung_hoc_co_so_nhan_chinh', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_truong_thpt_khuong_dinh:g1', 'hn_cl_san_cau_long_truong_thpt_khuong_dinh', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_duong_minh:g1', 'hn_cl_san_cau_long_duong_minh', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_thcs_thanh_xuan_trung:g1', 'hn_cl_san_cau_long_thcs_thanh_xuan_trung', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_phuc_long:g1', 'hn_cl_san_cau_long_phuc_long', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_truong_thcs_viet_nam_angieri:g1', 'hn_cl_san_truong_thcs_viet_nam_angieri', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_dai_hoc_cong_doan_victor_:g1', 'hn_cl_san_cau_long_dai_hoc_cong_doan_victor_', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_dai_hoc_thuy_loi:g1', 'hn_cl_san_cau_long_dai_hoc_thuy_loi', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_truong_thpt_quang_trung:g1', 'hn_cl_truong_thpt_quang_trung', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_ban_co_yeu_chinh_phu:g1', 'hn_cl_san_cau_long_ban_co_yeu_chinh_phu', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_tieu_hoc_ly_thuong_kiet:g1', 'hn_cl_san_tieu_hoc_ly_thuong_kiet', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_ngoai_thuong:g1', 'hn_cl_san_cau_long_ngoai_thuong', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_hoang_cau:g1', 'hn_cl_san_cau_long_hoang_cau', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_trung_tam_the_thao_ba_dinh:g1', 'hn_cl_trung_tam_the_thao_ba_dinh', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_trung_tam_day_cau_long_duc_thao_co_so_1:g1', 'hn_cl_trung_tam_day_cau_long_duc_thao_co_so_1', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_354:g1', 'hn_cl_san_cau_long_354', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_danh_cau_long_bao_tang_ho_chi_minh:g1', 'hn_cl_san_danh_cau_long_bao_tang_ho_chi_minh', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_bop_pham_hong_thai:g1', 'hn_cl_san_bop_pham_hong_thai', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_vt_sport:g1', 'hn_cl_san_cau_long_vt_sport', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_521_minh_khai:g1', 'hn_cl_san_cau_long_521_minh_khai', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_n_cau_long_truong_cao_dang_nghe_bach_khoa:g1', 'hn_cl_n_cau_long_truong_cao_dang_nghe_bach_khoa', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_tien_dinh_sport:g1', 'hn_cl_san_cau_long_tien_dinh_sport', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_ktx_dh_xay_dung:g1', 'hn_cl_san_ktx_dh_xay_dung', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_tieu_vuong_quoc:g1', 'hn_cl_san_cau_long_tieu_vuong_quoc', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_hung_hai_long_bien:g1', 'hn_cl_san_cau_long_hung_hai_long_bien', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_ong_truong_nang_khieu_tdtt_quan_long_bien:g1', 'hn_cl_ong_truong_nang_khieu_tdtt_quan_long_bien', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_truong_tieu_hoc_ngoc_lam:g1', 'hn_cl_san_cau_long_truong_tieu_hoc_ngoc_lam', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_an_an:g1', 'hn_cl_san_cau_long_an_an', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_kdt_ao_sao:g1', 'hn_cl_san_cau_long_kdt_ao_sao', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_thinh_liet:g1', 'hn_cl_san_cau_long_thinh_liet', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_tien_dinh_sport_tan_mai:g1', 'hn_cl_san_cau_long_tien_dinh_sport_tan_mai', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_a_c_32_dai_tu:g1', 'hn_cl_san_cau_long_a_c_32_dai_tu', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_clb_cau_long_hai_lam:g1', 'hn_cl_clb_cau_long_hai_lam', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_bang_b:g1', 'hn_cl_san_cau_long_bang_b', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_nha_thi_dau_the_thao_den_lu:g1', 'hn_cl_san_cau_long_nha_thi_dau_the_thao_den_lu', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_to_9_dong_mai:g1', 'hn_cl_san_cau_long_to_9_dong_mai', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_truong_tieu_hoc_le_quy_don:g1', 'hn_cl_san_cau_long_truong_tieu_hoc_le_quy_don', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_la_duong_sports:g1', 'hn_cl_san_cau_long_la_duong_sports', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_thang_linh:g1', 'hn_cl_san_cau_long_thang_linh', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_hero_sport:g1', 'hn_cl_san_cau_long_hero_sport', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_van_loc:g1', 'hn_cl_san_cau_long_van_loc', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl__long_vhh_cao_dang_nghe_viet_nam_han_quoc:g1', 'hn_cl__long_vhh_cao_dang_nghe_viet_nam_han_quoc', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_cl_san_cau_long_an_huy_lai_xa:g1', 'hn_cl_san_cau_long_an_huy_lai_xa', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pickleball_cau_do:g1', 'hn_pb_pickleball_cau_do', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_urban_pickleball_02:g1', 'hn_pb_urban_pickleball_02', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_clb_pickleball_1982:g1', 'hn_pb_clb_pickleball_1982', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_aloha_pickleball_club:g1', 'hn_pb_aloha_pickleball_club', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_hoang_chop_pickleball:g1', 'hn_pb_hoang_chop_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_ocean_park_pickleball:g1', 'hn_pb_ocean_park_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_moc_pickleball:g1', 'hn_pb_moc_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_maxping_pickleball:g1', 'hn_pb_maxping_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_gvm_pickleball:g1', 'hn_pb_gvm_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pickleball_vu_loc:g1', 'hn_pb_pickleball_vu_loc', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_city_pickleball_chua_boc:g1', 'hn_pb_city_pickleball_chua_boc', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_san_125_hoang_ngan:g1', 'hn_pb_san_125_hoang_ngan', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pickleball_house:g1', 'hn_pb_pickleball_house', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pickleball_yen_phuc_ha_dong:g1', 'hn_pb_pickleball_yen_phuc_ha_dong', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_lu_doan_28_pkkq_xuan_phuong:g1', 'hn_pb_lu_doan_28_pkkq_xuan_phuong', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pick_512_ngoc_hoi:g1', 'hn_pb_pick_512_ngoc_hoi', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_game_on:g1', 'hn_pb_game_on', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pickleball_giap_hai_san_bat_den_ca_ngay_:g1', 'hn_pb_pickleball_giap_hai_san_bat_den_ca_ngay_', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pickleball_land:g1', 'hn_pb_pickleball_land', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_vicem_pickleball:g1', 'hn_pb_vicem_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_taydo_pickleball:g1', 'hn_pb_taydo_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_san_pickleball_mai_che_ngoc_vu_6:g1', 'hn_pb_san_pickleball_mai_che_ngoc_vu_6', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_coco_pickleball_club:g1', 'hn_pb_coco_pickleball_club', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_baca_pickleball_nguyen_chanh:g1', 'hn_pb_baca_pickleball_nguyen_chanh', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pickleball_ho_thach_ban:g1', 'hn_pb_pickleball_ho_thach_ban', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_san_pickleball_viethan_geleximco:g1', 'hn_pb_san_pickleball_viethan_geleximco', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_abukhazit_pickleball:g1', 'hn_pb_abukhazit_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pickle_pit_phap_van_thanh_tri:g1', 'hn_pb_pickle_pit_phap_van_thanh_tri', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_ringo_club:g1', 'hn_pb_ringo_club', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_xoan_pickleball_kcn_ninh_hiep:g1', 'hn_pb_xoan_pickleball_kcn_ninh_hiep', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_clb_pickleball_viet_hung:g1', 'hn_pb_clb_pickleball_viet_hung', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pickleball_x20:g1', 'hn_pb_pickleball_x20', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_san_pickleball_minh_duc_so_1_tran_thu_do:g1', 'hn_pb_san_pickleball_minh_duc_so_1_tran_thu_do', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_stamina_pickleball_18_tam_trinh:g1', 'hn_pb_stamina_pickleball_18_tam_trinh', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pickleball_nam_dong:g1', 'hn_pb_pickleball_nam_dong', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_namtrangpickleball_club:g1', 'hn_pb_namtrangpickleball_club', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pickleball_tu_dinh_full_mai_che_:g1', 'hn_pb_pickleball_tu_dinh_full_mai_che_', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport');

INSERT INTO es_bc_resources (id, court_id, name, description) VALUES
    ('hn_pb_hena_pickleball_huu_hung:g1', 'hn_pb_hena_pickleball_huu_hung', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_ppa_pickleball:g1', 'hn_pb_ppa_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_velosar_pickleball_pham_tu_thanh_tri:g1', 'hn_pb_velosar_pickleball_pham_tu_thanh_tri', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pickleball_228_cau_coc:g1', 'hn_pb_pickleball_228_cau_coc', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_dumbo_pickleball:g1', 'hn_pb_dumbo_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_lucky_pickleball_club:g1', 'hn_pb_lucky_pickleball_club', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pickleball_gamuda_sky:g1', 'hn_pb_pickleball_gamuda_sky', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_san_tap_luyen_trong_nha_pickleball_488_min:g1', 'hn_pb_san_tap_luyen_trong_nha_pickleball_488_min', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_city_pickleball_kham_thien:g1', 'hn_pb_city_pickleball_kham_thien', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_thanh_dat_pickleball:g1', 'hn_pb_thanh_dat_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_dink_den_pickleball:g1', 'hn_pb_dink_den_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_789_pickleball_club:g1', 'hn_pb_789_pickleball_club', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pickleball_918_kim_giang:g1', 'hn_pb_pickleball_918_kim_giang', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_star_club_pickleball:g1', 'hn_pb_star_club_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_san_1986:g1', 'hn_pb_san_1986', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_top_pickleball:g1', 'hn_pb_top_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_pickleball_hoang_mai_sau_lung_ubnd_quan_ho:g1', 'hn_pb_pickleball_hoang_mai_sau_lung_ubnd_quan_ho', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_pb_3c_pickleball:g1', 'hn_pb_3c_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_vien_rau_qua:g1', 'hn_fb_san_bong_vien_rau_qua', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_ngoc_lan:g1', 'hn_fb_san_bong_ngoc_lan', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_tung_lam:g1', 'hn_fb_san_bong_tung_lam', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_cong_dinh:g1', 'hn_fb_san_bong_cong_dinh', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_yen_vien:g1', 'hn_fb_san_bong_yen_vien', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_da_nhan_tao_xuan_duc:g1', 'hn_fb_san_bong_da_nhan_tao_xuan_duc', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_hong_anh:g1', 'hn_fb_san_bong_hong_anh', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_co_hoi_phu:g1', 'hn_fb_san_co_hoi_phu', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_nhan_tao_co_loa:g1', 'hn_fb_san_bong_nhan_tao_co_loa', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_lan_tri:g1', 'hn_fb_san_bong_lan_tri', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_da_phuc_loc:g1', 'hn_fb_san_bong_da_phuc_loc', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_co_nhan_tao_ngai_cau:g1', 'hn_fb_san_co_nhan_tao_ngai_cau', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_an_trai:g1', 'hn_fb_san_bong_an_trai', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_phu_vinh:g1', 'hn_fb_san_bong_phu_vinh', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_da_lai_xa:g1', 'hn_fb_san_bong_da_lai_xa', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_van_dong_huyen_hoai_duc:g1', 'hn_fb_san_van_dong_huyen_hoai_duc', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_ven_de_2:g1', 'hn_fb_san_bong_ven_de_2', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_dac_so:g1', 'hn_fb_san_bong_dac_so', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_237_phu_vien:g1', 'hn_fb_san_bong_237_phu_vien', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_thanh_nien_thuong_thanh:g1', 'hn_fb_san_bong_thanh_nien_thuong_thanh', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_garden_city:g1', 'hn_fb_san_bong_garden_city', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_ven_de_1:g1', 'hn_fb_san_bong_ven_de_1', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_gia_quat:g1', 'hn_fb_san_bong_gia_quat', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_truong_phap_alexandre_yersin_ha_no:g1', 'hn_fb_san_bong_truong_phap_alexandre_yersin_ha_no', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_van_la:g1', 'hn_fb_san_bong_van_la', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_an_hung:g1', 'hn_fb_san_bong_an_hung', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_da_sy:g1', 'hn_fb_san_bong_da_sy', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_da_mau_luong:g1', 'hn_fb_san_bong_da_mau_luong', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_san_bong_bac_viet_3:g1', 'hn_fb_san_bong_bac_viet_3', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_fit_max_hud:g1', 'hn_fb_fit_max_hud', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_mh_vinh_quynh:g1', 'hn_fb_mh_vinh_quynh', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_dao_sen_2:g1', 'hn_fb_dao_sen_2', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_hai_dang_to_huu:g1', 'hn_fb_hai_dang_to_huu', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_phuc_thanh_me_tri:g1', 'hn_fb_phuc_thanh_me_tri', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_phuc_la:g1', 'hn_fb_phuc_la', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_phu_dong_dong_do:g1', 'hn_fb_phu_dong_dong_do', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_mh_duyen_ha:g1', 'hn_fb_mh_duyen_ha', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_kien_cuong:g1', 'hn_fb_kien_cuong', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_b5_mai_dich:g1', 'hn_fb_b5_mai_dich', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_nhat_minh_linh_dam:g1', 'hn_fb_nhat_minh_linh_dam', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('hn_fb_dai_tu_trinh_dinh_cuu:g1', 'hn_fb_dai_tu_trinh_dinh_cuu', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_3t_pickleball:g1', 'alobo_sport_3t_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_canh_ho_badminton:g1', 'alobo_sport_canh_ho_badminton', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_ninex_pickleball_club:g1', 'alobo_sport_ninex_pickleball_club', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_pickleba_vu_dai_kim:g1', 'alobo_sport_pickleba_vu_dai_kim', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_luxury:g1', 'alobo_sport_luxury', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_pickleball_345_khuong_trung:g1', 'alobo_sport_pickleball_345_khuong_trung', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_pickleball_dam_hong_2:g1', 'alobo_sport_pickleball_dam_hong_2', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_sixtyninetree_pickleball:g1', 'alobo_sport_sixtyninetree_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_hcci_stadium:g1', 'alobo_sport_hcci_stadium', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_gia_thuy_pick:g1', 'alobo_gia_thuy_pick', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_forheads_pickleball_club:g1', 'alobo_sport_forheads_pickleball_club', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_pickleball_yen_hoa:g1', 'alobo_sport_pickleball_yen_hoa', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_tttt_z133_pickleball:g1', 'alobo_sport_tttt_z133_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_pick_vinh_hoang:g1', 'alobo_sport_pick_vinh_hoang', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_ton_that_thuyet_badminton:g1', 'alobo_sport_ton_that_thuyet_badminton', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_pick360_dai_tu:g1', 'alobo_sport_pick360_dai_tu', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_vnpickleball_khanh_duy:g1', 'alobo_sport_vnpickleball_khanh_duy', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_swin_214_nguyen_xien_badminton:g1', 'alobo_sport_swin_214_nguyen_xien_badminton', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_hippi_club_badminton:g1', 'alobo_sport_hippi_club_badminton', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_pickleball_kings_club:g1', 'alobo_sport_pickleball_kings_club', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_le_nguyen_cn3:g1', 'alobo_sport_le_nguyen_cn3', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_sky_pickle_club:g1', 'alobo_sport_sky_pickle_club', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_songxanh_pickleball:g1', 'alobo_sport_songxanh_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_pickleball_cong_vien_bac_linh_dam_nhat:g1', 'alobo_sport_pickleball_cong_vien_bac_linh_dam_nhat', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_pickleball_182_dinhthon_cum3:g1', 'alobo_sport_pickleball_182_dinhthon_cum3', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_pickleball_182_dinhthon_cum4:g1', 'alobo_sport_pickleball_182_dinhthon_cum4', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_clb_pickleball_189_pham_tu:g1', 'alobo_sport_clb_pickleball_189_pham_tu', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_tay_ho_pickleball:g1', 'alobo_sport_tay_ho_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_win_pickleball_club:g1', 'alobo_sport_win_pickleball_club', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_the_pickleball_lounge_2:g1', 'alobo_sport_the_pickleball_lounge_2', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_the_pickleball_lounge:g1', 'alobo_sport_the_pickleball_lounge', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_linh_dong_pickleball_cn2:g1', 'alobo_sport_linh_dong_pickleball_cn2', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_tuktuk_pickleball:g1', 'alobo_sport_tuktuk_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_aiko_pickleball_phu_do:g1', 'alobo_sport_aiko_pickleball_phu_do', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_drop_shots:g1', 'alobo_sport_drop_shots', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_nfs_arena_dong_ngac:g1', 'alobo_sport_nfs_arena_dong_ngac', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_pickleball_ha_dong_cn1:g1', 'alobo_sport_pickleball_ha_dong_cn1', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_vnpickleball_truong_ban_mai__6a21d0300:g1', 'alobo_sport_vnpickleball_truong_ban_mai__6a21d0300', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_nam_hai_phong_cn_2:g1', 'alobo_sport_nam_hai_phong_cn_2', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_lotus_pickleball_gia_lam:g1', 'alobo_sport_lotus_pickleball_gia_lam', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_trang_trang_arena_pickleball_club:g1', 'alobo_sport_trang_trang_arena_pickleball_club', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_tm_coma5_sport_badminton:g1', 'alobo_sport_tm_coma5_sport_badminton', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_nam_hai_phong_cn_1:g1', 'alobo_sport_nam_hai_phong_cn_1', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_dinh_le_hoc_vien_nong_nghiep_viet_nam:g1', 'alobo_sport_dinh_le_hoc_vien_nong_nghiep_viet_nam', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_tam_luu_sports:g1', 'alobo_tam_luu_sports', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_khu_the_thao_van_phu_san_pic_a45c47276:g1', 'alobo_sport_khu_the_thao_van_phu_san_pic_a45c47276', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_pickleball_pho_mieu:g1', 'alobo_pickleball_pho_mieu', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_pickleball_ha_dong_cn2:g1', 'alobo_sport_pickleball_ha_dong_cn2', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_pickleball_la_khe:g1', 'alobo_sport_pickleball_la_khe', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_aba_fit_max_hud:g1', 'alobo_sport_aba_fit_max_hud', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_pickleball_vietgangz:g1', 'alobo_sport_pickleball_vietgangz', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_pickball_khanh_hoi:g1', 'alobo_sport_pickball_khanh_hoi', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_clb_cau_long_44_bala:g1', 'alobo_sport_clb_cau_long_44_bala', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_an_khanh_batminton:g1', 'alobo_sport_an_khanh_batminton', 'Sân số 1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_cm_pickleball:g1', 'alobo_sport_cm_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_urban_pickleball:g1', 'alobo_sport_urban_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport'),
    ('alobo_sport_puzolan_pickleball:g1', 'alobo_sport_puzolan_pickleball', 'Sân P1', 'Một mặt sân dùng để thử luồng đặt sân EasySport');

-- Nguồn Alobo ghi rõ hai cụm tại 182 Đình Thôn có lần lượt 3 và 4 mặt sân.
INSERT INTO es_bc_fields (id, court_id, field_label, field_detail, field_type, resource_keys, is_active) VALUES
    ('bc_53a50ea161308a5ecec81079ecce8908', 'alobo_sport_pickleball_182_dinhthon_cum3', 'Sân P2', 'Mặt sân Pickleball thử nghiệm (Sân 2)', 'PICKLEBALL', 'alobo_sport_pickleball_182_dinhthon_cum3:g2', 1),
    ('bc_ce31c76dfe106e279dce90123f991153', 'alobo_sport_pickleball_182_dinhthon_cum3', 'Sân P3', 'Mặt sân Pickleball thử nghiệm (Sân 3)', 'PICKLEBALL', 'alobo_sport_pickleball_182_dinhthon_cum3:g3', 1),
    ('bc_e45742cf50476e0090eab02dcb2f2423', 'alobo_sport_pickleball_182_dinhthon_cum4', 'Sân P2', 'Mặt sân Pickleball thử nghiệm (Sân 2)', 'PICKLEBALL', 'alobo_sport_pickleball_182_dinhthon_cum4:g2', 1),
    ('bc_e68a42ed0546a686326137c343578d88', 'alobo_sport_pickleball_182_dinhthon_cum4', 'Sân P3', 'Mặt sân Pickleball thử nghiệm (Sân 3)', 'PICKLEBALL', 'alobo_sport_pickleball_182_dinhthon_cum4:g3', 1),
    ('bc_d2df42618fe03eae9436a264801f0268', 'alobo_sport_pickleball_182_dinhthon_cum4', 'Sân P4', 'Mặt sân Pickleball thử nghiệm (Sân 4)', 'PICKLEBALL', 'alobo_sport_pickleball_182_dinhthon_cum4:g4', 1);

INSERT INTO es_bc_resources (id, court_id, name, description) VALUES
    ('alobo_sport_pickleball_182_dinhthon_cum3:g2', 'alobo_sport_pickleball_182_dinhthon_cum3', 'Sân P2', 'Tài nguyên kiểm thử thuộc cụm 3 sân ghi trong nguồn Alobo'),
    ('alobo_sport_pickleball_182_dinhthon_cum3:g3', 'alobo_sport_pickleball_182_dinhthon_cum3', 'Sân P3', 'Tài nguyên kiểm thử thuộc cụm 3 sân ghi trong nguồn Alobo'),
    ('alobo_sport_pickleball_182_dinhthon_cum4:g2', 'alobo_sport_pickleball_182_dinhthon_cum4', 'Sân P2', 'Tài nguyên kiểm thử thuộc cụm 4 sân ghi trong nguồn Alobo'),
    ('alobo_sport_pickleball_182_dinhthon_cum4:g3', 'alobo_sport_pickleball_182_dinhthon_cum4', 'Sân P3', 'Tài nguyên kiểm thử thuộc cụm 4 sân ghi trong nguồn Alobo'),
    ('alobo_sport_pickleball_182_dinhthon_cum4:g4', 'alobo_sport_pickleball_182_dinhthon_cum4', 'Sân P4', 'Tài nguyên kiểm thử thuộc cụm 4 sân ghi trong nguồn Alobo');

START TRANSACTION;

-- Nhập sân mới theo ID nguồn. Ưu tiên dùng ID đã có trên cơ sở dữ liệu đích.
INSERT INTO courts (
    id, name, address, city, district, sport_type, indoor,
    price_per_hour, morning_price, afternoon_price, evening_price,
    latitude, longitude, image_res_name
)
SELECT s.id, s.name, s.address, s.city, s.district, s.sport_type, s.indoor,
       s.price_per_hour, s.morning_price, s.afternoon_price, s.evening_price,
       s.latitude, s.longitude, s.image_res_name
FROM es_bc_venues s
LEFT JOIN courts existing ON existing.id = s.id
WHERE existing.id IS NULL
  AND NOT EXISTS (
      SELECT 1
      FROM es_bc_aliases a
      JOIN courts c ON c.id = a.alias_id AND c.sport_type = s.sport_type
      WHERE a.source_id = s.id
  )
ON DUPLICATE KEY UPDATE id = courts.id;

INSERT INTO es_bc_targets (court_id, source_id)
SELECT c.id, s.id
FROM es_bc_venues s
JOIN courts c ON c.id = s.id AND c.sport_type = s.sport_type;

INSERT INTO es_bc_targets (court_id, source_id)
SELECT alias_court.id, s.id
FROM es_bc_aliases a
JOIN es_bc_venues s ON s.id = a.source_id
JOIN courts alias_court ON alias_court.id = a.alias_id AND alias_court.sport_type = s.sport_type
LEFT JOIN courts source_court ON source_court.id = s.id
WHERE source_court.id IS NULL;

-- Điền dữ liệu bỏ trống. Giữ giá hợp lệ, tọa độ đã có, và thông tin đã chỉnh.
UPDATE courts c
JOIN es_bc_targets t ON t.court_id = c.id
JOIN es_bc_venues s ON s.id = t.source_id
SET c.city = COALESCE(NULLIF(TRIM(c.city), ''), s.city),
    c.district = COALESCE(NULLIF(TRIM(c.district), ''), s.district),
    c.indoor = COALESCE(c.indoor, s.indoor),
    c.price_per_hour = CASE WHEN c.price_per_hour > 0 THEN c.price_per_hour ELSE s.price_per_hour END,
    c.morning_price = CASE WHEN c.morning_price > 0 THEN c.morning_price ELSE s.morning_price END,
    c.afternoon_price = CASE WHEN c.afternoon_price > 0 THEN c.afternoon_price ELSE s.afternoon_price END,
    c.evening_price = CASE WHEN c.evening_price > 0 THEN c.evening_price ELSE s.evening_price END,
    c.latitude = COALESCE(c.latitude, s.latitude),
    c.longitude = COALESCE(c.longitude, s.longitude),
    c.image_res_name = COALESCE(NULLIF(TRIM(c.image_res_name), ''), s.image_res_name);

-- Chỉ thêm cấu hình sân con cho địa điểm chưa từng có sân con.
-- Tôn trọng sân đã tắt và các cách ghép sân đã được quản lý thiết lập.
INSERT INTO es_bc_missing (id)
SELECT t.court_id
FROM es_bc_targets t
WHERE NOT EXISTS (SELECT 1 FROM court_fields f WHERE f.court_id = t.court_id);

INSERT INTO court_resources (id, court_id, name, description)
SELECT r.id, r.court_id, r.name, r.description
FROM es_bc_resources r
JOIN es_bc_missing m ON m.id = r.court_id
ON DUPLICATE KEY UPDATE id = court_resources.id;

INSERT INTO court_fields (id, court_id, field_label, field_detail, field_type, resource_keys, is_active)
SELECT f.id, f.court_id, f.field_label, f.field_detail, f.field_type, f.resource_keys, f.is_active
FROM es_bc_fields f
JOIN es_bc_missing m ON m.id = f.court_id
ON DUPLICATE KEY UPDATE id = court_fields.id;

-- Áp dụng một mặt sân thử nghiệm nếu địa điểm đang dùng ID bí danh và chưa có sân con.
INSERT INTO court_fields (id, court_id, field_label, field_detail, field_type, resource_keys, is_active)
SELECT CONCAT('bc_', LEFT(SHA2(t.court_id, 256), 32)), t.court_id, 'Sân số 1', 'Mặt sân thử nghiệm (Sân 1)',
       CASE s.sport_type WHEN 'Bóng đá' THEN '5_VS_5'
                         WHEN 'Cầu lông' THEN 'BADMINTON' ELSE 'PICKLEBALL' END,
       CONCAT(t.court_id, ':g1'), 1
FROM es_bc_targets t
JOIN es_bc_missing m ON m.id = t.court_id
JOIN es_bc_venues s ON s.id = t.source_id
WHERE t.court_id <> t.source_id
ON DUPLICATE KEY UPDATE id = court_fields.id;

-- Tái tạo khóa tài nguyên còn thiếu cho các sân con đang hoạt động của danh mục.
-- Cách tách resource_keys và khóa dự phòng khớp với CourtHoldTransactionService.
INSERT INTO court_resources (id, court_id, name, description)
SELECT TRIM(k.resource_key), c.id, LEFT(CONCAT(c.name, ' - ', f.field_label), 100), f.field_detail
FROM courts c
JOIN es_bc_targets t ON t.court_id = c.id
JOIN court_fields f ON f.court_id = c.id AND f.is_active = 1
JOIN JSON_TABLE(
    CONCAT('[', REPLACE(JSON_QUOTE(COALESCE(NULLIF(TRIM(f.resource_keys), ''),
                                            CONCAT(c.id, ':', f.id))), ',', '","'), ']'),
    '$[*]' COLUMNS (resource_key VARCHAR(255) PATH '$')
) k
WHERE CHAR_LENGTH(TRIM(k.resource_key)) BETWEEN 1 AND 100
ON DUPLICATE KEY UPDATE id = court_resources.id;

COMMIT;

-- Đếm địa điểm thuộc bộ nguồn và số địa điểm có ít nhất một sân con hoạt động.
SELECT c.sport_type,
       COUNT(*) AS catalog_venues,
       SUM(EXISTS(SELECT 1 FROM court_fields f WHERE f.court_id = c.id AND f.is_active = 1)) AS venues_with_active_fields
FROM es_bc_targets t
JOIN courts c ON c.id = t.court_id
GROUP BY c.sport_type
ORDER BY c.sport_type;

DROP TEMPORARY TABLE es_bc_venues, es_bc_fields, es_bc_resources, es_bc_missing, es_bc_aliases, es_bc_targets;

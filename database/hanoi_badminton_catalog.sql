-- Catalogue only. Reference minimum hourly rate for display; time-band tariffs unconfirmed.
-- The existing schema requires three numeric time-band prices. No booking inventory is created.
SET NAMES utf8mb4;
START TRANSACTION;
INSERT INTO courts (id,name,address,city,district,sport_type,price_per_hour,morning_price,afternoon_price,evening_price,rating,review_count,distance_km,latitude,longitude,image_res_name)
SELECT s.id,s.name,s.address,'Hà Nội',s.district,'Cầu lông',s.price,s.price,s.price,s.price,NULL,0,NULL,NULL,NULL,NULL
FROM (
  SELECT 'hn_cl__trong_nha_thi_dau_truong_dai_hoc_su_pham' id, 'Sân cầu lông trong Nhà thi đấu Trường Đại học Sư phạm' name, '136 Xuân Thuỷ, Cầu Giấy' address, 'Cầu Giấy' district, 100000 price
  UNION ALL
  SELECT 'hn_cl_san_nha_thi_dau_cau_giay' id, 'Sân nhà thi đấu Cầu Giấy' name, '35 Trần Quý Kiên, Cầu Giấy' address, 'Cầu Giấy' district, 100000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_yen_hoa' id, 'Sân cầu lông Yên Hòa' name, '228 Trung Kính, Yên Hoà' address, 'Cầu Giấy' district, 50000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_trong_truong_tieu_hoc_an_hoa' id, 'Sân cầu lông trong trường Tiểu học An Hòa' name, 'Số 32, Ngõ 381 Nguyễn Khang, Yên Hòa, Cầu Giấy' address, 'Cầu Giấy' district, 80000 price
  UNION ALL
  SELECT 'hn_cl_long_tai_truong_trung_hoc_co_so_trung_hoa' id, 'Sân cầu lông tại trường Trung học Cơ sở Trung Hòa' name, 'Số 3, Ngõ 22 Trung Kính, Trung Hòa, Cầu Giấy' address, 'Cầu Giấy' district, 70000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_truong_dang_phan_van_truong' id, 'Sân cầu lông Trường Đảng – Phan Văn Trường' name, '77 Phan Văn Trường, Cầu Giấy, Hà Nội, Cầu Giấy' address, 'Cầu Giấy' district, 100000 price
  UNION ALL
  SELECT 'hn_cl_an_trong_truong_trung_hoc_co_so_nghia_tan' id, 'Sân trong trường Trung học Cơ sở Nghĩa Tân' name, '14 Tô Hiệu, Phường Nghĩa Tân, Cầu Giấy' address, 'Cầu Giấy' district, 70000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_truong_thpt_ly_thai_to' id, 'Sân cầu lông Trường THPT Lý Thái Tổ' name, 'Ngõ 165, Hoàng Ngân, Trung Hoà, Hà Nội' address, 'Cầu Giấy' district, 100000 price
  UNION ALL
  SELECT 'hn_cl_rung_tam_the_duc_the_thao_quan_thanh_xuan' id, 'Sân Trung tâm thể dục thể thao quận Thanh Xuân' name, 'Trung tâm TDTT quận Thanh Xuân, nút giao Lê Văn Lương – Phạm Hùng, Nhân Chính, Thanh Xuân' address, 'Thanh Xuân' district, 100000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_266_pho_vu_huu' id, 'Sân cầu lông 266 phố Vũ Hữu' name, 'Khuôn viên trường Cao đẳng Nông nghiệp, số 266 Vũ Hữu, Thanh Xuân' address, 'Thanh Xuân' district, 80000 price
  UNION ALL
  SELECT 'hn_cl_long_doan_thanh_nien_truong_tcsp_mau_giao' id, 'CLB cầu lông Đoàn Thanh niên trường TCSP Mẫu giáo' name, '31 Khương Hạ, Khương Đình, Thanh Xuân' address, 'Thanh Xuân' district, 80000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_trung_hoc_co_so_nhan_chinh' id, 'Sân cầu lông Trung học cơ sở Nhân Chính' name, '17 Ngõ 134 Quan Nhân, Nhân Chính, Thanh Xuân, Hà Nội' address, 'Thanh Xuân' district, 70000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_truong_thpt_khuong_dinh' id, 'Sân cầu lông trường THPT Khương Đình' name, '29/78 Khương Hạ, Khương Đình, Thanh Xuân, Hà Nội' address, 'Thanh Xuân' district, 60000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_duong_minh' id, 'Sân cầu lông Dương Minh' name, 'Ngõ 286 Nguyễn Xiển, Hà Nội' address, 'Thanh Xuân' district, 100000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_thcs_thanh_xuan_trung' id, 'Sân cầu lông THCS Thanh Xuân Trung' name, 'Ngõ  90 Nguyễn Tuân, Phường Thanh Xuân Trung, Quận Thanh Xuân' address, 'Thanh Xuân' district, 100000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_phuc_long' id, 'Sân cầu lông Phúc Long' name, '27 Lê Văn Lương, Thanh Xuân' address, 'Thanh Xuân' district, 80000 price
  UNION ALL
  SELECT 'hn_cl_san_truong_thcs_viet_nam_angieri' id, 'Sân trường THCS Việt Nam – Angieri' name, 'Đường Nguyễn Quý Đức, Thanh Xuân Bắc, quận Thanh Xuân' address, 'Thanh Xuân' district, 80000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_dai_hoc_cong_doan_victor_' id, 'Sân cầu lông Đại học Công Đoàn (Victor)' name, '169 Tây Sơn, Đống Đa' address, 'Đống Đa' district, 90000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_dai_hoc_thuy_loi' id, 'Sân cầu lông đại học Thủy lợi' name, '175 Tây Sơn, Đống Đa' address, 'Đống Đa' district, 90000 price
  UNION ALL
  SELECT 'hn_cl_truong_thpt_quang_trung' id, 'Trường THPT Quang Trung' name, '178 Đường Láng, Thịnh Quang, Đống Đa' address, 'Đống Đa' district, 50000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_ban_co_yeu_chinh_phu' id, 'Sân cầu lông Ban cơ yếu Chính phủ' name, '107 Nguyễn Chí Thanh, Đống Đa' address, 'Đống Đa' district, 90000 price
  UNION ALL
  SELECT 'hn_cl_san_tieu_hoc_ly_thuong_kiet' id, 'Sân tiểu học Lý Thường Kiệt' name, '104 Nguyễn Khuyến, Văn Miếu, Đống Đa' address, 'Đống Đa' district, 120000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_ngoai_thuong' id, 'Sân cầu lông Ngoại Thương' name, '91 Chùa Láng, Đống Đa' address, 'Đống Đa' district, 90000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_hoang_cau' id, 'Sân cầu lông Hoàng Cầu' name, '2 Hoàng Cầu, Đống Đa' address, 'Đống Đa' district, 100000 price
  UNION ALL
  SELECT 'hn_cl_trung_tam_the_thao_ba_dinh' id, 'Trung tâm thể thao Ba Đình' name, '115 Quán Thánh, Ba Đình' address, 'Ba Đình' district, 90000 price
  UNION ALL
  SELECT 'hn_cl_trung_tam_day_cau_long_duc_thao_co_so_1' id, 'Trung tâm dạy cầu lông Đức Thảo cơ sở 1' name, '52 Tân Ấp, Ba Đình' address, 'Ba Đình' district, 70000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_354' id, 'Sân cầu lông 354' name, '120 Đốc Ngữ, Ba Đình' address, 'Ba Đình' district, 100000 price
  UNION ALL
  SELECT 'hn_cl_san_danh_cau_long_bao_tang_ho_chi_minh' id, 'Sân đánh cầu lông Bảo tàng Hồ Chí Minh' name, '19C, Ngọc Hà, Ba Đình' address, 'Ba Đình' district, 80000 price
  UNION ALL
  SELECT 'hn_cl_san_bop_pham_hong_thai' id, 'Sân BOP Phạm Hồng Thái' name, '01 Nguyễn Văn Ngọc, Ba Đình' address, 'Ba Đình' district, 80000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_vt_sport' id, 'Sân cầu lông VT SPORT' name, '972 Bạch Đằng, Hai Bà Trưng' address, 'Hai Bà Trưng' district, 50000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_521_minh_khai' id, 'Sân cầu lông 521 Minh Khai' name, '521 Minh Khai, Hai Bà Trưng' address, 'Hai Bà Trưng' district, 40000 price
  UNION ALL
  SELECT 'hn_cl_n_cau_long_truong_cao_dang_nghe_bach_khoa' id, 'Sân cầu lông trường cao đẳng nghề Bách Khoa' name, '92A Lê Thanh Nghị, Hai Bà Trưng' address, 'Hai Bà Trưng' district, 40000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_tien_dinh_sport' id, 'Sân cầu lông Tiến Dinh Sport' name, '488 Minh Khai, Hai Bà Trưng' address, 'Hai Bà Trưng' district, 70000 price
  UNION ALL
  SELECT 'hn_cl_san_ktx_dh_xay_dung' id, 'Sân KTX ĐH Xây Dựng' name, '72 Trần Đại Nghĩa, Hai Bà Trưng' address, 'Hai Bà Trưng' district, 100000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_tieu_vuong_quoc' id, 'Sân cầu lông Tiểu vương quốc' name, 'Ngách 94/89 Tổ 13, Phường Đức Giang, Quận Long Biên' address, 'Long Biên' district, 69000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_hung_hai_long_bien' id, 'Sân cầu lông Hùng Hải Long Biên' name, 'Phố Hồng Tiến, Ngọc Thụy, Long Biên' address, 'Long Biên' district, 80000 price
  UNION ALL
  SELECT 'hn_cl_ong_truong_nang_khieu_tdtt_quan_long_bien' id, 'Sân cầu lông Trường Năng khiếu TDTT quận Long Biên' name, 'Nguyễn Viết Thụ, Khu đô thị Việt Hưng, Long Biên, Hà Nội' address, 'Long Biên' district, 90000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_truong_tieu_hoc_ngoc_lam' id, 'Sân cầu lông Trường Tiểu học Ngọc Lâm' name, 'Số 17 phố Hoàng Như Tiếp, Phường Bồ Đề, Quận Long Biên' address, 'Long Biên' district, 80000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_an_an' id, 'Sân cầu lông An An' name, 'Số 1 ngõ 119/61 Giáp Bát, Hoàng Mai' address, 'Hoàng Mai' district, 80000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_kdt_ao_sao' id, 'Sân cầu lông KĐT Ao Sào' name, 'Đường TT5, Phường Thịnh Liệt, Quận Hoàng Mai' address, 'Hoàng Mai' district, 80000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_thinh_liet' id, 'Sân cầu lông Thịnh Liệt' name, '88 Thịnh Liệt, Hoàng Mai' address, 'Hoàng Mai' district, 40000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_tien_dinh_sport_tan_mai' id, 'Sân Cầu Lông Tiến Dinh Sport – Tân Mai' name, 'Ngách 1 ngõ 147A Tân Mai, Hoàng Mai' address, 'Hoàng Mai' district, 60000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_a_c_32_dai_tu' id, 'Sân cầu lông A&C 32 Đại Từ' name, '32 Đại Từ, Đại Kim, Hoàng Mai' address, 'Hoàng Mai' district, 60000 price
  UNION ALL
  SELECT 'hn_cl_clb_cau_long_hai_lam' id, 'CLB Cầu Lông Hải Lâm' name, '100 Yên Duyên, Hoàng Mai' address, 'Hoàng Mai' district, 70000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_bang_b' id, 'Sân Cầu Lông Bằng B' name, 'Ngõ 2 phố Bằng B, Hoàng mai' address, 'Hoàng Mai' district, 100000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_nha_thi_dau_the_thao_den_lu' id, 'Sân cầu lông Nhà thi đấu thể thao Đền Lừ' name, 'Hồ Đền Lừ 3, Hoàng Mai' address, 'Hoàng Mai' district, 80000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_to_9_dong_mai' id, 'Sân cầu lông Tổ 9 Đồng Mai' name, 'Tổ 9, Y Sơn, Hà Đông' address, 'Hà Đông' district, 60000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_truong_tieu_hoc_le_quy_don' id, 'Sân cầu lông Trường Tiểu Học Lê Quý Đôn' name, 'Dương Nội, Hà Đông' address, 'Hà Đông' district, 80000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_la_duong_sports' id, 'Sân cầu lông La Dương Sports' name, '321 DT72 La Dương, Hà Đông' address, 'Hà Đông' district, 80000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_thang_linh' id, 'Sân cầu lông Thắng Lĩnh' name, '948 Quang Trung, Hà Đông' address, 'Hà Đông' district, 49000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_hero_sport' id, 'Sân cầu lông Hero Sport' name, 'Xã Nguyên Khê, Đông Anh' address, 'Đông Anh' district, 60000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_van_loc' id, 'Sân cầu lông Vạn Lộc' name, 'Thị trấn Đông Anh, Đông Anh' address, 'Đông Anh' district, 60000 price
  UNION ALL
  SELECT 'hn_cl__long_vhh_cao_dang_nghe_viet_nam_han_quoc' id, 'Sân Cầu Lông CLB Cầu lông VHH Cao đẳng nghề Việt Nam – Hàn Quốc' name, 'Đường Uy Nỗ, Xã Nguyên Khê, Đông Anh' address, 'Đông Anh' district, 60000 price
  UNION ALL
  SELECT 'hn_cl_san_cau_long_an_huy_lai_xa' id, 'Sân cầu lông An Huy – Lai Xá' name, '68 QL32, Khu Định Cư Lai Xá, Hoài Đức' address, 'Hoài Đức' district, 80000 price
) s
WHERE NOT EXISTS (SELECT 1 FROM courts c WHERE c.id=s.id OR (c.sport_type='Cầu lông' AND (c.name=s.name OR c.address=s.address)));
SELECT ROW_COUNT() AS newly_added;
COMMIT;

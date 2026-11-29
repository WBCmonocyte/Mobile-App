-- Verified directory listings: https://lool.vn/san/bong-da-ha-noi
-- B5 corroboration: https://axelpickleball.com/san-pickleball-quan-cau-giay/
-- Keep candidates separate until hourly tariffs and pitch locations are confirmed.
SET NAMES utf8mb4;
CREATE TABLE IF NOT EXISTS football_catalog_candidates (
  id VARCHAR(50) PRIMARY KEY, name VARCHAR(150) NOT NULL,
  address VARCHAR(255) NOT NULL, district VARCHAR(100) NOT NULL,
  source_url VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
START TRANSACTION;
INSERT INTO football_catalog_candidates (id,name,address,district,source_url)
SELECT s.*, 'https://lool.vn/san/bong-da-ha-noi' FROM (
  SELECT 'hn_fb_mh_duyen_ha' id,'MH Sport Duyên Hà' name,'Thôn Văn Uyên, Duyên Hà, Hà Nội' address,'Thanh Trì' district
  UNION ALL SELECT 'hn_fb_kien_cuong','Sân bóng Kiên Cường','Ngõ 300 Nguyễn Xiển, Tân Triều, Hà Nội','Thanh Trì'
  UNION ALL SELECT 'hn_fb_b5_mai_dich','Sân bóng B5','Ngõ 5 Phạm Thận Duật, Mai Dịch, Hà Nội','Cầu Giấy'
  UNION ALL SELECT 'hn_fb_nhat_minh_linh_dam','Sân bóng Nhật Minh – Linh Đàm','32 Linh Đường, Hoàng Liệt, Hà Nội','Hoàng Mai'
  UNION ALL SELECT 'hn_fb_dai_tu_trinh_dinh_cuu','Sân bóng Đại Từ','Đường Trịnh Đình Cửu, Đại Kim, Hà Nội','Hoàng Mai'
) s WHERE NOT EXISTS (SELECT 1 FROM courts c WHERE c.sport_type='Bóng đá' AND (c.name=s.name OR c.address=s.address))
AND NOT EXISTS (SELECT 1 FROM football_catalog_candidates f WHERE f.id=s.id);
COMMIT;

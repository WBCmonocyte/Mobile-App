SET NAMES utf8mb4;
CREATE TABLE IF NOT EXISTS football_catalog_candidates (
  id VARCHAR(50) PRIMARY KEY, name VARCHAR(150) NOT NULL,
  address VARCHAR(255) NOT NULL, district VARCHAR(100) NOT NULL,
  source_url VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
START TRANSACTION;
INSERT INTO football_catalog_candidates (id,name,address,district,source_url)
SELECT s.* FROM (
  SELECT 'hn_fb_fit_max_hud' id, 'FIT MAX HUD Vân Canh' name, 'Lô CC3, KĐT HUD Vân Canh, Hoài Đức, Hà Nội' address, 'Hoài Đức' district, 'https://thethaophui.vn/san/san-bong-fit-max-hud-van-canh/' source_url
  UNION ALL SELECT 'hn_fb_mh_vinh_quynh' id, 'MH Sport Vĩnh Quỳnh' name, 'Khu Bãi Đá, Vĩnh Quỳnh, Thanh Trì, Hà Nội' address, 'Thanh Trì' district, 'https://thegioithethao.vn/mh-sport-vinh-quynh-f-fc8Ve' source_url
  UNION ALL SELECT 'hn_fb_dao_sen_2' id, 'Sân bóng Đảo Sen 2' name, '125 Nguyễn Sơn, Long Biên, Hà Nội' address, 'Long Biên' district, 'https://thegioithethao.vn/san-bong-dao-sen-2-f-LKx6z' source_url
  UNION ALL SELECT 'hn_fb_hai_dang_to_huu' id, 'Sân bóng Hải Đăng' name, '56 Tố Hữu, Nam Từ Liêm, Hà Nội' address, 'Nam Từ Liêm' district, 'https://sanbong.vn/bong-da/san-bong-hai-dang' source_url
  UNION ALL SELECT 'hn_fb_phuc_thanh_me_tri' id, 'Sân bóng Phúc Thanh Mễ Trì' name, 'Ngõ 14 phố Mễ Trì Hạ, Nam Từ Liêm, Hà Nội' address, 'Nam Từ Liêm' district, 'https://sanbongcasauhoaca.com/san-bong-phuc-thanh-me-tri-dia-chi-tien-ich-va-cach-dat-san/' source_url
  UNION ALL SELECT 'hn_fb_phuc_la' id, 'Sân bóng nhân tạo Phúc La' name, 'Yên Phúc, Hà Đông, Hà Nội' address, 'Hà Đông' district, 'https://thethaophui.vn/san/san-bong-nhan-tao-phuc-la/' source_url
  UNION ALL SELECT 'hn_fb_phu_dong_dong_do' id, 'Sân bóng Phù Đổng – Đông Đồ' name, 'Ngõ Đìa, thôn Đìa, Đông Anh, Hà Nội' address, 'Đông Anh' district, 'https://www.voltano.vn/place/san-bong-phu-dong-dong-do' source_url
) s WHERE NOT EXISTS (SELECT 1 FROM courts c WHERE c.sport_type='Bóng đá' AND (c.name=s.name OR c.address=s.address))
AND NOT EXISTS (SELECT 1 FROM football_catalog_candidates f WHERE f.id=s.id);
SELECT ROW_COUNT() AS newly_added;
COMMIT;

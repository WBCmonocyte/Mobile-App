-- Migration v8: Sửa dữ liệu sân Cầu lông thiếu court_fields/court_resources và bổ sung sân Pickleball vào bảng courts
SET NAMES utf8mb4;
START TRANSACTION;

-- 1. Chuyển dữ liệu Pickleball từ bảng tạm pickleball_catalog_candidates sang bảng courts (nếu có)
INSERT INTO courts (
    id, name, address, city, district, sport_type, indoor,
    price_per_hour, morning_price, afternoon_price, evening_price,
    rating, review_count, distance_km, latitude, longitude, image_res_name
)
SELECT
    p.id,
    LEFT(p.name, 150),
    LEFT(p.address, 255),
    'Hà Nội',
    p.district,
    'Pickleball',
    1,
    ROUND(((COALESCE(p.listed_price_min_vnd, 100000) + COALESCE(p.listed_price_max_vnd, 180000)) / 2) / 1000) * 1000,
    COALESCE(p.listed_price_min_vnd, 100000),
    ROUND(((COALESCE(p.listed_price_min_vnd, 100000) + COALESCE(p.listed_price_max_vnd, 180000)) / 2) / 1000) * 1000,
    COALESCE(p.listed_price_max_vnd, 180000),
    4.8,
    12,
    2.0,
    NULL,
    NULL,
    'court_pickleball'
FROM pickleball_catalog_candidates p
WHERE NOT EXISTS (SELECT 1 FROM courts c WHERE c.id = p.id);

-- 2. Chuẩn hóa ảnh và rating mặc định cho các sân Cầu lông & Pickleball bị NULL
UPDATE courts
SET image_res_name = 'court_cau_long',
    rating = COALESCE(rating, 4.8),
    indoor = COALESCE(indoor, 1)
WHERE sport_type = 'Cầu lông' AND (image_res_name IS NULL OR image_res_name = '');

UPDATE courts
SET image_res_name = 'court_pickleball',
    rating = COALESCE(rating, 4.8),
    indoor = COALESCE(indoor, 1)
WHERE sport_type = 'Pickleball' AND (image_res_name IS NULL OR image_res_name = '');

-- 3. Bổ sung 2 sân con (court_fields) mặc định cho mọi sân chưa có sân con hoạt động
INSERT INTO court_fields (id, court_id, field_label, field_detail, field_type, resource_keys, is_active)
SELECT
    CONCAT('f_', LEFT(MD5(CONCAT(c.id, ':1')), 14), '_1'),
    c.id,
    CASE WHEN c.sport_type = 'Pickleball' THEN 'Sân P1' ELSE 'Sân số 1' END,
    CASE
        WHEN c.sport_type = 'Pickleball' THEN 'Mặt sân Pickleball tiêu chuẩn (Sân 1)'
        WHEN c.sport_type = 'Cầu lông' THEN 'Thảm cầu lông tiêu chuẩn (Sân 1)'
        ELSE 'Sân tiêu chuẩn (Sân 1)'
    END,
    CASE
        WHEN c.sport_type = 'Pickleball' THEN 'PICKLEBALL'
        WHEN c.sport_type = 'Cầu lông' THEN 'BADMINTON'
        ELSE '5_VS_5'
    END,
    CONCAT(c.id, ':g1'),
    1
FROM courts c
WHERE NOT EXISTS (SELECT 1 FROM court_fields cf WHERE cf.court_id = c.id AND COALESCE(cf.is_active, 1) = 1);

INSERT INTO court_fields (id, court_id, field_label, field_detail, field_type, resource_keys, is_active)
SELECT
    CONCAT('f_', LEFT(MD5(CONCAT(c.id, ':2')), 14), '_2'),
    c.id,
    CASE WHEN c.sport_type = 'Pickleball' THEN 'Sân P2' ELSE 'Sân số 2' END,
    CASE
        WHEN c.sport_type = 'Pickleball' THEN 'Mặt sân Pickleball tiêu chuẩn (Sân 2)'
        ELSE 'Thảm cầu lông tiêu chuẩn (Sân 2)'
    END,
    CASE
        WHEN c.sport_type = 'Pickleball' THEN 'PICKLEBALL'
        ELSE 'BADMINTON'
    END,
    CONCAT(c.id, ':g2'),
    1
FROM courts c
WHERE c.sport_type IN ('Cầu lông', 'Pickleball')
  AND (SELECT COUNT(*) FROM court_fields cf WHERE cf.court_id = c.id) < 2;

-- 4. Đồng bộ tài nguyên vật lý vào court_resources cho toàn bộ resource_keys còn thiếu
INSERT INTO court_resources (id, court_id, name, description)
SELECT
    cf.resource_keys,
    cf.court_id,
    LEFT(CONCAT(c.name, ' - ', cf.field_label), 100),
    cf.field_detail
FROM court_fields cf
JOIN courts c ON c.id = cf.court_id
WHERE cf.resource_keys IS NOT NULL
  AND cf.resource_keys <> ''
  AND cf.resource_keys NOT LIKE '%,%'
  AND NOT EXISTS (SELECT 1 FROM court_resources cr WHERE cr.id = cf.resource_keys);

COMMIT;

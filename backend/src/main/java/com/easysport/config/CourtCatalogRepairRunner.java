package com.easysport.config;

import com.easysport.entity.Court;
import com.easysport.entity.CourtField;
import com.easysport.entity.CourtResource;
import com.easysport.repository.CourtFieldRepository;
import com.easysport.repository.CourtRepository;
import com.easysport.repository.CourtResourceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Đảm bảo toàn bộ sân Cầu lông và Pickleball trong database (kể cả trên Railway khi APP_SEED_DEMO=false)
 * luôn có đầy đủ bản ghi Court, CourtField (sân con) và CourtResource để tra cứu lịch trống và đặt sân.
 * Tự động chuẩn hóa các sân nhập từ catalog (như 54 sân Cầu lông Hà Nội và bảng pickleball_catalog_candidates).
 */
@Component
@Order(20)
public class CourtCatalogRepairRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CourtCatalogRepairRunner.class);

    private record PickleballSeed(
            String id,
            String name,
            String address,
            String district,
            int minPrice,
            int maxPrice
    ) {}

    private static final List<PickleballSeed> HANOI_PICKLEBALL_SEEDS = List.of(
            new PickleballSeed("hn_pb_pickleball_cau_do", "Pickleball Cầu Đơ", "46 Lê Hồng Phong, P. Nguyễn Trãi, Hà Đông, Hà Nội", "Hà Đông", 90000, 220000),
            new PickleballSeed("hn_pb_urban_pickleball_02", "URBAN PICKLEBALL 02", "Thanh Lâm, Mê Linh, Hà Nội", "Mê Linh", 50000, 150000),
            new PickleballSeed("hn_pb_clb_pickleball_1982", "CLB Pickleball 1982", "Cột 68 Phường Minh Khai, Bắc Từ Liêm, Hà Nội", "Bắc Từ Liêm", 80000, 150000),
            new PickleballSeed("hn_pb_aloha_pickleball_club", "ALOHA PICKLEBALL CLUB", "Đường Vũ Lăng, Thanh Trì, Hà Nội", "Thanh Trì", 60000, 180000),
            new PickleballSeed("hn_pb_hoang_chop_pickleball", "Hoàng Chốp Pickleball", "Chung cư Bắc Hà C14 tháp CT1 đường Trung Văn, Nam Từ Liêm, Hà Nội", "Nam Từ Liêm", 100000, 140000),
            new PickleballSeed("hn_pb_ocean_park_pickleball", "Ocean Park Pickleball", "Đường Làng Nghề, Liêu Lỵ, Gia Lâm, Hà Nội", "Gia Lâm", 120000, 180000),
            new PickleballSeed("hn_pb_moc_pickleball", "Mộc Pickleball", "Thôn Đoài, xã Nam Hồng, Đông Anh, Hà Nội", "Đông Anh", 60000, 130000),
            new PickleballSeed("hn_pb_maxping_pickleball", "Maxping Pickleball", "120 Định Công, Phương Liệt, Thanh Xuân, Hà Nội", "Thanh Xuân", 75000, 300000),
            new PickleballSeed("hn_pb_gvm_pickleball", "GVM Pickleball", "199 Đường Ngõ Hồi, Hoàng Liệt, Hoàng Mai, Hà Nội", "Hoàng Mai", 60000, 180000),
            new PickleballSeed("hn_pb_pickleball_vu_loc", "Pickleball Vũ Lộc", "Chung cư Sunshine đường Dương Văn Bé, Hai Bà Trưng, Hà Nội", "Hai Bà Trưng", 100000, 200000),
            new PickleballSeed("hn_pb_city_pickleball_chua_boc", "City Pickleball Chùa Bộc", "Số 1 ngõ 165 Chùa Bộc, Đống Đa, Hà Nội", "Đống Đa", 180000, 300000),
            new PickleballSeed("hn_pb_san_125_hoang_ngan", "Sân 125 Hoàng Ngân", "125 Hoàng Ngân, Trung Hòa, Cầu Giấy, Hà Nội", "Cầu Giấy", 120000, 250000),
            new PickleballSeed("hn_pb_pickleball_house", "Pickleball House", "Đường Cự Khối, phường Cự Khối, Long Biên, Hà Nội", "Long Biên", 80000, 130000),
            new PickleballSeed("hn_pb_pickleball_yen_phuc_ha_dong", "Pickleball Yên Phúc - Hà Đông", "Khu thể thao Yên Phúc, Phúc La, Hà Đông, Hà Nội", "Hà Đông", 100000, 200000),
            new PickleballSeed("hn_pb_pick_512_ngoc_hoi", "Pick 512 Ngọc Hồi", "Ngõ 512 Ngọc Hồi, Văn Điền, Thanh Trì, Hà Nội", "Thanh Trì", 100000, 180000),
            new PickleballSeed("hn_pb_game_on", "Game On Pickleball", "387A Lương Thế Vinh, Nam Từ Liêm, Hà Nội", "Nam Từ Liêm", 75000, 200000),
            new PickleballSeed("hn_pb_vicem_pickleball", "VICEM Pickleball", "Ngõ 1 Phan Đình Giót, Phương Liệt, Thanh Xuân, Hà Nội", "Thanh Xuân", 80000, 180000),
            new PickleballSeed("hn_pb_taydo_pickleball", "Taydo Pickleball", "Khu X2A, Yên Sở, Hoàng Mai, Hà Nội", "Hoàng Mai", 100000, 170000),
            new PickleballSeed("hn_pb_san_pickleball_mai_che_ngoc_vu_6", "Sân Pickleball Mái Che Ngọc Vũ 6", "129 Trương Định, Hai Bà Trưng, Hà Nội", "Hai Bà Trưng", 140000, 250000),
            new PickleballSeed("hn_pb_coco_pickleball_club", "Coco Pickleball Club", "Số 16 ngách 4A/4 Đặng Văn Ngữ, Đống Đa, Hà Nội", "Đống Đa", 120000, 220000),
            new PickleballSeed("hn_pb_baca_pickleball_nguyen_chanh", "Baca Pickleball Nguyễn Chánh", "96 Nguyễn Chánh, Trung Hòa, Cầu Giấy, Hà Nội", "Cầu Giấy", 125000, 250000),
            new PickleballSeed("hn_pb_pickleball_nam_dong", "Pickleball Nam Đồng", "Ngõ 2 Tây Sơn, Quang Trung, Đống Đa, Hà Nội", "Đống Đa", 150000, 250000),
            new PickleballSeed("hn_pb_namtrangpickleball_club", "Namtrang Pickleball Club", "22 Trần Duy Hưng, Trung Hòa, Cầu Giấy, Hà Nội", "Cầu Giấy", 120000, 140000),
            new PickleballSeed("hn_pb_top_pickleball", "Top Pickleball", "Ngõ 14 Hồ Rùa, Phương Liệt, Thanh Xuân, Hà Nội", "Thanh Xuân", 120000, 200000),
            new PickleballSeed("hn_pb_3c_pickleball", "3C Pickleball", "Số 22 Ngõ 339 Minh Khai, Hai Bà Trưng, Hà Nội", "Hai Bà Trưng", 100000, 250000)
    );

    private final CourtRepository courtRepository;
    private final CourtFieldRepository courtFieldRepository;
    private final CourtResourceRepository courtResourceRepository;
    private final JdbcTemplate jdbcTemplate;

    public CourtCatalogRepairRunner(
            CourtRepository courtRepository,
            CourtFieldRepository courtFieldRepository,
            CourtResourceRepository courtResourceRepository,
            @Autowired(required = false) JdbcTemplate jdbcTemplate
    ) {
        this.courtRepository = courtRepository;
        this.courtFieldRepository = courtFieldRepository;
        this.courtResourceRepository = courtResourceRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (courtRepository.count() == 0) {
            return;
        }

        int promoted = promotePickleballCandidatesIfPresent();
        int seeded = ensureMinimumPickleballCatalog();
        int repaired = repairMissingFieldsAndResources();

        if (promoted > 0 || seeded > 0 || repaired > 0) {
            log.info("CourtCatalogRepairRunner completed: promotedPickleball={}, seededPickleball={}, repairedCourts={}",
                    promoted, seeded, repaired);
        }
    }

    private int promotePickleballCandidatesIfPresent() {
        if (jdbcTemplate == null) return 0;
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT id, name, address, district, listed_price_min_vnd, listed_price_max_vnd FROM pickleball_catalog_candidates"
            );
            int added = 0;
            for (Map<String, Object> row : rows) {
                String id = Objects.toString(row.get("id"), "").trim();
                String name = Objects.toString(row.get("name"), "").trim();
                String address = Objects.toString(row.get("address"), "").trim();
                if (id.isEmpty() || name.isEmpty() || courtRepository.existsById(id)) continue;

                String district = Objects.toString(row.get("district"), "").trim();
                int minP = toPositiveInt(row.get("listed_price_min_vnd"), 100_000);
                int maxP = toPositiveInt(row.get("listed_price_max_vnd"), Math.max(minP, 180_000));
                int midP = roundToThousand((minP + maxP) / 2);

                Court c = createCourtEntity(id, name, address, "Hà Nội", district.isEmpty() ? null : district,
                        "Pickleball", true, midP, minP, midP, maxP, "court_pickleball");
                courtRepository.save(c);
                added++;
            }
            return added;
        } catch (Exception ignored) {
            // Bảng pickleball_catalog_candidates không tồn tại (H2 test hoặc DB sạch) -> bỏ qua an toàn
            return 0;
        }
    }

    private int ensureMinimumPickleballCatalog() {
        List<Court> existing = courtRepository.findAll();
        long pickleballCount = existing.stream()
                .filter(c -> c.getSportType() != null && c.getSportType().toLowerCase().contains("pickleball"))
                .count();
        if (pickleballCount > 1) {
            return 0;
        }
        int added = 0;
        for (PickleballSeed s : HANOI_PICKLEBALL_SEEDS) {
            if (courtRepository.existsById(s.id())) continue;
            int minP = s.minPrice();
            int maxP = Math.max(minP, s.maxPrice());
            int midP = roundToThousand((minP + maxP) / 2);
            Court c = createCourtEntity(s.id(), s.name(), s.address(), "Hà Nội", s.district(),
                    "Pickleball", true, midP, minP, midP, maxP, "court_pickleball");
            courtRepository.save(c);
            added++;
        }
        return added;
    }

    public int repairMissingFieldsAndResources() {
        List<Court> courts = courtRepository.findAll();
        int repairedCount = 0;

        for (Court court : courts) {
            boolean courtUpdated = false;
            String sport = court.getSportType() != null ? court.getSportType().trim() : "Bóng đá";
            String sportLower = sport.toLowerCase();

            if (court.getImageResName() == null || court.getImageResName().isBlank()) {
                if (sportLower.contains("cầu lông")) court.setImageResName("court_cau_long");
                else if (sportLower.contains("pickleball")) court.setImageResName("court_pickleball");
                else court.setImageResName("court_thanh_phat");
                courtUpdated = true;
            }
            if (court.getRating() == null || court.getRating() < 0.0) {
                court.setRating(0.0);
                courtUpdated = true;
            }
            // Imported Hanoi venues have no verified roof information.
            if (court.getIndoor() == null && !court.getId().startsWith("hn_l_")) {
                court.setIndoor(sportLower.contains("cầu lông") || sportLower.contains("pickleball"));
                courtUpdated = true;
            }

            List<CourtField> fields = court.getFields();
            boolean hasActiveField = fields != null && fields.stream().anyMatch(f -> Boolean.TRUE.equals(f.getActive()));
            if (!hasActiveField) {
                List<CourtField> generated = buildDefaultFieldsForCourt(court, sportLower);
                if (fields == null) {
                    fields = new ArrayList<>();
                    court.setFields(fields);
                }
                for (CourtField f : generated) {
                    if (!courtFieldRepository.existsById(f.getId())) {
                        fields.add(f);
                        ensureResourceForField(court, f);
                    }
                }
                courtUpdated = true;
                repairedCount++;
            } else {
                for (CourtField f : fields) {
                    if (f.getResourceKeys() == null || f.getResourceKeys().isBlank()) {
                        f.setResourceKeys(court.getId() + ":" + f.getId());
                        courtUpdated = true;
                    }
                    ensureResourceForField(court, f);
                }
            }

            if (courtUpdated) {
                courtRepository.save(court);
            }
        }
        return repairedCount;
    }

    private List<CourtField> buildDefaultFieldsForCourt(Court court, String sportLower) {
        if (sportLower.contains("cầu lông") || sportLower.contains("badminton")) {
            return List.of(
                    new CourtField(makeFieldId(court.getId(), 1), court, "Sân số 1", "Thảm cầu lông tiêu chuẩn (Sân 1)", "BADMINTON", court.getId() + ":g1"),
                    new CourtField(makeFieldId(court.getId(), 2), court, "Sân số 2", "Thảm cầu lông tiêu chuẩn (Sân 2)", "BADMINTON", court.getId() + ":g2")
            );
        }
        if (sportLower.contains("pickleball")) {
            return List.of(
                    new CourtField(makeFieldId(court.getId(), 1), court, "Sân P1", "Mặt sân Pickleball tiêu chuẩn (Sân 1)", "PICKLEBALL", court.getId() + ":g1"),
                    new CourtField(makeFieldId(court.getId(), 2), court, "Sân P2", "Mặt sân Pickleball tiêu chuẩn (Sân 2)", "PICKLEBALL", court.getId() + ":g2")
            );
        }
        return List.of(
                new CourtField(makeFieldId(court.getId(), 1), court, "Sân số 1", "Sân tiêu chuẩn", "5_VS_5", court.getId() + ":g1")
        );
    }

    private void ensureResourceForField(Court court, CourtField field) {
        if (field.getResourceKeys() == null) return;
        for (String key : field.getResourceKeys().split(",")) {
            String trimmed = key.trim();
            if (!trimmed.isEmpty() && !courtResourceRepository.existsById(trimmed)) {
                courtResourceRepository.save(new CourtResource(
                        trimmed,
                        court.getId(),
                        truncate(court.getName() + " - " + field.getLabel(), 100),
                        field.getDetail()
                ));
            }
        }
    }

    private static Court createCourtEntity(
            String id, String name, String address, String city, String district,
            String sportType, boolean indoor, int basePrice, int morning, int afternoon, int evening,
            String imageResName
    ) {
        Court c = new Court(
                truncate(id, 50),
                truncate(name, 150),
                truncate(address, 255),
                4.8,
                12,
                2.0,
                basePrice,
                morning,
                afternoon,
                evening,
                imageResName,
                null,
                null,
                sportType,
                indoor
        );
        c.setCity(city);
        c.setDistrict(district);
        return c;
    }

    private static String makeFieldId(String courtId, int index) {
        String candidate = "f_" + courtId + "_" + index;
        if (candidate.length() <= 50) return candidate;
        String hash = UUID.nameUUIDFromBytes(candidate.getBytes(StandardCharsets.UTF_8))
                .toString().replace("-", "").substring(0, 12);
        return "f_" + hash + "_" + index;
    }

    private static int toPositiveInt(Object val, int fallback) {
        if (val instanceof Number n) {
            int v = n.intValue();
            return v > 0 ? v : fallback;
        }
        return fallback;
    }

    private static int roundToThousand(int value) {
        return Math.max(10_000, ((value + 500) / 1000) * 1000);
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max);
    }
}

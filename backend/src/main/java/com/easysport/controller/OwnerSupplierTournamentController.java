package com.easysport.controller;

import com.easysport.dto.ApiResponse;
import com.easysport.entity.Court;
import com.easysport.entity.InventoryItem;
import com.easysport.entity.InventoryTransaction;
import com.easysport.entity.Supplier;
import com.easysport.entity.Tournament;
import com.easysport.entity.TournamentMatch;
import com.easysport.entity.TournamentTeam;
import com.easysport.entity.User;
import com.easysport.repository.CourtRepository;
import com.easysport.repository.InventoryItemRepository;
import com.easysport.repository.InventoryTransactionRepository;
import com.easysport.repository.SupplierRepository;
import com.easysport.repository.TournamentMatchRepository;
import com.easysport.repository.TournamentRepository;
import com.easysport.repository.TournamentTeamRepository;
import com.easysport.service.AuthService;
import com.easysport.service.BookingRules;
import com.easysport.service.NotificationService;
import com.easysport.service.TournamentScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/owner")
public class OwnerSupplierTournamentController {

    private static final DateTimeFormatter LOCAL_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
    private static final DateTimeFormatter SPACE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AuthService authService;
    private final SupplierRepository supplierRepository;
    private final TournamentRepository tournamentRepository;
    private final TournamentTeamRepository tournamentTeamRepository;
    private final CourtRepository courtRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryTransactionRepository inventoryTransactionRepository;
    private final Clock clock;

    @Autowired(required = false)
    private NotificationService notificationService;

    @Autowired(required = false)
    private TournamentScheduleService tournamentScheduleService;

    @Autowired(required = false)
    private TournamentMatchRepository tournamentMatchRepository;

    public OwnerSupplierTournamentController(
            AuthService authService,
            SupplierRepository supplierRepository,
            TournamentRepository tournamentRepository,
            TournamentTeamRepository tournamentTeamRepository,
            CourtRepository courtRepository,
            InventoryItemRepository inventoryItemRepository,
            InventoryTransactionRepository inventoryTransactionRepository,
            Clock clock
    ) {
        this.authService = authService;
        this.supplierRepository = supplierRepository;
        this.tournamentRepository = tournamentRepository;
        this.tournamentTeamRepository = tournamentTeamRepository;
        this.courtRepository = courtRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.clock = clock;
    }

    private User requireOwner(String authHeader) {
        User user = authService.authenticate(authHeader);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Phiên đăng nhập đã hết hạn.");
        }
        String role = user.getRole() != null ? user.getRole().toUpperCase() : "USER";
        if (!role.equals("OWNER")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tài khoản không có quyền Chủ sân.");
        }
        return user;
    }

    // =========================================================================
    // 1. QUẢN LÝ NHÀ CUNG CẤP (SUPPLIERS) — ĐỒNG BỘ 2 CHIỀU VỚI KHO & NHẬP HÀNG
    // =========================================================================

    private void ensureSeedSuppliers(List<InventoryItem> allItems) {
        List<Supplier> existing = supplierRepository.findAll();
        Set<String> existingNamesLower = existing.stream()
                .map(s -> s.getName() != null ? s.getName().trim().toLowerCase() : "")
                .collect(Collectors.toSet());

        List<Supplier> toSave = new ArrayList<>();

        if (existing.isEmpty()) {
            List<Supplier> defaults = List.of(
                    new Supplier(
                            "sup_drink_01",
                            "Đại lý Nước giải khát Hoàng Gia",
                            "0903 456 789",
                            "hoanggia.beverage@gmail.com",
                            "128 Giải Phóng, Hai Bà Trưng, Hà Nội",
                            "DRINK",
                            "Chuyên cung cấp Revive, Aquafina, Redbull, nước khoáng thùng giá sỉ. Giao hàng sáng 7h."
                    ),
                    new Supplier(
                            "sup_gear_02",
                            "Công ty Dụng cụ Thể thao Đông Á",
                            "0912 888 345",
                            "sales@dongasport.vn",
                            "45 Nguyễn Trãi, Thanh Xuân, Hà Nội",
                            "GEAR",
                            "Cung cấp bóng Động Lực, ống cầu lông Yonex/Thành Công, vợt Pickleball, áo bib."
                    ),
                    new Supplier(
                            "sup_equip_03",
                            "Vật tư & Phụ kiện Sân cỏ Minh Phát",
                            "0987 222 616",
                            "minhphat.sport@gmail.com",
                            "89 Lê Văn Lương, Cầu Giấy, Hà Nội",
                            "EQUIPMENT",
                            "Lưới khung thành, lưới cầu lông, băng keo thể thao, khăn lạnh và vật tư bảo trì sân."
                    )
            );
            toSave.addAll(defaults);
            for (Supplier d : defaults) {
                existingNamesLower.add(d.getName().toLowerCase());
            }
        }

        // Đồng bộ tự động các tên NCC đang có trên mặt hàng kho nhưng chưa có trong danh mục suppliers
        for (InventoryItem item : allItems) {
            String supName = item.getSupplierName() != null ? item.getSupplierName().trim() : "";
            if (!supName.isEmpty() && !existingNamesLower.contains(supName.toLowerCase())) {
                String cat = item.getCategory() != null ? item.getCategory().toUpperCase() : "MIXED";
                if (!cat.equals("DRINK") && !cat.equals("EQUIPMENT")) cat = "GEAR";
                Supplier synced = new Supplier(
                        "sup_" + UUID.randomUUID().toString().substring(0, 8),
                        supName,
                        "",
                        "",
                        "",
                        cat,
                        "Tự động đồng bộ từ mặt hàng trong kho."
                );
                toSave.add(synced);
                existingNamesLower.add(supName.toLowerCase());
            }
        }

        if (!toSave.isEmpty()) {
            supplierRepository.saveAll(toSave);
        }

        // Gán NCC mặc định cho các mặt hàng chưa có NCC để số liệu kho & NCC liên kết chặt chẽ
        boolean updatedItems = false;
        for (InventoryItem item : allItems) {
            if (item.getSupplierName() == null || item.getSupplierName().isBlank()) {
                String cat = item.getCategory() != null ? item.getCategory().toUpperCase() : "";
                if ("DRINK".equals(cat)) {
                    item.setSupplierName("Đại lý Nước giải khát Hoàng Gia");
                } else if ("ACCESSORY".equals(cat)) {
                    item.setSupplierName("Vật tư & Phụ kiện Sân cỏ Minh Phát");
                } else {
                    item.setSupplierName("Công ty Dụng cụ Thể thao Đông Á");
                }
                updatedItems = true;
            }
        }
        if (updatedItems) {
            inventoryItemRepository.saveAll(allItems);
        }
    }

    private Map<String, Object> toSupplierMap(
            Supplier s,
            List<InventoryItem> allItems,
            List<InventoryTransaction> allImports,
            Map<String, String> courtNameById
    ) {
        String sNameLower = s.getName() != null ? s.getName().trim().toLowerCase() : "";
        List<InventoryItem> matchedItems = new ArrayList<>();
        Set<String> matchedItemIds = new HashSet<>();

        if (!sNameLower.isEmpty()) {
            for (InventoryItem item : allItems) {
                if (item.getSupplierName() != null && !item.getSupplierName().isBlank()) {
                    String itemSup = item.getSupplierName().trim().toLowerCase();
                    if (itemSup.equals(sNameLower) || itemSup.contains(sNameLower) || sNameLower.contains(itemSup)) {
                        matchedItems.add(item);
                        matchedItemIds.add(item.getId());
                    }
                }
            }
        }

        List<InventoryTransaction> matchedImports = new ArrayList<>();
        long totalImportSpend = 0L;
        int totalImportedUnits = 0;
        LocalDateTime lastImportDt = null;

        for (InventoryTransaction tx : allImports) {
            boolean matchesItem = matchedItemIds.contains(tx.getItemId());
            boolean matchesNote = !sNameLower.isEmpty() && tx.getNote() != null
                    && tx.getNote().toLowerCase().contains(sNameLower);
            if (matchesItem || matchesNote) {
                matchedImports.add(tx);
                int qty = Math.max(0, tx.getQuantityDelta() != null ? tx.getQuantityDelta() : 0);
                int cost = Math.max(0, tx.getUnitCost() != null ? tx.getUnitCost() : 0);
                totalImportedUnits += qty;
                totalImportSpend += (long) qty * cost;
                if (tx.getCreatedAt() != null && (lastImportDt == null || tx.getCreatedAt().isAfter(lastImportDt))) {
                    lastImportDt = tx.getCreatedAt();
                }
            }
        }

        matchedImports.sort((a, b) -> {
            LocalDateTime ta = a.getCreatedAt();
            LocalDateTime tb = b.getCreatedAt();
            if (ta == null && tb == null) return 0;
            if (ta == null) return 1;
            if (tb == null) return -1;
            return tb.compareTo(ta);
        });

        List<Map<String, Object>> linkedItemsJson = matchedItems.stream().map(it -> {
            Map<String, Object> im = new LinkedHashMap<>();
            im.put("id", it.getId());
            im.put("name", it.getName());
            im.put("courtId", it.getCourtId());
            im.put("courtName", courtNameById.getOrDefault(it.getCourtId(), it.getCourtId()));
            im.put("unit", it.getUnit());
            im.put("importPrice", it.getImportPrice() != null ? it.getImportPrice() : 0);
            im.put("stockQuantity", it.getStockQuantity() != null ? it.getStockQuantity() : 0);
            int alert = it.getMinAlertThreshold() != null ? it.getMinAlertThreshold() : 10;
            int qty = it.getStockQuantity() != null ? it.getStockQuantity() : 0;
            im.put("lowStock", qty <= alert);
            return im;
        }).collect(Collectors.toList());

        List<Map<String, Object>> recentImportsJson = matchedImports.stream().limit(12).map(tx -> {
            int qty = Math.max(0, tx.getQuantityDelta() != null ? tx.getQuantityDelta() : 0);
            int cost = Math.max(0, tx.getUnitCost() != null ? tx.getUnitCost() : 0);
            Map<String, Object> tm = new LinkedHashMap<>();
            tm.put("id", tx.getId());
            tm.put("itemId", tx.getItemId());
            tm.put("itemName", tx.getItemName());
            tm.put("quantityDelta", qty);
            tm.put("unitCost", cost);
            tm.put("totalCost", (long) qty * cost);
            tm.put("note", tx.getNote() != null ? tx.getNote() : "");
            tm.put("createdBy", tx.getCreatedBy() != null ? tx.getCreatedBy() : "");
            tm.put("createdAt", tx.getCreatedAt() != null ? tx.getCreatedAt().format(DISPLAY_FMT) : "");
            return tm;
        }).collect(Collectors.toList());

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getId());
        m.put("name", s.getName());
        m.put("phone", s.getPhone() != null ? s.getPhone() : "");
        m.put("email", s.getEmail() != null ? s.getEmail() : "");
        m.put("address", s.getAddress() != null ? s.getAddress() : "");
        m.put("category", s.getCategory() != null ? s.getCategory() : "MIXED");
        m.put("notes", s.getNotes() != null ? s.getNotes() : "");
        m.put("active", Boolean.TRUE.equals(s.getActive()));
        m.put("linkedItemsCount", matchedItems.size());
        m.put("importOrderCount", matchedImports.size());
        m.put("totalImportSpend", totalImportSpend);
        m.put("totalImportedUnits", totalImportedUnits);
        m.put("lastImportAt", lastImportDt != null ? lastImportDt.format(DISPLAY_FMT) : "");
        m.put("linkedItems", linkedItemsJson);
        m.put("recentImports", recentImportsJson);
        return m;
    }

    private Map<String, String> buildCourtNameMap() {
        Map<String, String> map = new HashMap<>();
        for (Court c : courtRepository.findAll()) {
            map.put(c.getId(), c.getName());
        }
        return map;
    }

    private List<InventoryTransaction> loadAllImportTransactions() {
        return inventoryTransactionRepository.findAll().stream()
                .filter(tx -> "IMPORT".equalsIgnoreCase(tx.getType()))
                .collect(Collectors.toList());
    }

    @GetMapping("/suppliers")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getSuppliers(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        requireOwner(authHeader);
        List<InventoryItem> allItems = inventoryItemRepository.findAll();
        ensureSeedSuppliers(allItems);
        List<Supplier> list = supplierRepository.findAllByOrderByCreatedAtDesc();
        List<InventoryTransaction> allImports = loadAllImportTransactions();
        Map<String, String> courtNames = buildCourtNameMap();

        List<Map<String, Object>> result = list.stream()
                .map(s -> toSupplierMap(s, allItems, allImports, courtNames))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Tải danh sách nhà cung cấp thành công", result));
    }

    @PostMapping("/suppliers")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createSupplier(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Map<String, Object> body
    ) {
        requireOwner(authHeader);
        String name = str(body.get("name"));
        if (name.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng nhập tên nhà cung cấp.");
        }
        Supplier s = new Supplier(
                "sup_" + UUID.randomUUID().toString().substring(0, 8),
                name,
                str(body.get("phone")),
                str(body.get("email")),
                str(body.get("address")),
                strOrDefault(body.get("category"), "MIXED"),
                str(body.get("notes"))
        );
        if (body.containsKey("active")) {
            s.setActive(Boolean.TRUE.equals(body.get("active")));
        }
        supplierRepository.save(s);
        return ResponseEntity.ok(ApiResponse.success(
                "Đã thêm nhà cung cấp mới",
                toSupplierMap(s, inventoryItemRepository.findAll(), loadAllImportTransactions(), buildCourtNameMap())
        ));
    }

    @PutMapping("/suppliers/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateSupplier(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @RequestBody Map<String, Object> body
    ) {
        requireOwner(authHeader);
        Supplier s = supplierRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy nhà cung cấp."));
        String name = str(body.get("name"));
        if (name.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên nhà cung cấp không được để trống.");
        }
        String oldName = s.getName() != null ? s.getName().trim() : "";
        s.setName(name);
        s.setPhone(str(body.get("phone")));
        s.setEmail(str(body.get("email")));
        s.setAddress(str(body.get("address")));
        s.setCategory(strOrDefault(body.get("category"), "MIXED"));
        s.setNotes(str(body.get("notes")));
        if (body.containsKey("active")) {
            s.setActive(Boolean.TRUE.equals(body.get("active")));
        }
        supplierRepository.save(s);

        List<InventoryItem> allItems = inventoryItemRepository.findAll();
        if (!oldName.isEmpty() && !oldName.equalsIgnoreCase(name)) {
            boolean changed = false;
            for (InventoryItem it : allItems) {
                if (it.getSupplierName() != null && it.getSupplierName().trim().equalsIgnoreCase(oldName)) {
                    it.setSupplierName(name);
                    changed = true;
                }
            }
            if (changed) {
                inventoryItemRepository.saveAll(allItems);
            }
        }

        return ResponseEntity.ok(ApiResponse.success(
                "Đã cập nhật nhà cung cấp",
                toSupplierMap(s, allItems, loadAllImportTransactions(), buildCourtNameMap())
        ));
    }

    @DeleteMapping("/suppliers/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteSupplier(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id
    ) {
        requireOwner(authHeader);
        Supplier s = supplierRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy nhà cung cấp."));
        supplierRepository.delete(s);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa nhà cung cấp", Map.of("id", id)));
    }

    // =========================================================================
    // 2. QUẢN LÝ GIẢI ĐẤU (TOURNAMENTS)
    // =========================================================================

    private Map<String, Object> toTournamentMap(Tournament t, LocalDateTime now) {
        String status;
        if (t.getEndsAt() != null && now.isAfter(t.getEndsAt())) {
            status = "ENDED";
        } else if (t.getStartsAt() != null && !now.isBefore(t.getStartsAt())) {
            status = "ONGOING";
        } else {
            status = "UPCOMING";
        }

        String startsAtIso = t.getStartsAt() != null
                ? t.getStartsAt().atZone(BookingRules.ZONE).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                : "";
        String endsAtIso = t.getEndsAt() != null
                ? t.getEndsAt().atZone(BookingRules.ZONE).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                : "";

        List<TournamentTeam> teams = tournamentTeamRepository.findByTournamentIdOrderByCreatedAtAsc(t.getId());
        int paidCount = (int) teams.stream().filter(tm -> Boolean.TRUE.equals(tm.getFeePaid())).count();
        int entryFeeVal = t.getEntryFee() != null ? t.getEntryFee() : 0;
        long collectedFee = (long) paidCount * entryFeeVal;
        List<Map<String, Object>> teamsJson = teams.stream().map(tm -> {
            Map<String, Object> tmMap = new LinkedHashMap<>();
            tmMap.put("id", tm.getId());
            tmMap.put("teamName", tm.getTeamName());
            tmMap.put("captainName", tm.getCaptainName() != null ? tm.getCaptainName() : "");
            tmMap.put("captainPhone", tm.getCaptainPhone() != null ? tm.getCaptainPhone() : "");
            tmMap.put("feePaid", Boolean.TRUE.equals(tm.getFeePaid()));
            tmMap.put("checkedIn", Boolean.TRUE.equals(tm.getCheckedIn()));
            tmMap.put("groupName", tm.getGroupName() != null ? tm.getGroupName() : "");
            tmMap.put("note", tm.getNote() != null ? tm.getNote() : "");
            return tmMap;
        }).collect(Collectors.toList());

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getId());
        m.put("title", t.getTitle());
        m.put("courtId", t.getCourt() != null ? t.getCourt().getId() : "");
        m.put("courtName", t.getCourt() != null ? t.getCourt().getName() : "");
        m.put("address", t.getCourt() != null ? t.getCourt().getAddress() : "");
        m.put("startsAt", startsAtIso);
        m.put("endsAt", endsAtIso);
        m.put("startsAtLocal", t.getStartsAt() != null ? t.getStartsAt().format(LOCAL_FMT) : "");
        m.put("endsAtLocal", t.getEndsAt() != null ? t.getEndsAt().format(LOCAL_FMT) : "");
        m.put("maxTeams", t.getMaxTeams() != null ? t.getMaxTeams() : 8);
        m.put("entryFee", entryFeeVal);
        m.put("prizePool", t.getPrizePool() != null ? t.getPrizePool() : "");
        m.put("contactPhone", t.getContactPhone() != null ? t.getContactPhone() : "");
        m.put("description", t.getDescription() != null ? t.getDescription() : "");
        m.put("sportType", t.getSportType() != null && !t.getSportType().isBlank() ? t.getSportType() : "FOOTBALL");
        m.put("formatType", t.getFormatType() != null && !t.getFormatType().isBlank() ? t.getFormatType() : "KNOCKOUT");
        m.put("registeredTeamsCount", teams.size());
        m.put("paidTeamsCount", paidCount);
        m.put("collectedFee", collectedFee);
        m.put("teams", teamsJson);
        if (tournamentScheduleService != null) {
            Map<String, Object> sched = tournamentScheduleService.buildSchedulePayload(t, teams);
            m.putAll(sched);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> matchList = (List<Map<String, Object>>) sched.getOrDefault("matches", Collections.emptyList());
            String champ = String.valueOf(sched.getOrDefault("championName", ""));
            if (!champ.isBlank()) {
                status = "ENDED";
            } else if (!matchList.isEmpty()) {
                boolean anyFinished = matchList.stream().anyMatch(mm -> "FINISHED".equalsIgnoreCase(String.valueOf(mm.get("status"))));
                if (anyFinished && "UPCOMING".equals(status)) {
                    status = "ONGOING";
                }
            }
        } else {
            m.put("matches", Collections.emptyList());
            m.put("standings", Collections.emptyList());
            m.put("championName", "");
            m.put("runnerUpName", "");
        }
        m.put("status", status);
        m.put("isDemo", Boolean.TRUE.equals(t.getIsDemo()));
        return m;
    }

    @GetMapping("/tournaments")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getOwnerTournaments(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        requireOwner(authHeader);
        LocalDateTime now = LocalDateTime.now(clock);
        List<Tournament> list = tournamentRepository.findAllWithCourtOrderByStartsAtDesc();
        List<Map<String, Object>> result = list.stream()
                .map(t -> toTournamentMap(t, now))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Tải danh sách giải đấu thành công", result));
    }

    @PostMapping("/tournaments")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createTournament(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Map<String, Object> body
    ) {
        requireOwner(authHeader);
        String title = str(body.get("title"));
        String courtId = str(body.get("courtId"));
        if (title.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng nhập tên giải đấu.");
        }
        Court court = courtRepository.findById(courtId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng chọn cơ sở sân hợp lệ."));

        LocalDateTime startsAt = parseDateTime(str(body.get("startsAt")));
        LocalDateTime endsAt = parseDateTime(str(body.get("endsAt")));
        if (startsAt == null || endsAt == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Định dạng ngày giờ không hợp lệ (dùng yyyy-MM-ddTHH:mm).");
        }
        if (!endsAt.isAfter(startsAt)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thời gian kết thúc phải sau thời gian bắt đầu.");
        }

        int maxTeams = parseInt(body.get("maxTeams"), 8);
        if (maxTeams < 2 || maxTeams > 128) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Số đội tham gia tối đa phải từ 2 đến 128.");
        }
        int entryFee = Math.max(0, parseInt(body.get("entryFee"), 0));

        Tournament t = new Tournament(
                "tour_" + UUID.randomUUID().toString().substring(0, 8),
                court,
                title,
                startsAt,
                endsAt,
                maxTeams,
                false
        );
        t.setEntryFee(entryFee);
        t.setPrizePool(str(body.get("prizePool")));
        t.setContactPhone(str(body.get("contactPhone")));
        t.setDescription(str(body.get("description")));
        t.setSportType(strOrDefault(body.get("sportType"), "FOOTBALL"));
        t.setFormatType(strOrDefault(body.get("formatType"), "KNOCKOUT"));
        tournamentRepository.save(t);
        if (notificationService != null) {
            notificationService.notifyTournamentForAllUsers(t);
        }

        return ResponseEntity.ok(ApiResponse.success("Đã tạo giải đấu mới thành công", toTournamentMap(t, LocalDateTime.now(clock))));
    }

    @PutMapping("/tournaments/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateTournament(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @RequestBody Map<String, Object> body
    ) {
        requireOwner(authHeader);
        Tournament t = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giải đấu."));

        String title = str(body.get("title"));
        String courtId = str(body.get("courtId"));
        if (title.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên giải đấu không được để trống.");
        }
        Court court = courtRepository.findById(courtId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cơ sở sân không hợp lệ."));

        LocalDateTime startsAt = parseDateTime(str(body.get("startsAt")));
        LocalDateTime endsAt = parseDateTime(str(body.get("endsAt")));
        if (startsAt == null || endsAt == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Định dạng ngày giờ không hợp lệ.");
        }
        if (!endsAt.isAfter(startsAt)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thời gian kết thúc phải sau thời gian bắt đầu.");
        }

        int maxTeams = parseInt(body.get("maxTeams"), 8);
        if (maxTeams < 2 || maxTeams > 128) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Số đội tham gia tối đa phải từ 2 đến 128.");
        }
        int entryFee = Math.max(0, parseInt(body.get("entryFee"), 0));

        t.setTitle(title);
        t.setCourt(court);
        t.setStartsAt(startsAt);
        t.setEndsAt(endsAt);
        t.setMaxTeams(maxTeams);
        t.setEntryFee(entryFee);
        t.setPrizePool(str(body.get("prizePool")));
        t.setContactPhone(str(body.get("contactPhone")));
        t.setDescription(str(body.get("description")));
        t.setSportType(strOrDefault(body.get("sportType"), "FOOTBALL"));
        t.setFormatType(strOrDefault(body.get("formatType"), "KNOCKOUT"));
        tournamentRepository.save(t);

        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật giải đấu", toTournamentMap(t, LocalDateTime.now(clock))));
    }

    @DeleteMapping("/tournaments/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteTournament(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id
    ) {
        requireOwner(authHeader);
        Tournament t = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giải đấu."));
        if (tournamentMatchRepository != null) {
            tournamentMatchRepository.deleteByTournamentId(id);
        }
        tournamentTeamRepository.deleteByTournamentId(id);
        tournamentRepository.delete(t);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa giải đấu", Map.of("id", id)));
    }

    @PostMapping("/tournaments/{id}/teams")
    public ResponseEntity<ApiResponse<Map<String, Object>>> addTournamentTeam(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @RequestBody Map<String, Object> body
    ) {
        requireOwner(authHeader);
        Tournament t = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giải đấu."));
        String teamName = str(body.get("teamName"));
        if (teamName.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng nhập tên đội tham gia.");
        }
        List<TournamentTeam> existing = tournamentTeamRepository.findByTournamentIdOrderByCreatedAtAsc(id);
        int maxTeams = t.getMaxTeams() != null ? t.getMaxTeams() : 8;
        if (existing.size() >= maxTeams) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Giải đấu đã đủ số lượng " + maxTeams + " đội tối đa.");
        }
        TournamentTeam team = new TournamentTeam(
                "team_" + UUID.randomUUID().toString().substring(0, 8),
                id,
                teamName,
                str(body.get("captainName")),
                str(body.get("captainPhone")),
                Boolean.TRUE.equals(body.get("feePaid")),
                str(body.get("note"))
        );
        tournamentTeamRepository.save(team);
        return ResponseEntity.ok(ApiResponse.success("Đã thêm đội vào giải đấu", toTournamentMap(t, LocalDateTime.now(clock))));
    }

    @PatchMapping("/tournaments/{id}/teams/{teamId}/toggle-fee")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleTeamFee(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @PathVariable String teamId
    ) {
        requireOwner(authHeader);
        Tournament t = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giải đấu."));
        TournamentTeam team = tournamentTeamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đội."));
        team.setFeePaid(!Boolean.TRUE.equals(team.getFeePaid()));
        tournamentTeamRepository.save(team);
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật trạng thái lệ phí", toTournamentMap(t, LocalDateTime.now(clock))));
    }

    @DeleteMapping("/tournaments/{id}/teams/{teamId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteTournamentTeam(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @PathVariable String teamId
    ) {
        requireOwner(authHeader);
        Tournament t = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giải đấu."));
        tournamentTeamRepository.deleteById(teamId);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa đội khỏi giải đấu", toTournamentMap(t, LocalDateTime.now(clock))));
    }

    @PostMapping("/tournaments/{id}/generate-schedule")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateSchedule(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id
    ) {
        requireOwner(authHeader);
        Tournament t = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giải đấu."));
        if (tournamentScheduleService == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Chức năng lịch thi đấu chưa sẵn sàng.");
        }
        tournamentScheduleService.generateSchedule(t);
        notifyTournamentMatchSchedule(t);
        return ResponseEntity.ok(ApiResponse.success("Đã bốc thăm & tạo lịch thi đấu thành công", toTournamentMap(t, LocalDateTime.now(clock))));
    }

    @PostMapping("/tournaments/{id}/advance-knockout")
    public ResponseEntity<ApiResponse<Map<String, Object>>> advanceToKnockout(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id
    ) {
        requireOwner(authHeader);
        Tournament t = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giải đấu."));
        if (tournamentScheduleService == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Chức năng lịch thi đấu chưa sẵn sàng.");
        }
        tournamentScheduleService.advanceToKnockout(t);
        notifyTournamentMatchSchedule(t);
        return ResponseEntity.ok(ApiResponse.success("Đã chốt vòng bảng & tạo nhánh loại trực tiếp", toTournamentMap(t, LocalDateTime.now(clock))));
    }

    private void notifyTournamentMatchSchedule(Tournament tournament) {
        if (notificationService == null || tournamentMatchRepository == null) return;
        List<TournamentTeam> teams = tournamentTeamRepository.findByTournamentIdOrderByCreatedAtAsc(tournament.getId());
        List<TournamentMatch> matches = tournamentMatchRepository.findByTournamentIdOrderByMatchOrderAsc(tournament.getId());
        notificationService.notifyTournamentMatchesForParticipants(tournament, teams, matches);
    }

    @PatchMapping("/tournaments/{id}/matches/{matchId}/score")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateMatchScore(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String id,
            @PathVariable String matchId,
            @RequestBody Map<String, Object> body
    ) {
        requireOwner(authHeader);
        Tournament t = tournamentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giải đấu."));
        if (tournamentScheduleService == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Chức năng lịch thi đấu chưa sẵn sàng.");
        }
        int homeScore = parseInt(body.get("homeScore"), 0);
        int awayScore = parseInt(body.get("awayScore"), 0);
        tournamentScheduleService.updateMatchScore(id, matchId, homeScore, awayScore);
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật tỉ số trận đấu", toTournamentMap(t, LocalDateTime.now(clock))));
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private static String str(Object obj) {
        return obj == null ? "" : obj.toString().trim();
    }

    private static String strOrDefault(Object obj, String def) {
        String s = str(obj);
        return s.isEmpty() ? def : s;
    }

    private static int parseInt(Object obj, int def) {
        if (obj == null) return def;
        if (obj instanceof Number n) return n.intValue();
        try {
            return Integer.parseInt(obj.toString().trim());
        } catch (Exception e) {
            return def;
        }
    }

    private static LocalDateTime parseDateTime(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return OffsetDateTime.parse(raw).atZoneSameInstant(BookingRules.ZONE).toLocalDateTime();
        } catch (Exception ignored) {}
        try {
            return LocalDateTime.parse(raw);
        } catch (Exception ignored) {}
        try {
            return LocalDateTime.parse(raw, LOCAL_FMT);
        } catch (Exception ignored) {}
        try {
            return LocalDateTime.parse(raw, SPACE_FMT);
        } catch (Exception ignored) {}
        return null;
    }
}

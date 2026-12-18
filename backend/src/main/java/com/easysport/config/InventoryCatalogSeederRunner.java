package com.easysport.config;

import com.easysport.entity.Court;
import com.easysport.entity.InventoryItem;
import com.easysport.repository.CourtRepository;
import com.easysport.repository.InventoryItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Ensures every branch/court in the database has the full baseline POS inventory catalog
 * (drinks, equipment, accessories with local product photos) after courts are initialized.
 */
@Component
@Order(30)
public class InventoryCatalogSeederRunner implements CommandLineRunner {

    private final CourtRepository courtRepository;
    private final InventoryItemRepository inventoryItemRepository;

    public InventoryCatalogSeederRunner(
            CourtRepository courtRepository,
            @Autowired(required = false) InventoryItemRepository inventoryItemRepository
    ) {
        this.courtRepository = courtRepository;
        this.inventoryItemRepository = inventoryItemRepository;
    }

    private record SeedTemplate(
            String name,
            String category,
            String unit,
            int importPrice,
            int sellPrice,
            int defaultStock,
            int minAlert,
            String sku,
            String barcode,
            String supplier,
            String imageUrl
    ) {}

    private static final List<SeedTemplate> BASE_CATALOG = List.of(
            new SeedTemplate("Revive chanh muối", "DRINK", "chai", 8500, 15000, 36, 10,
                    "REV-330", "8934588012112", "Đại lý Nước Minh Anh", "/uploads/inventory/revive.jpg"),
            new SeedTemplate("Nước khoáng 500ml", "DRINK", "chai", 4000, 10000, 60, 15,
                    "WTR-500", "8935049500112", "Đại lý Nước Minh Anh", "/uploads/inventory/water.jpg"),
            new SeedTemplate("Redbull tăng lực", "DRINK", "lon", 11000, 20000, 24, 8,
                    "RDB-250", "8850228000105", "Đại lý Nước Minh Anh", "/uploads/inventory/redbull.jpg"),
            new SeedTemplate("Nước cam ép Twister", "DRINK", "chai", 9000, 16000, 30, 10,
                    "JCE-350", "8934588062117", "Đại lý Nước Minh Anh", "/uploads/inventory/juice.jpg"),
            new SeedTemplate("Thuê bộ áo bib (14c)", "EQUIPMENT", "bộ", 150000, 50000, 8, 2,
                    "BIB-14", "8936001100014", "Động Lực Sport", "/uploads/inventory/bib.jpg"),
            new SeedTemplate("Bóng đá số 5 Động Lực", "EQUIPMENT", "quả", 320000, 30000, 10, 3,
                    "BALL-05", "8936001100055", "Động Lực Sport", "/uploads/inventory/ball.jpg"),
            new SeedTemplate("Tất bóng đá chống trơn", "ACCESSORY", "đôi", 25000, 45000, 20, 5,
                    "SCK-01", "8936001100099", "Động Lực Sport", "/uploads/inventory/socks.jpg")
    );

    @Override
    public void run(String... args) {
        if (inventoryItemRepository == null) return;
        List<Court> allCourts = courtRepository.findAll();
        if (allCourts.isEmpty()) return;

        int createdCount = 0;
        int fixedSkuCount = 0;
        LocalDateTime now = LocalDateTime.now();

        for (Court court : allCourts) {
            // Include soft-deleted products so restarts cannot recreate stock removed by the owner.
            List<InventoryItem> existing = inventoryItemRepository.findByCourtId(court.getId());
            for (InventoryItem it : existing) {
                String nm = it.getName() != null ? it.getName().trim().toLowerCase() : "";
                // Repair socks SKU if previously mis-tagged as BALL-05
                if (nm.contains("tất") && "BALL-05".equalsIgnoreCase(it.getSku())) {
                    it.setSku("SCK-01");
                    it.setBarcode("8936001100099");
                    inventoryItemRepository.save(it);
                    fixedSkuCount++;
                }
            }

            for (SeedTemplate tpl : BASE_CATALOG) {
                InventoryItem previous = existing.stream().filter(it ->
                        tpl.sku().equalsIgnoreCase(it.getSku()) ||
                        (it.getName() != null && tpl.name().equalsIgnoreCase(it.getName().trim())))
                        .findFirst().orElse(null);
                if (previous != null) {
                    if (Boolean.TRUE.equals(previous.getActive()) &&
                            (previous.getImageUrl() == null || previous.getImageUrl().isBlank())) {
                        previous.setImageUrl(tpl.imageUrl());
                        inventoryItemRepository.save(previous);
                    }
                    continue;
                }
                InventoryItem item = new InventoryItem(
                        "inv_" + UUID.randomUUID().toString().substring(0, 8),
                        court.getId(),
                        court.getName(),
                        tpl.name(),
                        tpl.category(),
                        tpl.unit(),
                        tpl.importPrice(),
                        tpl.sellPrice(),
                        tpl.defaultStock(),
                        tpl.minAlert()
                );
                item.setSku(tpl.sku());
                item.setBarcode(tpl.barcode());
                item.setSupplierName(tpl.supplier());
                item.setImageUrl(tpl.imageUrl());
                item.setUpdatedAt(now);
                inventoryItemRepository.save(item);
                createdCount++;
            }
        }
        if (createdCount > 0 || fixedSkuCount > 0) {
            System.out.println(">>> InventoryCatalogSeederRunner: Đã bổ sung " + createdCount
                    + " mặt hàng cho " + allCourts.size() + " chi nhánh (sửa " + fixedSkuCount + " SKU).");
        }
    }
}

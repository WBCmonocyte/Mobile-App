package com.easysport;

import com.easysport.config.InventoryCatalogSeederRunner;
import com.easysport.entity.Court;
import com.easysport.entity.InventoryItem;
import com.easysport.repository.CourtRepository;
import com.easysport.repository.InventoryItemRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InventoryCatalogSeederRunnerTest {
    @Test
    void restartPreservesDeletedAndRenamedProductsAndOnlyFillsMissingPhotos() {
        var courts = mock(CourtRepository.class);
        var inventory = mock(InventoryItemRepository.class);
        var court = new Court();
        court.setId("court");
        when(courts.findAll()).thenReturn(List.of(court));
        var items = new ArrayList<InventoryItem>();
        when(inventory.findByCourtId("court")).thenAnswer(call -> List.copyOf(items));
        when(inventory.save(any())).thenAnswer(call -> {
            InventoryItem item = call.getArgument(0);
            if (!items.contains(item)) items.add(item);
            return item;
        });
        var runner = new InventoryCatalogSeederRunner(courts, inventory);
        runner.run();
        int size = items.size();
        items.get(0).setActive(false);
        items.get(1).setName("Custom");
        items.get(1).setImageUrl("/custom.jpg");
        String photo = items.get(2).getImageUrl();
        items.get(2).setImageUrl(null);
        runner.run();
        assertEquals(size, items.size());
        assertFalse(items.get(0).getActive());
        assertEquals("/custom.jpg", items.get(1).getImageUrl());
        assertEquals(photo, items.get(2).getImageUrl());
    }
}

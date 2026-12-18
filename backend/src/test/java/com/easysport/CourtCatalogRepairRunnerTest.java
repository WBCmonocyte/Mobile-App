package com.easysport;

import com.easysport.config.CourtCatalogRepairRunner;
import com.easysport.entity.Court;
import com.easysport.repository.CourtFieldRepository;
import com.easysport.repository.CourtRepository;
import com.easysport.repository.CourtResourceRepository;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CourtCatalogRepairRunnerTest {
    @Test
    void importedCourtKeepsUnknownRoofAndNoReviewsAfterRestart() {
        Court court = new Court();
        court.setId("hn_l_pb_import");
        court.setSportType("Pickleball");
        court.setIndoor(null);
        court.setRating(0.0);
        CourtRepository courts = mock(CourtRepository.class);
        when(courts.findAll()).thenReturn(List.of(court));
        var runner = new CourtCatalogRepairRunner(courts, mock(CourtFieldRepository.class),
                mock(CourtResourceRepository.class), null);

        runner.repairMissingFieldsAndResources();

        assertEquals(0.0, court.getRating());
        assertNull(court.getIndoor());
        assertFalse(court.getFields().isEmpty());
    }
}

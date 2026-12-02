package io.github.himanshux19.unitconverter.history;

import io.github.himanshux19.unitconverter.model.ConversionRecord;
import io.github.himanshux19.unitconverter.model.CustomUnitDefinition;
import io.github.himanshux19.unitconverter.model.LengthUnit;
import io.github.himanshux19.unitconverter.model.Measurement;
import io.github.himanshux19.unitconverter.model.UnitType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ConversionHistoryService Persistence and Capacity Tests")
class ConversionHistoryServiceTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("History enforces MAX_HISTORY_SIZE and returns newest-first order")
    void testMaxHistorySizeAndOrdering() {
        Path historyFile = tempDir.resolve("history_capacity.json");
        ConversionHistoryService service = new ConversionHistoryService(historyFile.toString());

        LocalDateTime baseTime = LocalDateTime.of(2026, 12, 1, 10, 0);
        for (int i = 1; i <= ConversionHistoryService.MAX_HISTORY_SIZE + 3; i++) {
            service.addRecord(new ConversionRecord(
                    new Measurement(BigDecimal.valueOf(i), LengthUnit.METER),
                    new Measurement(BigDecimal.valueOf(i * 100L), LengthUnit.CENTIMETER),
                    baseTime.plusMinutes(i)));
        }

        List<ConversionRecord> oldestFirst = service.getHistory();
        assertEquals(ConversionHistoryService.MAX_HISTORY_SIZE, oldestFirst.size());
        assertEquals(0, BigDecimal.valueOf(4).compareTo(oldestFirst.get(0).inputMeasurement().getValue()));
        assertEquals(0, BigDecimal.valueOf(13).compareTo(
                oldestFirst.get(ConversionHistoryService.MAX_HISTORY_SIZE - 1).inputMeasurement().getValue()));

        List<ConversionRecord> newestFirst = service.getHistoryNewestFirst();
        assertEquals(0, BigDecimal.valueOf(13).compareTo(newestFirst.get(0).inputMeasurement().getValue()));
        assertEquals(0, BigDecimal.valueOf(4).compareTo(
                newestFirst.get(ConversionHistoryService.MAX_HISTORY_SIZE - 1).inputMeasurement().getValue()));
    }

    @Test
    @DisplayName("History persists standard and custom unit records across reload and clears cleanly")
    void testPersistenceRoundTripAndClear() {
        Path historyFile = tempDir.resolve("history_persist.json");
        ConversionHistoryService service = new ConversionHistoryService(historyFile.toString());

        CustomUnitDefinition furlong = new CustomUnitDefinition(
                "Furlong", UnitType.LENGTH, LengthUnit.METER, new BigDecimal("201.168"));

        service.addRecord(new ConversionRecord(
                new Measurement(BigDecimal.ONE, LengthUnit.KILOMETER),
                new Measurement(new BigDecimal("1000"), LengthUnit.METER),
                LocalDateTime.of(2026, 12, 2, 12, 0)));
        service.addRecord(new ConversionRecord(
                new Measurement(new BigDecimal("8"), furlong),
                new Measurement(BigDecimal.ONE, LengthUnit.MILE),
                LocalDateTime.of(2026, 12, 2, 12, 5)));

        ConversionHistoryService reloaded = new ConversionHistoryService(historyFile.toString());
        List<ConversionRecord> records = reloaded.getHistoryNewestFirst();
        assertEquals(2, records.size());
        assertEquals("Furlong", records.get(0).inputMeasurement().getUnit().getSymbol());
        assertEquals(LengthUnit.MILE, records.get(0).outputMeasurement().getUnit());
        assertEquals(LengthUnit.KILOMETER, records.get(1).inputMeasurement().getUnit());

        reloaded.clearHistory();
        assertTrue(reloaded.getHistory().isEmpty());

        ConversionHistoryService afterClear = new ConversionHistoryService(historyFile.toString());
        assertTrue(afterClear.getHistory().isEmpty());
    }
}

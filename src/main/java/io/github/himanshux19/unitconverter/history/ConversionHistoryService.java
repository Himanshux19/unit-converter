package io.github.himanshux19.unitconverter.history;

import io.github.himanshux19.unitconverter.model.ConversionRecord;
import io.github.himanshux19.unitconverter.model.Measurement;

import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public class ConversionHistoryService {

    private static final int MAX_HISTORY_SIZE = 10;
    private final Deque<ConversionRecord> historyRecords;

    public ConversionHistoryService() {
        this.historyRecords = new ArrayDeque<>();
        System.out.println("Conversion History Service initialized (Max Size: " + MAX_HISTORY_SIZE + ")");
    }

    public void addRecord(ConversionRecord record) {
        if (record == null) {
            System.err.println("Warning: Attempted to add null record to history. Skipping.");
            return;
        }

        synchronized (historyRecords) {
            if (historyRecords.size() >= MAX_HISTORY_SIZE) {
                ConversionRecord removed = historyRecords.pollFirst();
                System.out.println("History limit reached. Removed oldest record: " + removed);
            }
            historyRecords.offerLast(record);
            System.out.println("Added record to history. Current size: " + historyRecords.size());
        }
    }

    public List<ConversionRecord> getHistory() {
        synchronized (historyRecords) {
            return Collections.unmodifiableList(new ArrayList<>(historyRecords));
        }
    }

    public List<ConversionRecord> getHistoryNewestFirst() {
        synchronized (historyRecords) {
            // Create a list from the deque's descending iterator
            List<ConversionRecord> reversedList = new ArrayList<>();
            historyRecords.descendingIterator().forEachRemaining(reversedList::add);
            return Collections.unmodifiableList(reversedList);
        }
    }

    public void clearHistory() {
        synchronized (historyRecords) {
            historyRecords.clear();
            System.out.println("Conversion history cleared.");
        }
    }

    private void displayConversionHistory(ConversionHistoryService historyService) {
        System.out.println("\n--- Conversion History (Last " + ConversionHistoryService.MAX_HISTORY_SIZE + ") ---");
        List<ConversionRecord> history = historyService.getHistoryNewestFirst();
        if (history.isEmpty()) {
            System.out.println("No conversion history recorded yet.");
        } else {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            int index = 1;
            for (ConversionRecord record : history) {
                String formattedTimestamp = record.timestamp().format(formatter);
                System.out.printf("%d. [%s] %s ==> %s%n",
                        index++,
                        formattedTimestamp,
                        formatMeasurement(record.inputMeasurement()),
                        formatMeasurement(record.outputMeasurement()));
            }
        }
        System.out.println("----------------------------------------");
        System.out.print("Enter command (convert, history, exit, ...): ");
    }

    private String formatMeasurement(Measurement measurement) {
        return String.format("%s %s",
                measurement.getValue().stripTrailingZeros().toPlainString(),
                measurement.getUnit().getSymbol());
    }
}

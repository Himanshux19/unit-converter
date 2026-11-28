package io.github.himanshux19.unitconverter.history;

import io.github.himanshux19.unitconverter.model.ConversionRecord;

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
}

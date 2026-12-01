package io.github.himanshux19.unitconverter.history;

import io.github.himanshux19.unitconverter.model.ConversionRecord;
import io.github.himanshux19.unitconverter.model.Measurement;
import okio.Path;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class ConversionHistoryService {

    public static final int MAX_HISTORY_SIZE = 10;
    private static final String HISTORY_FILE_NAME = "conversion_history.json";

    private Deque<ConversionRecord> historyRecords;
    private final ObjectMapper objectMapper;
    private final String persistenceFilePath;

    public ConversionHistoryService() {
        this.historyRecords = new ArrayDeque<>();
        System.out.println("Conversion History Service initialized (Max Size: " + MAX_HISTORY_SIZE + ")");
        this.historyRecords = new ArrayDeque<>(MAX_HISTORY_SIZE);

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        this.persistenceFilePath = determinePersistencePath(HISTORY_FILE_NAME);
        System.out.println("History persistence file location set to: " + this.persistenceFilePath);
        loadHistoryFromFile();

        System.out.println("Conversion History Service initialized (Max Size: " + MAX_HISTORY_SIZE +
                ", Loaded: " + historyRecords.size() + " records)");
    }

    public void addRecord(ConversionRecord record) {
        if (record == null) {
            System.err.println("Warning: Attempted to add null record to history. Skipping.");
            return;
        }

        synchronized (historyRecords) {
            while (historyRecords.size() >= MAX_HISTORY_SIZE) {
                historyRecords.pollFirst();
            }
            historyRecords.offerLast(record);
            saveHistoryToFile();
        }
        System.out.println("Added record to history. Current size: " + historyRecords.size());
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

    public void clearHistory() {
        synchronized (historyRecords) {
            historyRecords.clear();
            saveHistoryToFile();
        }
        System.out.println("Conversion history cleared and saved.");
    }

    private void saveHistoryToFile() {
        List<ConversionRecord> currentHistory;
        synchronized (historyRecords) {
            currentHistory = new ArrayList<>(historyRecords);
        }

        File file = new File(persistenceFilePath);
        System.out.println("Saving " + currentHistory.size() + " history records to: " + file.getAbsolutePath());

        try {
            objectMapper.writeValue(file, currentHistory);
            System.out.println("History saved successfully.");

        } catch (IOException e) {
            System.err.println("#########################################################");
            System.err.println("[Persistence Error] FAILED TO SAVE history!");
            System.err.println("  File Path Attempted: " + file.getAbsolutePath());
            System.err.println("  Reason: IOException - " + e.getMessage());
            System.err.println("  => History changes may NOT persist!");
            System.err.println("#########################################################");
        } catch (Exception ex) {
            System.err.println("#########################################################");
            System.err.println("[Persistence Error] UNEXPECTED error during history SAVE!");
            System.err.println("  File Path Attempted: " + file.getAbsolutePath());
            System.err.println("  Reason: " + ex.getClass().getSimpleName() + " - " + ex.getMessage());
            System.err.println("  => History changes may NOT persist!");
            System.err.println("#########################################################");
            ex.printStackTrace();
        }
    }

    private String determinePersistencePath(String fileName) {
        String fallbackPath = fileName;
        try {
            String userHome = System.getProperty("user.home");
            if (userHome == null || userHome.trim().isEmpty()) {
                return fallbackPath;
            }
            java.nio.file.Path configDir = Paths.get(userHome, ".unit-converter");
            Files.createDirectories(configDir);
            if (Files.isDirectory(configDir) && Files.isWritable(configDir)) {
                return configDir.resolve(fileName).toAbsolutePath().toString();
            } else {
                System.err.println("Warning: App data directory is not writable or could not be created: "
                        + configDir.toAbsolutePath());
                return fallbackPath;
            }
        } catch (IOException | SecurityException e) {
            System.err.println("Warning: Could not create/access app data directory (" + e.getClass().getSimpleName()
                    + "): " + e.getMessage());
            return fallbackPath;
        } catch (Exception ex) {
            System.err.println("Warning: Unexpected error determining persistence path.");
            ex.printStackTrace();
            return fallbackPath;
        }
    }

    private void loadHistoryFromFile() {
        File file = new File(persistenceFilePath);
        if (!file.exists() || file.length() == 0) {
            System.out.println("History file not found or empty. Starting with empty history.");
            return;
        }

        System.out.println("Attempting to load history from: " + file.getAbsolutePath());
        try {
            List<ConversionRecord> loadedRecords = objectMapper.readValue(file,
                    new TypeReference<List<ConversionRecord>>() {
                    });
            synchronized (historyRecords) {
                historyRecords.clear();
                int startIndex = Math.max(0, loadedRecords.size() - MAX_HISTORY_SIZE);
                for (int i = startIndex; i < loadedRecords.size(); i++) {
                    historyRecords.offerLast(loadedRecords.get(i)); // Add to end
                }
            }
            System.out.println("Successfully loaded " + historyRecords.size() + " history record(s) from file.");

        } catch (MismatchedInputException e) {
            System.err.println("#########################################################");
            System.err.println("[Persistence Error] FAILED TO PARSE history file!");
            System.err.println("  File Path: " + file.getAbsolutePath());
            System.err.println("  Reason: File format seems incorrect or corrupted. " + e.getOriginalMessage());
            System.err.println("  => History may be incomplete or empty.");
            System.err.println("#########################################################");
        } catch (IOException e) {
            System.err.println("#########################################################");
            System.err.println("[Persistence Error] FAILED TO READ history file!");
            System.err.println("  File Path: " + file.getAbsolutePath());
            System.err.println("  Reason: IOException - " + e.getMessage());
            System.err.println("  => Starting with empty history.");
            System.err.println("#########################################################");
        } catch (Exception ex) {
            System.err.println("#########################################################");
            System.err.println("[Persistence Error] UNEXPECTED error during history LOAD!");
            System.err.println("  File Path: " + file.getAbsolutePath());
            System.err.println("  Reason: " + ex.getClass().getSimpleName() + " - " + ex.getMessage());
            System.err.println("  => History may be lost or incomplete.");
            System.err.println("#########################################################");
            ex.printStackTrace();
        }
    }
}

package io.github.himanshux19.unitconverter.history;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.github.himanshux19.unitconverter.model.ConversionRecord;
import io.github.himanshux19.unitconverter.model.CurrencyUnit;
import io.github.himanshux19.unitconverter.model.LengthUnit;
import io.github.himanshux19.unitconverter.model.Measurement;
import io.github.himanshux19.unitconverter.model.TemperatureUnit;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.model.UnitType;
import io.github.himanshux19.unitconverter.model.WeightUnit;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public class ConversionHistoryService {

    public static final int MAX_HISTORY_SIZE = 10;
    private static final String HISTORY_FILE_NAME = "conversion_history.json";

    private final Deque<ConversionRecord> historyRecords;
    private final ObjectMapper objectMapper;
    private final String persistenceFilePath;

    private record HistoryRecordData(
            BigDecimal inputValue,
            String inputUnitSymbol,
            String inputUnitName,
            UnitType inputUnitType,
            BigDecimal outputValue,
            String outputUnitSymbol,
            String outputUnitName,
            UnitType outputUnitType,
            LocalDateTime timestamp) {
    }

    private record PersistedUnit(String name, String symbol, UnitType type) implements Unit {
        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getSymbol() {
            return symbol;
        }

        @Override
        public UnitType getUnitType() {
            return type;
        }

        @Override
        public UnitType getType() {
            return type;
        }

        @Override
        public String toString() {
            return name + " (" + symbol + ")";
        }
    }

    public ConversionHistoryService() {
        this(determinePersistencePath(HISTORY_FILE_NAME));
    }

    public ConversionHistoryService(String persistenceFilePath) {
        this.historyRecords = new ArrayDeque<>(MAX_HISTORY_SIZE);
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        this.persistenceFilePath = Objects.requireNonNull(persistenceFilePath, "Persistence file path cannot be null");
        loadHistoryFromFile();
    }

    public void addRecord(ConversionRecord record) {
        if (record == null) {
            return;
        }

        synchronized (historyRecords) {
            while (historyRecords.size() >= MAX_HISTORY_SIZE) {
                historyRecords.pollFirst();
            }
            historyRecords.offerLast(record);
            saveHistoryToFile();
        }
    }

    public List<ConversionRecord> getHistory() {
        synchronized (historyRecords) {
            return Collections.unmodifiableList(new ArrayList<>(historyRecords));
        }
    }

    public List<ConversionRecord> getHistoryNewestFirst() {
        synchronized (historyRecords) {
            List<ConversionRecord> reversedList = new ArrayList<>();
            historyRecords.descendingIterator().forEachRemaining(reversedList::add);
            return Collections.unmodifiableList(reversedList);
        }
    }

    public void clearHistory() {
        synchronized (historyRecords) {
            historyRecords.clear();
            saveHistoryToFile();
        }
    }

    private void saveHistoryToFile() {
        List<HistoryRecordData> serializedHistory;
        synchronized (historyRecords) {
            serializedHistory = historyRecords.stream()
                    .map(record -> new HistoryRecordData(
                            record.inputMeasurement().getValue(),
                            record.inputMeasurement().getUnit().getSymbol(),
                            record.inputMeasurement().getUnit().getName(),
                            record.inputMeasurement().getUnit().getUnitType(),
                            record.outputMeasurement().getValue(),
                            record.outputMeasurement().getUnit().getSymbol(),
                            record.outputMeasurement().getUnit().getName(),
                            record.outputMeasurement().getUnit().getUnitType(),
                            record.timestamp()))
                    .toList();
        }

        File file = new File(persistenceFilePath);
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            objectMapper.writeValue(file, serializedHistory);
        } catch (IOException e) {
            System.err.println("[Persistence Error] Failed to save history to '"
                    + file.getAbsolutePath() + "': " + e.getMessage());
        }
    }

    private static String determinePersistencePath(String fileName) {
        try {
            String userHome = System.getProperty("user.home");
            if (userHome == null || userHome.trim().isEmpty()) {
                return fileName;
            }
            Path configDir = Paths.get(userHome, ".unit-converter");
            Files.createDirectories(configDir);
            if (Files.isDirectory(configDir) && Files.isWritable(configDir)) {
                return configDir.resolve(fileName).toAbsolutePath().toString();
            }
        } catch (IOException | SecurityException ignored) {
            // Fall back to relative path if user home is inaccessible.
        }
        return fileName;
    }

    private void loadHistoryFromFile() {
        File file = new File(persistenceFilePath);
        if (!file.exists() || file.length() == 0) {
            return;
        }

        try {
            List<HistoryRecordData> loadedData = objectMapper.readValue(file,
                    new TypeReference<List<HistoryRecordData>>() {
                    });
            List<ConversionRecord> loadedRecords = new ArrayList<>();
            for (HistoryRecordData data : loadedData) {
                if (data == null || data.inputValue() == null || data.outputValue() == null
                        || data.inputUnitType() == null || data.outputUnitType() == null
                        || data.timestamp() == null) {
                    continue;
                }
                Unit inputUnit = resolveUnit(data.inputUnitType(), data.inputUnitSymbol(), data.inputUnitName());
                Unit outputUnit = resolveUnit(data.outputUnitType(), data.outputUnitSymbol(), data.outputUnitName());
                loadedRecords.add(new ConversionRecord(
                        new Measurement(data.inputValue(), inputUnit),
                        new Measurement(data.outputValue(), outputUnit),
                        data.timestamp()));
            }
            synchronized (historyRecords) {
                historyRecords.clear();
                int startIndex = Math.max(0, loadedRecords.size() - MAX_HISTORY_SIZE);
                for (int i = startIndex; i < loadedRecords.size(); i++) {
                    historyRecords.offerLast(loadedRecords.get(i));
                }
            }
        } catch (MismatchedInputException e) {
            System.err.println("[Persistence Error] Failed to parse history file '"
                    + file.getAbsolutePath() + "': " + e.getOriginalMessage());
        } catch (IOException e) {
            System.err.println("[Persistence Error] Failed to read history file '"
                    + file.getAbsolutePath() + "': " + e.getMessage());
        } catch (Exception ex) {
            System.err.println("[Persistence Error] Unexpected error loading history: " + ex.getMessage());
        }
    }

    private Unit resolveUnit(UnitType type, String symbol, String name) {
        Stream<? extends Unit> standardStream = switch (type) {
            case LENGTH -> Stream.of(LengthUnit.values());
            case WEIGHT -> Stream.of(WeightUnit.values());
            case TEMPERATURE -> Stream.of(TemperatureUnit.values());
            case CURRENCY -> Stream.of(CurrencyUnit.values());
        };
        Optional<Unit> standard = standardStream
                .map(u -> (Unit) u)
                .filter(u -> (symbol != null && u.getSymbol().equalsIgnoreCase(symbol))
                        || (name != null && u.getName().equalsIgnoreCase(name)))
                .findFirst();
        if (standard.isPresent()) {
            return standard.get();
        }
        String resolvedName = (name != null && !name.isBlank()) ? name : symbol;
        String resolvedSymbol = (symbol != null && !symbol.isBlank()) ? symbol : resolvedName;
        return new PersistedUnit(resolvedName, resolvedSymbol, type);
    }
}

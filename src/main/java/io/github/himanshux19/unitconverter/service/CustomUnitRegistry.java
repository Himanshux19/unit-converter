package io.github.himanshux19.unitconverter.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import io.github.himanshux19.unitconverter.model.CurrencyUnit;
import io.github.himanshux19.unitconverter.model.CustomUnitDefinition;
import io.github.himanshux19.unitconverter.model.LengthUnit;
import io.github.himanshux19.unitconverter.model.TemperatureUnit;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.model.UnitType;
import io.github.himanshux19.unitconverter.model.WeightUnit;
import io.github.himanshux19.unitconverter.persistence.CustomUnitData;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CustomUnitRegistry {

    private static final String CUSTOM_UNITS_FILE_NAME = "custom_units.json";

    private final Map<UnitType, Set<CustomUnitDefinition>> customUnits;
    private final ObjectMapper objectMapper;
    private final String persistenceFilePath;

    public CustomUnitRegistry() {
        this(determinePersistencePath(CUSTOM_UNITS_FILE_NAME));
    }

    public CustomUnitRegistry(String persistenceFilePath) {
        this.customUnits = new ConcurrentHashMap<>();
        for (UnitType type : UnitType.values()) {
            this.customUnits.put(type, Collections.synchronizedSet(new LinkedHashSet<>()));
        }

        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.persistenceFilePath = Objects.requireNonNull(persistenceFilePath, "Persistence file path cannot be null");
        loadCustomUnitsFromFile();
    }

    public void addCustomUnit(CustomUnitDefinition definition) {
        Objects.requireNonNull(definition, "CustomUnitDefinition cannot be null.");
        if (definition.getType() == UnitType.TEMPERATURE) {
            throw new IllegalArgumentException("Custom units are not supported for TEMPERATURE.");
        }
        if (definition.baseUnit() instanceof CustomUnitDefinition) {
            throw new IllegalArgumentException("Base unit cannot be another custom unit for persistence.");
        }

        boolean conflictsWithStandard = getStandardUnitsStream(definition.getType())
                .anyMatch(u -> u.getName().equalsIgnoreCase(definition.getName().trim())
                        || u.getSymbol().equalsIgnoreCase(definition.getName().trim()));
        if (conflictsWithStandard) {
            throw new IllegalArgumentException(
                    "Unit name '" + definition.getName() + "' conflicts with an existing standard "
                            + definition.getType() + " unit.");
        }

        Set<CustomUnitDefinition> unitsOfType = customUnits.computeIfAbsent(
                definition.getType(),
                k -> Collections.synchronizedSet(new LinkedHashSet<>()));

        synchronized (unitsOfType) {
            boolean nameExists = unitsOfType.stream()
                    .anyMatch(existing -> existing.getName().equalsIgnoreCase(definition.getName().trim()));

            if (nameExists) {
                throw new IllegalArgumentException(
                        "A custom unit named '" + definition.getName() +
                                "' already exists for type " + definition.getType());
            }

            if (unitsOfType.add(definition)) {
                saveCustomUnitsToFile();
            }
        }
    }

    public boolean removeCustomUnit(String name, UnitType type) {
        Objects.requireNonNull(name, "Name cannot be null");
        Objects.requireNonNull(type, "Type cannot be null");

        Set<CustomUnitDefinition> unitsOfType = customUnits.get(type);
        if (unitsOfType == null) {
            return false;
        }

        synchronized (unitsOfType) {
            Optional<CustomUnitDefinition> unitToRemove = unitsOfType.stream()
                    .filter(def -> def.getName().equalsIgnoreCase(name) && def.getType() == type)
                    .findFirst();

            if (unitToRemove.isPresent() && unitsOfType.remove(unitToRemove.get())) {
                saveCustomUnitsToFile();
                return true;
            }
            return false;
        }
    }

    private void saveCustomUnitsToFile() {
        List<CustomUnitData> serializedData = getAllCustomUnits().stream()
                .map(def -> new CustomUnitData(
                        def.name(),
                        def.type(),
                        def.factorToBase(),
                        def.baseUnit().getSymbol(),
                        def.baseUnit().getType()))
                .toList();

        try {
            File file = new File(persistenceFilePath);
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            objectMapper.writeValue(file, serializedData);
        } catch (IOException e) {
            System.err.println("Error: Could not save custom units to file '" + persistenceFilePath + "': "
                    + e.getMessage());
        }
    }

    public List<CustomUnitDefinition> getCustomUnits(UnitType type) {
        if (type == null) {
            return Collections.emptyList();
        }
        Set<CustomUnitDefinition> units = customUnits.getOrDefault(type, Collections.emptySet());
        synchronized (units) {
            return Collections.unmodifiableList(new ArrayList<>(units));
        }
    }

    public List<CustomUnitDefinition> getAllCustomUnits() {
        List<CustomUnitDefinition> result = new ArrayList<>();
        for (UnitType type : UnitType.values()) {
            Set<CustomUnitDefinition> units = customUnits.get(type);
            if (units != null) {
                synchronized (units) {
                    result.addAll(units);
                }
            }
        }
        return Collections.unmodifiableList(result);
    }

    public Optional<CustomUnitDefinition> findCustomUnit(String name, UnitType type) {
        if (name == null || type == null) {
            return Optional.empty();
        }
        Set<CustomUnitDefinition> units = customUnits.getOrDefault(type, Collections.emptySet());
        synchronized (units) {
            return units.stream()
                    .filter(def -> def.getName().equalsIgnoreCase(name))
                    .findFirst();
        }
    }

    public List<Unit> getStandardUnits(UnitType type) {
        if (type == null) {
            return Collections.emptyList();
        }
        return getStandardUnitsStream(type).collect(Collectors.toUnmodifiableList());
    }

    public List<Unit> getAllUnitsByType(UnitType type) {
        if (type == null) {
            return Collections.emptyList();
        }
        Stream<Unit> standardUnitsStream = getStandardUnitsStream(type);
        Stream<CustomUnitDefinition> customUnitsStream = getCustomUnits(type).stream();
        return Stream.concat(standardUnitsStream, customUnitsStream)
                .collect(Collectors.toUnmodifiableList());
    }

    private Stream<Unit> getStandardUnitsStream(UnitType type) {
        return switch (type) {
            case LENGTH -> Stream.of(LengthUnit.values());
            case WEIGHT -> Stream.of(WeightUnit.values());
            case TEMPERATURE -> Stream.of(TemperatureUnit.values());
            case CURRENCY -> Stream.of(CurrencyUnit.values());
        };
    }

    private void addLoadedUnit(CustomUnitDefinition definition) {
        Set<CustomUnitDefinition> unitsOfType = customUnits.computeIfAbsent(
                definition.getType(),
                k -> Collections.synchronizedSet(new LinkedHashSet<>()));
        synchronized (unitsOfType) {
            unitsOfType.add(definition);
        }
    }

    private Optional<Unit> findStandardUnit(UnitType type, String symbol) {
        if (symbol == null || type == null || type == UnitType.TEMPERATURE) {
            return Optional.empty();
        }
        return getStandardUnitsStream(type)
                .filter(unit -> unit.getSymbol().equalsIgnoreCase(symbol) || unit.getName().equalsIgnoreCase(symbol))
                .findFirst();
    }

    private void loadCustomUnitsFromFile() {
        File file = new File(persistenceFilePath);
        if (!file.exists() || file.length() == 0) {
            return;
        }

        try {
            List<CustomUnitData> loadedData = objectMapper.readValue(file,
                    new TypeReference<List<CustomUnitData>>() {
                    });
            for (CustomUnitData data : loadedData) {
                try {
                    Optional<Unit> baseUnitOpt = findStandardUnit(data.baseUnitType(), data.baseUnitSymbol());
                    if (baseUnitOpt.isPresent()) {
                        CustomUnitDefinition definition = new CustomUnitDefinition(
                                data.name(),
                                data.type(),
                                data.factorToBase(),
                                baseUnitOpt.get());
                        addLoadedUnit(definition);
                    } else {
                        System.err.println("Warning: Could not find standard base unit '" + data.baseUnitSymbol() +
                                "' of type '" + data.baseUnitType() + "' for custom unit '" + data.name()
                                + "'. Skipping.");
                    }
                } catch (IllegalArgumentException | NullPointerException e) {
                    System.err.println("Warning: Skipping invalid custom unit definition from file: " + data
                            + ". Reason: " + e.getMessage());
                }
            }
        } catch (MismatchedInputException e) {
            System.err.println("Error: Failed to load custom units. File format seems incorrect or corrupted: "
                    + persistenceFilePath + " (" + e.getMessage() + ")");
        } catch (IOException e) {
            System.err.println("Error: Could not read custom units file: " + persistenceFilePath + " (" + e.getMessage() + ")");
        } catch (Exception e) {
            System.err.println("Error: An unexpected error occurred during custom unit loading: " + e.getMessage());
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
}

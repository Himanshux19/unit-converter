package io.github.himanshux19.unitconverter.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;

import io.github.himanshux19.unitconverter.model.*;
import io.github.himanshux19.unitconverter.persistence.CustomUnitData;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CustomUnitRegistry {

    private final Map<UnitType, Set<CustomUnitDefinition>> customUnits;
    private final ObjectMapper objectMapper;
    private final String persistenceFilePath;

    public CustomUnitRegistry() {
        this.customUnits = new ConcurrentHashMap<>();
        for (UnitType type : UnitType.values()) {
            this.customUnits.put(type, Collections.synchronizedSet(new LinkedHashSet<>()));
        }

        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.persistenceFilePath = "custom_units.json";
        loadCustomUnitsFromFile();

    }

    public void addCustomUnit(CustomUnitDefinition definition) {
        Objects.requireNonNull(definition, "CustomUnitDefinition cannot be null.");
        if (definition.baseUnit() instanceof CustomUnitDefinition) {
            throw new IllegalArgumentException("Base unit cannot be another custom unit for persistence.");
        }

        Set<CustomUnitDefinition> unitsOfType = customUnits.computeIfAbsent(
                definition.getType(),
                k -> Collections.synchronizedSet(new LinkedHashSet<>()));

        boolean nameExists = unitsOfType.stream()
                .anyMatch(existing -> existing.getName().equalsIgnoreCase(definition.getName()));

        if (nameExists) {
            throw new IllegalArgumentException(
                    "A custom unit named '" + definition.getName() +
                            "' already exists for type " + definition.getType());
        }

        if (unitsOfType.add(definition)) {
            System.out.println("Successfully added custom unit: " + definition);
            saveCustomUnitsToFile();
        } else {
            System.err.println(
                    "Warning: Custom unit might not have been added despite passing name check: " + definition);
        }
    }

    public boolean removeCustomUnit(String name, UnitType type) {
        Objects.requireNonNull(name, "Name cannot be null");
        Objects.requireNonNull(type, "Type cannot be null");

        Set<CustomUnitDefinition> unitsOfType = customUnits.get(type);
        if (unitsOfType == null)
            return false;

        Optional<CustomUnitDefinition> unitToRemove = unitsOfType.stream()
                .filter(def -> def.getName().equalsIgnoreCase(name) && def.getType() == type)
                .findFirst();

        if (unitToRemove.isPresent()) {
            boolean removed = unitsOfType.remove(unitToRemove.get());
            if (removed) {
                System.out.println("Removed custom unit: " + unitToRemove.get());
                saveCustomUnitsToFile();
                return true;
            } else {
                System.err.println("Error: Found unit " + name + " but failed to remove it from the set.");
                return false;
            }
        } else {
            return false;
        }
    }

    private void saveCustomUnitsToFile() {
        List<CustomUnitDefinition> allDefinitions = getAllCustomUnits();

        try {
            File file = new File(persistenceFilePath);
            System.out.println("Saving " + allDefinitions.size() + " custom units to: " + file.getAbsolutePath());
            objectMapper.writeValue(file, allDefinitions);
            System.out.println("Custom units saved successfully.");

        } catch (IOException e) {
            System.err.println("---------------------------------------------------------");
            System.err.println("Error: Could not save custom units to file: " + persistenceFilePath);
            System.err.println("Reason: " + e.getMessage());
            System.err.println("Custom units added/removed in this session might be lost on exit.");
            System.err.println("---------------------------------------------------------");
        }
    }

    public List<CustomUnitDefinition> getCustomUnits(UnitType type) {
        Set<CustomUnitDefinition> units = customUnits.getOrDefault(type, Collections.emptySet());
        return Collections.unmodifiableList(new ArrayList<>(units));
    }

    public List<CustomUnitDefinition> getAllCustomUnits() {
        return customUnits.values().stream()
                .flatMap(Set::stream)
                .collect(Collectors.toUnmodifiableList());
    }

    public Optional<CustomUnitDefinition> findCustomUnit(String name, UnitType type) {
        return customUnits.getOrDefault(type, Collections.emptySet())
                .stream()
                .filter(def -> def.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public List<Unit> getAllUnitsByType(UnitType type) {
        Stream<Unit> standardUnitsStream = getStandardUnitsStream(type);
        Stream<CustomUnitDefinition> customUnitsStream = getCustomUnits(type).stream();
        return Stream.concat(standardUnitsStream, customUnitsStream)
                .collect(Collectors.toUnmodifiableList());
    }

    private Stream<Unit> getStandardUnitsStream(UnitType type) {
        switch (type) {
            case LENGTH:
                return Stream.of(LengthUnit.values());
            case WEIGHT:
                return Stream.of(WeightUnit.values());
            case TEMPERATURE:
                return Stream.of(TemperatureUnit.values());
            case CURRENCY:
                return Stream.of(CurrencyUnit.values()); // Or however you list standard currencies
            default:
                return Stream.empty();
        }
    }

    private void addLoadedUnit(CustomUnitDefinition definition) {
        Set<CustomUnitDefinition> unitsOfType = customUnits.computeIfAbsent(
                definition.getType(),
                k -> Collections.synchronizedSet(new LinkedHashSet<>()));
        unitsOfType.add(definition);
    }

    private Optional<Unit> findStandardUnit(UnitType type, String symbol) {
        if (symbol == null || type == null)
            return Optional.empty();
        Stream<? extends Unit> standardUnitsStream;
        switch (type) {
            case LENGTH:
                standardUnitsStream = Stream.of(LengthUnit.values());
                break;
            case WEIGHT:
                standardUnitsStream = Stream.of(WeightUnit.values());
                break;
            case TEMPERATURE:
                return Optional.empty();
            case CURRENCY:
                standardUnitsStream = Stream.of(CurrencyUnit.values());
                break;
            default:
                return Optional.empty();
        }
        return standardUnitsStream
                .map(unit -> (Unit) unit)
                .filter(unit -> unit.getSymbol().equalsIgnoreCase(symbol))
                .findFirst();
    }

    private void loadCustomUnitsFromFile() {
        File file = new File(persistenceFilePath);
        if (!file.exists() || file.length() == 0) {
            System.out.println(
                    "Custom units file not found or empty, starting with empty registry: " + file.getAbsolutePath());
            return;
        }

        System.out.println("Attempting to load custom units from: " + file.getAbsolutePath());
        try {
            List<CustomUnitData> loadedData = objectMapper.readValue(file,
                    new TypeReference<List<CustomUnitData>>() {
                    });
            System.out.println("Successfully read " + loadedData.size() + " definition(s) from JSON.");
            int loadedCount = 0;
            for (CustomUnitData data : loadedData) {
                try {
                    // Find the actual standard Unit based on the stored symbol and type
                    Optional<Unit> baseUnitOpt = findStandardUnit(data.baseUnitType(), data.baseUnitSymbol());

                    if (baseUnitOpt.isPresent()) {
                        Unit baseUnit = baseUnitOpt.get();
                        // Create the full CustomUnitDefinition object
                        CustomUnitDefinition definition = new CustomUnitDefinition(
                                data.name(),
                                data.type(),
                                data.factorToBase(),
                                baseUnit);
                        addLoadedUnit(definition);
                        loadedCount++;

                    } else {
                        System.err.println("Warning: Could not find standard base unit '" + data.baseUnitSymbol() +
                                "' of type '" + data.baseUnitType() + "' for custom unit '" + data.name()
                                + "'. Skipping.");
                    }
                } catch (IllegalArgumentException | NullPointerException e) {
                    System.err.println("Warning: Skipping invalid custom unit definition from file: " + data
                            + ". Reason: " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("Warning: Unexpected error processing custom unit definition: " + data
                            + ". Reason: " + e.getMessage());
                }
            }
            System.out.println(
                    "Successfully loaded and added " + loadedCount + " custom unit definition(s) to the registry.");

        } catch (MismatchedInputException e) {
            System.err.println("Error: Failed to load custom units. File format seems incorrect or corrupted: "
                    + persistenceFilePath);
            System.err.println("Reason: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Error: Could not read custom units file: " + persistenceFilePath);
            System.err.println("Reason: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error: An unexpected error occurred during custom unit loading.");
            e.printStackTrace();
        }
    }
}
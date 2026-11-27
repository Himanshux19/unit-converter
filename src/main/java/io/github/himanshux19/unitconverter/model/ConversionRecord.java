package io.github.himanshux19.unitconverter.model;

import java.time.LocalDateTime;
import java.util.Objects;

public record ConversionRecord(
        Measurement inputMeasurement,
        Measurement outputMeasurement,
        LocalDateTime timestamp) {

    public ConversionRecord {
        Objects.requireNonNull(inputMeasurement, "Input measurement cannot be null");
        Objects.requireNonNull(outputMeasurement, "Output measurement cannot be null");
        Objects.requireNonNull(timestamp, "Timestamp cannot be null");
    }
    
}

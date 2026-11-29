package io.github.himanshux19.unitconverter;

import io.github.himanshux19.unitconverter.history.ConversionHistoryService;
import io.github.himanshux19.unitconverter.service.ConverterService;
import io.github.himanshux19.unitconverter.service.CustomUnitRegistry;

public class UnitConverterApp {

    private final ConverterService converterService;
    private final CustomUnitRegistry customUnitRegistry;
    private final ConversionHistoryService historyService;

    public UnitConverterApp() {
        this.customUnitRegistry = new CustomUnitRegistry();
        this.converterService = new ConverterService();
        this.historyService = new ConversionHistoryService();
    }

    public void launch() {
    }

    public static void main(String[] args) {
        UnitConverterApp app = new UnitConverterApp();
        app.launch();
    }
}
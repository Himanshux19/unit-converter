package io.github.himanshux19.unitconverter;

import io.github.himanshux19.unitconverter.history.ConversionHistoryService;
import io.github.himanshux19.unitconverter.service.ConverterService;
import io.github.himanshux19.unitconverter.service.CustomUnitRegistry;

import java.awt.GraphicsEnvironment;
import java.util.Arrays;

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
        launch(false);
    }

    public void launch(boolean consoleMode) {
        if (consoleMode || GraphicsEnvironment.isHeadless()) {
            new UnitConverterConsoleApp(converterService, customUnitRegistry, historyService).run();
        } else {
            new UnitConverterGUI(converterService, customUnitRegistry, historyService);
        }
    }

    public ConverterService getConverterService() {
        return converterService;
    }

    public CustomUnitRegistry getCustomUnitRegistry() {
        return customUnitRegistry;
    }

    public ConversionHistoryService getHistoryService() {
        return historyService;
    }

    public static void main(String[] args) {
        boolean consoleMode = args != null && Arrays.stream(args)
                .anyMatch(arg -> "--console".equalsIgnoreCase(arg) || "-c".equalsIgnoreCase(arg));
        UnitConverterApp app = new UnitConverterApp();
        app.launch(consoleMode);
    }
}

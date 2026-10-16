// Location: src/main/java/io/github/yourusername/unitconverter/UnitConverterGUI.java
package io.github.himanshux19.unitconverter;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class UnitConverterGUI {

    public UnitConverterGUI() {
    }

    private void createAndShowGUI() {
        JFrame frame = new JFrame("Comprehensive Unit Converter");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 400);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                UnitConverterGUI gui = new UnitConverterGUI();
                gui.createAndShowGUI();
            }
        });
    }
}
package com.cjlu.park;

import com.cjlu.park.db.Database;
import com.cjlu.park.gui.MainFrame;
import com.cjlu.park.service.SimulationService;
import com.cjlu.park.ui.ConsoleUI;

import java.awt.Color;
import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

/**
 * Entry point. The graphical interface is the default; the console interface is
 * still available with {@code --console}, which is useful on a machine without a
 * display.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            error.printStackTrace();
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Something went wrong: " + error.getMessage(),
                    "Theme Park Queue", JOptionPane.ERROR_MESSAGE));
        });
        if (args.length > 0 && "--console".equalsIgnoreCase(args[0])) {
            new ConsoleUI().run();
            return;
        }
        SwingUtilities.invokeLater(Main::launchGui);
    }

    /** Shared by the application and the screenshot harness so they look the same. */
    public static void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
            UIManager.put("control", new java.awt.Color(0x16, 0x1E, 0x38));
            UIManager.put("text", com.cjlu.park.gui.Theme.TEXT);
            UIManager.put("nimbusLightBackground", new java.awt.Color(0x16, 0x1E, 0x38));
            UIManager.put("ComboBox.background", new java.awt.Color(0x16, 0x1E, 0x38));
            UIManager.put("ComboBox.foreground", com.cjlu.park.gui.Theme.TEXT);
            UIManager.put("ComboBox.selectionBackground", new java.awt.Color(0x24, 0x3B, 0x63));
            UIManager.put("ComboBox.selectionForeground", com.cjlu.park.gui.Theme.TEXT);
            UIManager.put("ComboBox.buttonBackground", new java.awt.Color(0x16, 0x1E, 0x38));
            UIManager.put("ComboBox.buttonDarkShadow", com.cjlu.park.gui.Theme.MUTED);
            UIManager.put("ComboBox.buttonHighlight", com.cjlu.park.gui.Theme.MUTED);
            UIManager.put("ComboBox.buttonShadow", new java.awt.Color(0x35, 0x47, 0x70));
            UIManager.put("TextField.background", new java.awt.Color(0x16, 0x1E, 0x38));
            UIManager.put("TextField.foreground", com.cjlu.park.gui.Theme.TEXT);
            UIManager.put("OptionPane.background", new java.awt.Color(0x16, 0x1E, 0x38));
            UIManager.put("Panel.background", com.cjlu.park.gui.Theme.BACKGROUND);
            UIManager.put("OptionPane.messageForeground", com.cjlu.park.gui.Theme.TEXT);
            UIManager.put("OptionPane.foreground", com.cjlu.park.gui.Theme.TEXT);
        } catch (Exception ignored) {
            // The cross-platform look and feel is a usable fallback.
        }
    }

    private static void launchGui() {
        configureLookAndFeel();
        try {
            SimulationService service = new SimulationService(Database.getDefault());
            new MainFrame(service).setVisible(true);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null,
                    "The application could not start: " + e.getMessage(),
                    "Theme Park Queue", JOptionPane.ERROR_MESSAGE);
        }
    }
}

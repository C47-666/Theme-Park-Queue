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
            UIManager.put("nimbusBase", new java.awt.Color(0xE4EEFB));
            UIManager.put("nimbusBlueGrey", new java.awt.Color(0xF7FAFF));
            UIManager.put("control", new java.awt.Color(0xF7FAFF));
            UIManager.put("text", com.cjlu.park.gui.Theme.TEXT);
            UIManager.put("nimbusLightBackground", Color.WHITE);
            UIManager.put("ComboBox.background", Color.WHITE);
            UIManager.put("ComboBox.foreground", com.cjlu.park.gui.Theme.TEXT);
            UIManager.put("ComboBox.selectionBackground", new java.awt.Color(0xD9E8FA));
            UIManager.put("ComboBox.selectionForeground", com.cjlu.park.gui.Theme.TEXT);
            UIManager.put("ComboBox.buttonBackground", Color.WHITE);
            UIManager.put("ComboBox.buttonDarkShadow", new java.awt.Color(0x8FA7C7));
            UIManager.put("ComboBox.buttonHighlight", new java.awt.Color(0x8FA7C7));
            UIManager.put("ComboBox.buttonShadow", new java.awt.Color(0xB9CDE8));
            UIManager.put("TextField.background", Color.WHITE);
            UIManager.put("TextField.foreground", com.cjlu.park.gui.Theme.TEXT);
            UIManager.put("OptionPane.background", new java.awt.Color(0xF7FAFF));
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

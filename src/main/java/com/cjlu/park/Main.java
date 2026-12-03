package com.cjlu.park;

import com.cjlu.park.db.Database;
import com.cjlu.park.gui.MainFrame;
import com.cjlu.park.service.SimulationService;
import com.cjlu.park.ui.ConsoleUI;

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

    private static void launchGui() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
            UIManager.put("nimbusBase", new java.awt.Color(0x2A2D42));
            UIManager.put("nimbusBlueGrey", new java.awt.Color(0x34374D));
            UIManager.put("control", new java.awt.Color(0x272A3D));
            UIManager.put("text", com.cjlu.park.gui.Theme.TEXT);
            UIManager.put("nimbusLightBackground", new java.awt.Color(0x30334A));
            UIManager.put("ComboBox.background", new java.awt.Color(0x30334A));
            UIManager.put("ComboBox.foreground", com.cjlu.park.gui.Theme.TEXT);
            UIManager.put("ComboBox.selectionBackground", new java.awt.Color(0x454962));
            UIManager.put("ComboBox.selectionForeground", com.cjlu.park.gui.Theme.TEXT);
            UIManager.put("ComboBox.buttonBackground", new java.awt.Color(0x30334A));
            UIManager.put("ComboBox.buttonDarkShadow", com.cjlu.park.gui.Theme.MUTED);
            UIManager.put("ComboBox.buttonHighlight", com.cjlu.park.gui.Theme.MUTED);
            UIManager.put("ComboBox.buttonShadow", com.cjlu.park.gui.Theme.BORDER);
            UIManager.put("TextField.background", new java.awt.Color(0x30334A));
            UIManager.put("TextField.foreground", com.cjlu.park.gui.Theme.TEXT);
            UIManager.put("OptionPane.background", new java.awt.Color(0x272A3D));
            UIManager.put("Panel.background", com.cjlu.park.gui.Theme.BACKGROUND);
            UIManager.put("OptionPane.messageForeground", com.cjlu.park.gui.Theme.TEXT);
            UIManager.put("OptionPane.foreground", com.cjlu.park.gui.Theme.TEXT);
        } catch (Exception ignored) {
            // The cross-platform look and feel is a usable fallback.
        }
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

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
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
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

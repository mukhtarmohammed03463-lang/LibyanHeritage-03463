package com.mycompany.libyanheritageproject;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the Libyan Heritage Sites Management System (Sprint 2).
 * Launches the Swing graphical user interface connected to SQL Server.
 * GitHub Repository: https://github.com/mukhtarmohammed03463-lang/LibyanHeritage-03463
 *
 * @author Student 03463
 */
public class LibyanHeritageProject {

    /**
     * Prevents instantiation of the application entry-point class.
     */
    private LibyanHeritageProject() {
    }

    /**
     * Starts the desktop application on the Swing Event Dispatch Thread.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Fall back to default Swing Look and Feel
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}

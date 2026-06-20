package com.enginertugrul.implant_tracker.ui;

import javafx.application.Platform;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.InputStream;


/**
 * <p>System tray bridge for JavaFX stages that hides, restores, and terminates the application via {@link java.awt.SystemTray}.
 *
 * <p>Integrates AWT tray support with JavaFX UI flow by coordinating {@link javafx.application.Platform} callbacks that
 * hide and restore a {@link javafx.stage.Stage} while keeping the JVM alive when the window is hidden.
 *
 * @apiNote Call {@code setup} once per application lifecycle before hiding a stage to ensure a single
 * {@link java.awt.TrayIcon} is registered and user actions can restore the UI.
 *
 * @implNote Stores a single static {@code TrayIcon} instance to prevent duplicate registration and to allow teardown via
 * {@code removeTrayIcon()} when the window is restored or the app exits.
 *
 * @see java.awt.SystemTray
 * @see java.awt.TrayIcon
 * @see javafx.application.Platform
 * @see javafx.stage.Stage
 */
public class SystemTrayIntegration {

    private static TrayIcon trayIcon;


    public static void setup(Stage stage, String tooltip, String iconPath) {
        if (!SystemTray.isSupported()) return;

        if (trayIcon != null) return;

        try (InputStream is = SystemTrayIntegration.class.getResourceAsStream(iconPath)) {

            Image image = null;

            if (is != null) {
                image = ImageIO.read(is);
            }
            if (image != null) {
                trayIcon = new TrayIcon(image, tooltip);
            }
            trayIcon.setImageAutoSize(true);

            PopupMenu menu = new PopupMenu();
            MenuItem showItem = new MenuItem("Göster");
            showItem.addActionListener(e -> Platform.runLater(() -> restoreAndRemoveTray(stage)));
            MenuItem exitItem = new MenuItem("Sonlandır");
            exitItem.addActionListener(e -> Platform.runLater(() -> {
                removeTrayIcon();
                Platform.exit();
            }));
            menu.add(showItem);
            menu.add(exitItem);
            trayIcon.setPopupMenu(menu);


            trayIcon.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getButton() == MouseEvent.BUTTON1 && e.getClickCount() == 2) {
                        Platform.runLater(()-> restoreAndRemoveTray(stage));
                    }
                }
            });

            SystemTray.getSystemTray().add(trayIcon);
        } catch (Exception ignored) {}
    }

    public static void hideToTray(Stage stage) {
        if (trayIcon == null) return;
        Platform.setImplicitExit(false);
        Platform.runLater(stage::hide);
    }

    private static void restoreAndRemoveTray(Stage stage) {
        stage.show();
        stage.toFront();
        Platform.setImplicitExit(true);
        removeTrayIcon();
    }

    private static void removeTrayIcon() {
        if (trayIcon != null) {
            SystemTray.getSystemTray().remove(trayIcon);
            trayIcon = null; // Reset so setup() can recreate it next time
        }
    }
}

package com.avalansheee.patient_reminder_logger.util;

import javafx.application.Platform;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.InputStream;

public class SystemTrayManager {

    private static TrayIcon trayIcon;


    public static void setup(Stage stage, String tooltip, String iconPath) {
        if (!SystemTray.isSupported()) return;

        if (trayIcon != null) return; // already set up

        try (InputStream is = SystemTrayManager.class.getResourceAsStream(iconPath)) {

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
            showItem.addActionListener(_ -> Platform.runLater(() -> restoreAndRemoveTray(stage)));
            MenuItem exitItem = new MenuItem("Sonlandır");
            exitItem.addActionListener(_ -> Platform.runLater(() -> {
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

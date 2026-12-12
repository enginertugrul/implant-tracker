package com.enginertugrul.implant_tracker.ui.util;

import com.enginertugrul.implant_tracker.config.AppConfig;
import javafx.scene.control.Alert;


/**
 * <p>Shows the general crash alert of the application.
 *
 * <p>The alert asks the user to contact the software provider and adds the support email from {@link AppConfig} when one
 * is configured.
 *
 * <p><b>This class is not thread-safe. Call {@link #popAppCrashAlert()} only on the JavaFX application thread.</b>
 *
 * @see com.enginertugrul.implant_tracker.exception.handler.FatalExceptionHandler
 * @see StartupErrorAlert
 * @see javafx.scene.control.Alert
 */
public class JavaFXUtil {

    /**
     * Shows a modal crash alert and waits until the user closes it.
     *
     * <p>The email line is left out when {@code dev.email} is empty or the configuration is not loaded yet. The method
     * never reads the config file itself, so it also works after the configuration failed to load.
     */
    public static void popAppCrashAlert() {
        String crashMessage = "Uygulama beklenmedik bir hatayla karşılaştı. Lütfen yazılım sağlayıcınızla iletişime geçiniz.";
        String contactLine = AppConfig.find()
                .flatMap(AppConfig::devEmail)
                .map(email -> "\n" + email)
                .orElse("");

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("");
        alert.setHeaderText("Hata");
        alert.setContentText(crashMessage + contactLine);
        alert.showAndWait();
    }

}
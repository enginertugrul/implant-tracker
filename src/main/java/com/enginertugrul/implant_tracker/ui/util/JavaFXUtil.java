package com.enginertugrul.implant_tracker.ui.util;

import javafx.scene.control.Alert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;


/**
 * <p>JavaFX UI utility helpers for error alerts and configuration-backed crash messaging.
 *
 * <p>Loads the developer contact email from {@code config.properties} and displays a modal crash alert through JavaFX {@link Alert}.
 *
 * @see com.enginertugrul.implant_tracker.config.DatabaseConfig
 * @see com.enginertugrul.implant_tracker.exception.handler.FatalExceptionHandler
 * @see javafx.scene.control.Alert
 */
public class JavaFXUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(JavaFXUtil.class);



    public static void popAppCrashAlert() {
        String crashMessage = "Uygulama beklenmedik bir hatayla karşılaştı. Lütfen yazılım sağlayıcınızla iletişime geçiniz.";
        String contactEmail = "";

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("");
        alert.setHeaderText("Hata");


        try(InputStream input = JavaFXUtil.class.getClassLoader().getResourceAsStream("config.properties")) {
            Properties prop = new Properties();
            prop.load(input);
            contactEmail = prop.getProperty("dev.email");
        } catch (IOException ioe) {
            LOGGER.error("Unable to load config.properties", ioe);
            alert.setContentText(crashMessage);
            alert.showAndWait();
        }

        alert.setContentText(crashMessage + "\n" + contactEmail);
        alert.showAndWait();
    }


    }


package com.enginertugrul.implant_tracker.ui.util;

import com.enginertugrul.implant_tracker.config.DatabaseConfig;
import javafx.scene.control.Alert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

public class JavaFXUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(JavaFXUtil.class);



    public static void popAppCrashAlert() {
        String crashMessage = "Uygulama beklenmedik bir hatayla karşılaştı. Lütfen yazılım sağlayıcınızla iletişime geçiniz.";
        String contactEmail = "";

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("");
        alert.setHeaderText("Hata");


        try(InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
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


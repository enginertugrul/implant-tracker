package com.avalansheee.patient_reminder_logger.utils;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

public class JavaFXUtil {

    public static void setNumericTextFormatter(TextField textField, int maxLength) {
        textField.setTextFormatter(new TextFormatter<>(c -> {
            String newText = c.getControlNewText();
            if (newText.matches("\\d{0," + maxLength + "}")) {
                return c;
            } else {
                return null;
            }
        }));
    }

}

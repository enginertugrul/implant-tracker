package com.avalansheee.patient_reminder_logger.util;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.scene.control.TextInputControl;
import java.util.function.Predicate;

public class InputValidator {

    public static final String STYLE_VALID = "valid-input";
    public static final String STYLE_INVALID = "invalid-input";
    public static final String STYLE_CHANGED = "changed-valid-input";


    public static Runnable register(TextInputControl control , Predicate<String> isInvalidInput) {
        return register(control,isInvalidInput,null);
    }

    public static Runnable register(TextInputControl control, Predicate<String> isInvalidInput , String originalData ) {

        Platform.runLater( ()-> {
            if (originalData == null) {
                control.getStyleClass().add(STYLE_INVALID); // if originalData is null, that means page is loaded with empty controls and has to be initialized with invalid styling
            } else {
                control.getStyleClass().add(STYLE_VALID); // otherwise, alteration will be loaded thus controls has to initialized with valid styling
            }
        });


        ChangeListener<String> listener = (observableValue, oldValue , newValue) -> {

            control.getStyleClass().removeIf(s-> s.equals(STYLE_CHANGED) || s.equals(STYLE_VALID) || s.equals(STYLE_INVALID));

            if (isInvalidInput.test(newValue)) {
                control.getStyleClass().add(STYLE_INVALID);
            } else {

                if (originalData != null  && !(originalData.equals(newValue))) {
                    control.getStyleClass().add(STYLE_CHANGED);
                    return;
                }
                control.getStyleClass().add(STYLE_VALID);
            }
        };

        control.getStyleClass().removeIf(s-> s.equals(STYLE_CHANGED) || s.equals(STYLE_VALID) || s.equals(STYLE_INVALID));
        control.textProperty().addListener(listener);



        return ()-> control.textProperty().removeListener(listener);

    }






}

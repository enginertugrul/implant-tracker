package com.avalansheee.patient_reminder_logger.util;

import javafx.scene.text.Font;

import java.io.InputStream;

public class FontUtil {


    public static void loadFonts() {
        loadFont("/com/avalansheee/patient_reminder_logger/fonts/Ubuntu/Ubuntu-Bold.ttf");
        loadFont("/com/avalansheee/patient_reminder_logger/fonts/Ubuntu/Ubuntu-BoldItalic.ttf");
        loadFont("/com/avalansheee/patient_reminder_logger/fonts/Ubuntu/Ubuntu-Italic.ttf");
        loadFont("/com/avalansheee/patient_reminder_logger/fonts/Ubuntu/Ubuntu-Light.ttf");
        loadFont("/com/avalansheee/patient_reminder_logger/fonts/Ubuntu/Ubuntu-LightItalic.ttf");
        loadFont("/com/avalansheee/patient_reminder_logger/fonts/Ubuntu/Ubuntu-Medium.ttf");
        loadFont("/com/avalansheee/patient_reminder_logger/fonts/Ubuntu/Ubuntu-MediumItalic.ttf");
        loadFont("/com/avalansheee/patient_reminder_logger/fonts/Ubuntu/Ubuntu-Regular.ttf");
    }




    private static void loadFont(String path) {
            try (InputStream in = FontUtil.class.getResourceAsStream(path)) {
                Font font = Font.loadFont(in, 12);
                if (font == null) {
                    throw new IllegalStateException("Could not load font: " + path);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }



}

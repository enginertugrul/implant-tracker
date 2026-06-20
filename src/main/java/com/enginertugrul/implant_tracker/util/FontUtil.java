package com.enginertugrul.implant_tracker.util;

import javafx.scene.text.Font;

import java.io.InputStream;



/**
 * <p>Utility for loading bundled font resources into the JavaFX {@link Font} registry.
 *
 * <p>Invoke {@link FontUtil#loadFonts()} during application startup before any UI that depends on these fonts is rendered.
 *
 * @implNote The implementation loads fixed classpath resources and wraps any load failure in a {@code RuntimeException}.
 *
 * @see FontUtil#loadFonts()
 * @see com.enginertugrul.implant_tracker.ImplantTrackerApp
 */
public class FontUtil {


    public static void loadFonts() {
        loadFont("/com/enginertugrul/implant_tracker/fonts/Ubuntu/Ubuntu-Bold.ttf");
        loadFont("/com/enginertugrul/implant_tracker/fonts/Ubuntu/Ubuntu-BoldItalic.ttf");
        loadFont("/com/enginertugrul/implant_tracker/fonts/Ubuntu/Ubuntu-Italic.ttf");
        loadFont("/com/enginertugrul/implant_tracker/fonts/Ubuntu/Ubuntu-Light.ttf");
        loadFont("/com/enginertugrul/implant_tracker/fonts/Ubuntu/Ubuntu-LightItalic.ttf");
        loadFont("/com/enginertugrul/implant_tracker/fonts/Ubuntu/Ubuntu-Medium.ttf");
        loadFont("/com/enginertugrul/implant_tracker/fonts/Ubuntu/Ubuntu-MediumItalic.ttf");
        loadFont("/com/enginertugrul/implant_tracker/fonts/Ubuntu/Ubuntu-Regular.ttf");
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

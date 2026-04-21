package com.enginertugrul.implant_tracker.exception.handler;

import com.enginertugrul.implant_tracker.ui.util.JavaFXUtil;
import javafx.application.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FatalExceptionHandler {



    private static final Logger LOGGER = LoggerFactory.getLogger(FatalExceptionHandler.class);


    public static void initialize() {
        Thread.currentThread().setUncaughtExceptionHandler(FatalExceptionHandler::handleFXThreadException);
        Thread.setDefaultUncaughtExceptionHandler(FatalExceptionHandler::handleBackgroundThreadException);
    }




    private static void handleFXThreadException(Thread t, Throwable e) {

        // Found MaterialFX bug related to MFXComboBox. Shouldn't trigger UncaughtExceptionHandler
        if (e instanceof IllegalArgumentException && e.getMessage().contains("Invalid range for values:")) {
            return; // Just ignoring the exception that causes no harm to the app.
        }else if (e instanceof IndexOutOfBoundsException && e.getMessage().contains("Index 2 out of bounds for length" )) {
            return;
        }else if ((e instanceof IndexOutOfBoundsException && e.getMessage().contains("Index 0 out of bounds for length" ))) {
            // Found MaterialFX[VirtualFX] bug related to MFXListView. Shouldn't trigger UncaughtExceptionHandler
            return;
        }

        LOGGER.error("FX thread uncaught exception", e);
        JavaFXUtil.popAppCrashAlert();
        Platform.exit();
    }



    private static void handleBackgroundThreadException(Thread t, Throwable e) {

        LOGGER.error("Uncaught exception in thread {}", t.getName(), e);
        Platform.runLater(() -> {
            JavaFXUtil.popAppCrashAlert();
            Platform.exit();
        });
    }



}

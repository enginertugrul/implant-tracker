package com.enginertugrul.implant_tracker.exception.handler;

import com.enginertugrul.implant_tracker.ui.util.JavaFXUtil;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



/**
 * <p>Centralized uncaught-exception handling for JavaFX and background threads in the application.
 *
 * <p>Installs handlers that log failures, invoke {@link JavaFXUtil#popAppCrashAlert()}, and terminate the JavaFX runtime
 * via {@link Platform#exit()} when unexpected errors reach the uncaught-exception boundary.
 *
 * @implNote The implementation filters specific {@code IllegalArgumentException} and {@code IndexOutOfBoundsException}
 * messages originating from MaterialFX controls to avoid terminating the application on known benign defects.
 *
 * @see com.enginertugrul.implant_tracker.ImplantTrackerApp#start(Stage)
 * @see JavaFXUtil
 * @see Platform
 */
public class FatalExceptionHandler {



    private static final Logger LOGGER = LoggerFactory.getLogger(FatalExceptionHandler.class);


    /**
     * Installs uncaught-exception handlers for the JavaFX application thread and all other threads.
     * <p>
     * The current thread handler is set to {@code FatalExceptionHandler::handleFXThreadException} and the default handler
     * is set to {@code FatalExceptionHandler::handleBackgroundThreadException}.
     * <p>
     *
     * @apiNote Invoke this method early during application startup, before background work begins, to ensure consistent
     * crash handling across all threads.
     *
     * @throws SecurityException if a security manager denies setting the thread-level or default uncaught-exception handler.
     *
     * @see Thread#setUncaughtExceptionHandler(Thread.UncaughtExceptionHandler)
     * @see Thread#setDefaultUncaughtExceptionHandler(Thread.UncaughtExceptionHandler)
     */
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

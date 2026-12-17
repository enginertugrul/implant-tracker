package com.enginertugrul.implant_tracker.exception.handler;

import com.enginertugrul.implant_tracker.ui.util.JavaFXUtil;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;


/**
 * <p>Centralized uncaught-exception handling for JavaFX and background threads in the application.
 *
 * <p>Installs handlers that log failures, invoke {@link JavaFXUtil#popAppCrashAlert()}, and terminate the JavaFX runtime
 * via {@link Platform#exit()} when unexpected errors reach the uncaught-exception boundary.
 *
 * @implNote The handler of the JavaFX thread logs every {@code IllegalArgumentException} and {@code IndexOutOfBoundsException}
 * that started in MaterialFX code as a warning and ignores it, because MaterialFX controls throw them during normal use.
 * The messages are not checked, because the index in them depends on the content of the control.
 *
 * @see com.enginertugrul.implant_tracker.ImplantTrackerApp#start(Stage)
 * @see JavaFXUtil
 * @see Platform
 */
public class FatalExceptionHandler {



    private static final Logger LOGGER = LoggerFactory.getLogger(FatalExceptionHandler.class);

    private static final String MATERIALFX_PACKAGE = "io.github.palexdev.";
    private static final String APP_PACKAGE = "com.enginertugrul.implant_tracker.";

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

        if (isMaterialFxError(e)) {
            LOGGER.warn("Ignored an error that started in MaterialFX", e);
            return;
        }

        LOGGER.error("FX thread uncaught exception", e);
        JavaFXUtil.popAppCrashAlert();
        Platform.exit();
    }



    /**
     * Checks whether an error is an index or range error that started in MaterialFX code.
     * <p>
     * An error starts in MaterialFX if the first stack frame that belongs to MaterialFX or to this application belongs to
     * MaterialFX. An error in application code that MaterialFX calls, such as a list cell, therefore returns {@code false}.
     *
     * @param e the uncaught error; must not be {@code null}.
     * @return {@code true} if the application can ignore the error, {@code false} if it has to be handled as a crash.
     */
    static boolean isMaterialFxError(Throwable e) {

        if (!(e instanceof IllegalArgumentException || e instanceof IndexOutOfBoundsException)) {
            return false;
        }

        return Arrays.stream(e.getStackTrace())
                .map(StackTraceElement::getClassName)
                .filter(name -> name.startsWith(MATERIALFX_PACKAGE) || name.startsWith(APP_PACKAGE))
                .findFirst()
                .orElse("")
                .startsWith(MATERIALFX_PACKAGE);
    }



    private static void handleBackgroundThreadException(Thread t, Throwable e) {

        LOGGER.error("Uncaught exception in thread {}", t.getName(), e);
        Platform.runLater(() -> {
            JavaFXUtil.popAppCrashAlert();
            Platform.exit();
        });
    }



}

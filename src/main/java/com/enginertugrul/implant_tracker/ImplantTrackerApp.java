package com.enginertugrul.implant_tracker;

import com.enginertugrul.implant_tracker.config.AppConfig;
import com.enginertugrul.implant_tracker.config.DatabaseConfig;
import com.enginertugrul.implant_tracker.config.DependencyConfig;
import com.enginertugrul.implant_tracker.controller.interactive.LaunchingController;
import com.enginertugrul.implant_tracker.di.DependencyInjector;
import com.enginertugrul.implant_tracker.exception.ConfigurationException;
import com.enginertugrul.implant_tracker.ui.util.StartupErrorAlert;
import com.enginertugrul.implant_tracker.util.BackgroundExecutor;
import com.enginertugrul.implant_tracker.util.FontUtil;
import com.enginertugrul.implant_tracker.exception.handler.FatalExceptionHandler;
import com.enginertugrul.implant_tracker.util.JPAUtil;
//import fr.brouillard.oss.cssfx.CSSFX;
import io.github.palexdev.materialfx.theming.JavaFXThemes;
import io.github.palexdev.materialfx.theming.MaterialFXStylesheets;
import io.github.palexdev.materialfx.theming.UserAgentBuilder;
import io.github.palexdev.materialfx.theming.base.Theme;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;


/**
 * <p>Bootstraps the JavaFX application lifecycle by loading the configuration and initializing startup UI, database migration, dependency wiring, and global UI theming.
 * Starts by installing {@link com.enginertugrul.implant_tracker.exception.handler.FatalExceptionHandler} and loading
 * {@link com.enginertugrul.implant_tracker.config.AppConfig}; if the configuration is missing or incomplete, shows a dialog and exits.
 * Otherwise, loads fonts and the {@code Launching.fxml} view, then initializes the database, runs Flyway migrations and JPA initialization
 * on a virtual thread before injecting dependencies into the launching controller and routing to the first view on the JavaFX application thread.
 *
 * <p>During application stop, waits for running background tasks with {@link com.enginertugrul.implant_tracker.util.BackgroundExecutor#shutdown()},
 * then closes the persistence and connection pool resources with {@link com.enginertugrul.implant_tracker.util.JPAUtil#shutdown()}
 * and {@link com.enginertugrul.implant_tracker.config.DatabaseConfig#closeDataSource()}.
 *
 * @implNote Startup work that can block (migration, JPA factory creation, and dependency wiring) runs on a virtual thread, and UI updates
 * are posted back to the JavaFX thread via {@link javafx.application.Platform#runLater(Runnable)} to keep the UI responsive.
 *
 * @see com.enginertugrul.implant_tracker.exception.handler.FatalExceptionHandler
 * @see com.enginertugrul.implant_tracker.config.DatabaseConfig
 * @see com.enginertugrul.implant_tracker.util.JPAUtil
 * @see com.enginertugrul.implant_tracker.config.DependencyConfig
 * @see com.enginertugrul.implant_tracker.di.DependencyInjector
 * @see com.enginertugrul.implant_tracker.controller.interactive.LaunchingController
 */
public class ImplantTrackerApp extends Application {


    private static final Logger LOGGER = LoggerFactory.getLogger(ImplantTrackerApp.class);


    @Override
    public void start(Stage primaryStage) {

        FatalExceptionHandler.initialize();

        if (!loadConfig()) {
            Platform.exit();
            return;
        }

        FontUtil.loadFonts();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/enginertugrul/implant_tracker/view/interactive/Launching.fxml"));
        BorderPane launchingPane;
        try {
            launchingPane = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Scene loadingScene = new Scene(launchingPane);

        LaunchingController launchingController = loader.getController();


        Image appLogo = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/com/enginertugrul/implant_tracker/images/app-logo.png")));
        primaryStage.getIcons().clear();
        primaryStage.getIcons().add(appLogo);


        primaryStage.initStyle(StageStyle.TRANSPARENT);
        loadingScene.setFill(Color.TRANSPARENT);
        primaryStage.setScene(loadingScene);
        primaryStage.setResizable(true);
        primaryStage.centerOnScreen();
        primaryStage.show();


        Thread.startVirtualThread(() -> {
            try {

                DatabaseConfig.init(AppConfig.get());
                DatabaseConfig.getFlyway().migrate();

                JPAUtil.init();
                DependencyConfig.configureDependencies(JPAUtil.getEntityManagerFactory());

                DependencyInjector.injectDependencies(launchingController);




                Platform.runLater(() -> {
                    launchingController.routeToInitialView(primaryStage);

                    UserAgentBuilder.builder()
                            .themes(new Theme[]{JavaFXThemes.MODENA})
                            .themes(MaterialFXStylesheets.forAssemble(true))
                            .setDeploy(true)
                            .setResolveAssets(true)
                            .build()
                            .setGlobal();

                    // For development environment.
                    // Applies CSS to ui components while app is running by IDE.
//                        CSSFX.start();

                });

            } catch (Exception ex) {
                LOGGER.error("Background initialization failed during application startup", ex);
                Platform.runLater(() -> {
                    StartupErrorAlert.showStartupFailure(ex, AppConfig.get().path(), getHostServices());
                    Platform.exit();
                });
            }
        });
    }

    private boolean loadConfig() {
        try {
            AppConfig.load();
            return true;
        } catch (ConfigurationException ex) {
            LOGGER.error("Configuration could not be loaded", ex);
            boolean templateCreated = ex.getReason() == ConfigurationException.Reason.FILE_NOT_FOUND
                    && createConfigTemplate(ex.getConfigPath());
            StartupErrorAlert.showConfigError(ex, templateCreated, getHostServices());
            return false;
        }
    }

    private boolean createConfigTemplate(Path path) {
        try {
            AppConfig.createTemplate(path);
            return true;
        } catch (IOException ex) {
            LOGGER.error("Config template could not be created at {}", path, ex);
            return false;
        }
    }

    @Override
    public void stop() {
        BackgroundExecutor.shutdown(); // waits for running tasks, so it must come before the database is closed
        JPAUtil.shutdown();
        DatabaseConfig.closeDataSource();
    }

}

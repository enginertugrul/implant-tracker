package com.enginertugrul.implant_tracker;

import com.enginertugrul.implant_tracker.config.DatabaseConfig;
import com.enginertugrul.implant_tracker.config.DependencyConfig;
import com.enginertugrul.implant_tracker.controller.interactive.LaunchingController;
import com.enginertugrul.implant_tracker.di.DependencyInjector;
import com.enginertugrul.implant_tracker.util.FontUtil;
import com.enginertugrul.implant_tracker.exception.handler.FatalExceptionHandler;
import com.enginertugrul.implant_tracker.util.JPAUtil;
import com.enginertugrul.implant_tracker.ui.util.JavaFXUtil;
//import fr.brouillard.oss.cssfx.CSSFX;
import io.github.palexdev.materialfx.theming.JavaFXThemes;
import io.github.palexdev.materialfx.theming.MaterialFXStylesheets;
import io.github.palexdev.materialfx.theming.UserAgentBuilder;
import io.github.palexdev.materialfx.theming.base.Theme;
import jakarta.persistence.EntityManagerFactory;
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
import java.util.Objects;

public class ImplantTrackerApp extends Application {


    private static final Logger LOGGER = LoggerFactory.getLogger(ImplantTrackerApp.class);


    @Override
    public void start(Stage primaryStage) {

        FatalExceptionHandler.initialize();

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

                DatabaseConfig.getFlyway().migrate();

                EntityManagerFactory emf = JPAUtil.getEntityManagerFactory();
                DependencyConfig.configureDependencies(emf);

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
                JavaFXUtil.popAppCrashAlert();
                Platform.exit();
            }
        });
    }

    @Override
    public void stop() {
        JPAUtil.shutdown();
        DatabaseConfig.closeDataSource();
    }

}

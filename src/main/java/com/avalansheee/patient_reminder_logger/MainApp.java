package com.avalansheee.patient_reminder_logger;


import com.avalansheee.patient_reminder_logger.controller.InteractiveController;
import com.avalansheee.patient_reminder_logger.di.DependencyInjector;
import com.avalansheee.patient_reminder_logger.di.ServiceLocator;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.repository.appointment.IAppointmentRepository;
import com.avalansheee.patient_reminder_logger.repository.appointment.AppointmentRepositoryImpl;
import com.avalansheee.patient_reminder_logger.repository.admin.AdminRepositoryImpl;
import com.avalansheee.patient_reminder_logger.repository.admin.IAdminRepository;
import com.avalansheee.patient_reminder_logger.repository.patient.IPatientRepository;
import com.avalansheee.patient_reminder_logger.repository.patient.PatientRepositoryImpl;
import com.avalansheee.patient_reminder_logger.service.appointment.IAppointmentService;
import com.avalansheee.patient_reminder_logger.service.appointment.AppointmentServiceImpl;
import com.avalansheee.patient_reminder_logger.service.admin.AdminServiceImpl;
import com.avalansheee.patient_reminder_logger.service.admin.IAdminService;
import com.avalansheee.patient_reminder_logger.service.patient.IPatientService;
import com.avalansheee.patient_reminder_logger.service.patient.PatientServiceImpl;
import com.avalansheee.patient_reminder_logger.utils.JPAUtil;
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
import fr.brouillard.oss.cssfx.CSSFX;



public class MainApp extends Application {


    @Override
    public void start(Stage primaryStage) throws Exception {

        try {
            DatabaseConfig.getFlyway().migrate();
        } catch (Exception e) {
            System.err.println("Database migration failed: " + e.getMessage());
            // Continue with application startup even if migration fails
        }

//        CSSFX.start(); // for only development environment. Increases RAM usage!

        EntityManagerFactory emf = JPAUtil.getEntityManagerFactory();




        IAdminRepository adminRepository = new AdminRepositoryImpl();
        IAdminService adminService = new AdminServiceImpl(emf, adminRepository);

        IAppointmentRepository appointmentRepository = new AppointmentRepositoryImpl();
        IAppointmentService appointmentService = new AppointmentServiceImpl(emf, appointmentRepository);

        IPatientRepository patientRepository = new PatientRepositoryImpl();
        IPatientService patientService = new PatientServiceImpl(emf, patientRepository);

        ServiceLocator locator = ServiceLocator.getInstance();
        locator.registerService(IAdminService.class, adminService);
        locator.registerService(IAppointmentService.class, appointmentService);
        locator.registerService(IPatientService.class, patientService);





        FXMLLoader loader = null;
        long adminCount = adminService.getAdminCount();
        try {
            if (adminCount == 0) {
                loader = new FXMLLoader(getClass().getResource(ViewFile.ADMIN_PANEL_PAGE.getFileName()));
            } else {
                loader = new FXMLLoader(getClass().getResource(ViewFile.LOGIN_PAGE.getFileName()));
            }
        } catch (ServiceException se) {
            // will be modified later .
        }



        BorderPane initialPane = loader.load();


        InteractiveController controller = loader.getController();
        DependencyInjector.injectDependencies(controller);

        Image appLogo = new Image(getClass().getResourceAsStream("/com/avalansheee/patient_reminder_logger/images/app-logo.png"));
        primaryStage.getIcons().add(appLogo);


        Scene loginScene = new Scene(initialPane);

        primaryStage.setScene(loginScene);

        primaryStage.centerOnScreen();
        primaryStage.initStyle(StageStyle.TRANSPARENT);
        primaryStage.isAlwaysOnTop();
        loginScene.setFill(Color.TRANSPARENT);
        primaryStage.show();

        Platform.runLater(() -> {
            UserAgentBuilder.builder()
                    .themes(new Theme[]{JavaFXThemes.MODENA})
                    .themes(MaterialFXStylesheets.forAssemble(true))
                    .setDeploy(true)
                    .setResolveAssets(true)
                    .build()
                    .setGlobal();
        });

    }

    @Override
    public void stop() {
        JPAUtil.shutdown();
        DatabaseConfig.closeDataSource();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

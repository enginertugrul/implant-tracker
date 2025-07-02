package com.avalansheee.patient_reminder_logger;


import com.avalansheee.patient_reminder_logger.controller.InteractiveController;
import com.avalansheee.patient_reminder_logger.di.DependencyInjector;
import com.avalansheee.patient_reminder_logger.di.ServiceLocator;
import com.avalansheee.patient_reminder_logger.repository.AdminRepository;
import com.avalansheee.patient_reminder_logger.repository.AdminRepositoryImpl;
import com.avalansheee.patient_reminder_logger.service.AdminService;
import com.avalansheee.patient_reminder_logger.service.AdminServiceImpl;
import com.avalansheee.patient_reminder_logger.utils.JPAUtil;
import jakarta.persistence.EntityManagerFactory;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;




public class MainApp extends Application {

    public static boolean authenticated = false;


    @Override
    public void start(Stage primaryStage) throws Exception {


        EntityManagerFactory emf = JPAUtil.getEntityManagerFactory();

        AdminRepository adminRepository = new AdminRepositoryImpl();
        AdminService adminService = new AdminServiceImpl(adminRepository,emf);


        AppointmentRepository repo = new AppointmentRepositoryImpl();
        AppointmentService appointmentService = new AppointmentServiceImpl(repo);

        ServiceLocator locator = ServiceLocator.getInstance();
        locator.registerService(AdminService.class, adminService);
        locator.registerService(AppointmentService.class, appointmentService);




        FXMLLoader loader = new FXMLLoader(getClass().getResource(ViewFile.LOGIN_PAGE.getFileName()));
        BorderPane loginPane = loader.load();


        InteractiveController controller = loader.getController();
        DependencyInjector.injectDependencies(controller);

        Image appLogo = new Image(getClass().getResourceAsStream("/com/avalansheee/patient_reminder_logger/images/app-logo.png"));
        primaryStage.getIcons().add(appLogo);



        Scene loginScene = new Scene(loginPane);

        primaryStage.setScene(loginScene);

        primaryStage.centerOnScreen();
        primaryStage.initStyle(StageStyle.TRANSPARENT);
        primaryStage.isAlwaysOnTop();
        loginScene.setFill(Color.TRANSPARENT);
        primaryStage.show();



    }

    @Override
    public void stop() {
        JPAUtil.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

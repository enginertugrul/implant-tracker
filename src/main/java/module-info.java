module com.avalansheee.patient_reminder_logger {

    requires java.sql;
    requires mysql.connector.j;
    requires javafx.media;
    requires MaterialFX;
    requires org.controlsfx.controls;

    opens com.avalansheee.patient_reminder_logger to javafx.fxml;
    exports com.avalansheee.patient_reminder_logger;
}
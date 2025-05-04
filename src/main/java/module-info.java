module com.avalansheee.patient_reminder_logger {

    requires mysql.connector.j;
    requires javafx.media;
    requires MaterialFX;
    requires org.controlsfx.controls;
    requires com.zaxxer.hikari;
    requires java.sql;

    opens com.avalansheee.patient_reminder_logger to javafx.fxml;
    exports com.avalansheee.patient_reminder_logger;
}
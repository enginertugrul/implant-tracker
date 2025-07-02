module com.avalansheee.patient_reminder_logger {

    requires mysql.connector.j;
    requires javafx.media;
    requires MaterialFX;
    requires org.controlsfx.controls;
    requires com.zaxxer.hikari;
    requires jakarta.persistence;
    requires flyway.core;
    requires org.hibernate.orm.core;

    opens com.avalansheee.patient_reminder_logger to javafx.fxml;
    exports com.avalansheee.patient_reminder_logger;
    exports com.avalansheee.patient_reminder_logger.controller;
    opens com.avalansheee.patient_reminder_logger.controller to javafx.fxml;
    exports com.avalansheee.patient_reminder_logger.controller.alert;
    opens com.avalansheee.patient_reminder_logger.controller.alert to javafx.fxml;
    opens com.avalansheee.patient_reminder_logger.model to org.hibernate.orm.core , javafx.base;
    exports com.avalansheee.patient_reminder_logger.di.aware;
    opens com.avalansheee.patient_reminder_logger.di.aware to javafx.fxml;
}
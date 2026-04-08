module com.avalansheee.patient_reminder_logger {

    requires mysql.connector.j;
    requires javafx.media;
    requires MaterialFX;
    requires com.zaxxer.hikari;
    requires jakarta.persistence;
    requires flyway.core;
    requires org.hibernate.orm.core;
//    requires fr.brouillard.oss.cssfx;
    requires jbcrypt;
    requires static lombok;
    requires org.slf4j;
    requires javafx.fxml;

    opens com.avalansheee.patient_reminder_logger to javafx.fxml;
    exports com.avalansheee.patient_reminder_logger;
    exports com.avalansheee.patient_reminder_logger.controller;
    opens com.avalansheee.patient_reminder_logger.controller to javafx.fxml;
    exports com.avalansheee.patient_reminder_logger.controller.alert;
    opens com.avalansheee.patient_reminder_logger.controller.alert to javafx.fxml;
    opens com.avalansheee.patient_reminder_logger.model.entity to javafx.base, org.hibernate.orm.core;
    opens db.migration;
    exports com.avalansheee.patient_reminder_logger.model.dto.admin;
    exports com.avalansheee.patient_reminder_logger.model.dto.appointment;
    exports com.avalansheee.patient_reminder_logger.model.dto.patient;
    exports com.avalansheee.patient_reminder_logger.controller.interactive;
    opens com.avalansheee.patient_reminder_logger.controller.interactive to javafx.fxml;
}
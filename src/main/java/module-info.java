module com.enginertugrul.implant_tracker {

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

    opens com.enginertugrul.implant_tracker to javafx.fxml;
    exports com.enginertugrul.implant_tracker;
    exports com.enginertugrul.implant_tracker.controller;
    opens com.enginertugrul.implant_tracker.controller to javafx.fxml;
    exports com.enginertugrul.implant_tracker.controller.alert;
    opens com.enginertugrul.implant_tracker.controller.alert to javafx.fxml;
    opens com.enginertugrul.implant_tracker.model.entity to javafx.base, org.hibernate.orm.core;
    opens db.migration;
    exports com.enginertugrul.implant_tracker.model.dto.admin;
    exports com.enginertugrul.implant_tracker.model.dto.appointment;
    exports com.enginertugrul.implant_tracker.model.dto.patient;
    exports com.enginertugrul.implant_tracker.controller.interactive;
    opens com.enginertugrul.implant_tracker.controller.interactive to javafx.fxml;
    exports com.enginertugrul.implant_tracker.config;
    opens com.enginertugrul.implant_tracker.config to javafx.fxml;
    exports com.enginertugrul.implant_tracker.enums;
    opens com.enginertugrul.implant_tracker.enums to javafx.fxml;
    opens com.enginertugrul.implant_tracker.ui to javafx.fxml;
    exports com.enginertugrul.implant_tracker.ui.alert;
    opens com.enginertugrul.implant_tracker.ui.alert to javafx.fxml;
    exports com.enginertugrul.implant_tracker.transaction;
    opens com.enginertugrul.implant_tracker.transaction to javafx.fxml;
}
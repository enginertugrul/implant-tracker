package com.enginertugrul.implant_tracker.controller.alert;

import com.enginertugrul.implant_tracker.ui.alert.Alert;
import com.enginertugrul.implant_tracker.controller.BaseController;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;



/**
 * Abstract base for alert dialog controllers that render {@link com.enginertugrul.implant_tracker.ui.alert.Alert} data.
 * Subclasses provide label accessors so the shared label population logic can remain centralized.
 *
 * @see com.enginertugrul.implant_tracker.ui.alert.Alert
 * @see com.enginertugrul.implant_tracker.controller.BaseController
 */

public abstract class AlertController extends BaseController {


    @FXML protected MFXButton okButton;

    protected abstract Label getTitleLabel();
    protected abstract Label getHeaderLabel();
    protected abstract Label getBodyLabel();


    /**
     * Populates the alert labels with the values from the provided {@code Alert}.
     * The labels are obtained via {@code getTitleLabel()}, {@code getHeaderLabel()}, and {@code getBodyLabel()}.
     *
     * @param alert the alert data to display; must not be {@code null}.
     *
     * @throws NullPointerException if {@code alert} is {@code null}.
     * @throws NullPointerException if any label accessor returns {@code null}.
     *
     * @see com.enginertugrul.implant_tracker.ui.alert.Alert
     */
    public void setupAlertLabels(Alert alert) {
        getTitleLabel().setText(alert.getTitle());
        getHeaderLabel().setText(alert.getHeader());
        getBodyLabel().setText(alert.getContent());
    }

    public Boolean getResult() {
        return false;
    }



}

package com.avalansheee.patient_reminder_logger.controller;


import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.util.Duration;



public class LaunchingController extends InteractiveController{

    @FXML private BorderPane mainPane;
    @FXML private AnchorPane demoPane;
    @FXML private Label launchLabel;

    private Timeline dotsTimeline;
    private String baseText = "Uygulama Başlatılıyor";
    private int dots = 3;
    private boolean decreasing = true;

    @FXML
    private void initialize(){

        curveEdgesOnRegion(mainPane, 25 ,25);

        String full = launchLabel.getText() == null ? baseText : launchLabel.getText().trim();
        baseText = full.replaceAll("\\.+\\s*$", "").trim();


        launchLabel.setText(baseText + " " + ".".repeat(dots));


        dotsTimeline = new Timeline(new KeyFrame(Duration.millis(400), e -> updateDots()));
        dotsTimeline.setCycleCount(Timeline.INDEFINITE);
        dotsTimeline.play();
    }

    private void updateDots() {
        if (decreasing) {
            dots--;
            if (dots <= 1) {
                dots = 1;
                decreasing = false;
            }
        } else {
            dots++;
            if (dots >= 3) {
                dots = 3;
                decreasing = true;
            }
        }
        launchLabel.setText(baseText + " " + ".".repeat(dots));
    }

    @Override
    protected void disposeEventHandlers() {
        if (dotsTimeline != null) {
            dotsTimeline.pause();
            dotsTimeline.stop();
            dotsTimeline = null;
        }
    }
}

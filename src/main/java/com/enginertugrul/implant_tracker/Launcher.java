package com.enginertugrul.implant_tracker;

import javafx.application.Application;


/**
 * JavaFX launcher entry point that delegates to {@link com.enginertugrul.implant_tracker.ImplantTrackerApp} startup.
 *
 * @implNote The implementation is a minimal launcher to satisfy packaging and runtime entry requirements while keeping UI initialization in {@code ImplantTrackerApp}.
 *
 * @see com.enginertugrul.implant_tracker.ImplantTrackerApp
 * @see javafx.application.Application
 */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(ImplantTrackerApp.class,args);
    }
}

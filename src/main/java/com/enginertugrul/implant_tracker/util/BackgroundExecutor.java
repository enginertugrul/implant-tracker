package com.enginertugrul.implant_tracker.util;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


/**
 * Holds the single executor for background work that must finish before the database is closed.
 *
 * <p>Each task runs on its own virtual thread. {@link #shutdown()} waits for running tasks, so the database can be closed
 * safely afterwards.
 *
 * <p>Thread safety: the executor is created when the class is initialized and never replaced, and
 * {@link ExecutorService} accepts tasks from any thread.
 *
 * @apiNote Pass {@link #get()} to {@link java.util.concurrent.CompletableFuture#supplyAsync} and return to the JavaFX
 * application thread with {@link javafx.application.Platform#runLater(Runnable)} before changing the UI.
 *
 * @see com.enginertugrul.implant_tracker.ImplantTrackerApp#stop()
 */
public final class BackgroundExecutor {

    private static final ExecutorService EXECUTOR = Executors.newVirtualThreadPerTaskExecutor();

    private BackgroundExecutor() {
    }


    /**
     * Returns the shared executor.
     *
     * @return the executor; never {@code null}. After {@link #shutdown()}, it rejects new tasks with a
     *         {@link java.util.concurrent.RejectedExecutionException}.
     */
    public static Executor get() {
        return EXECUTOR;
    }


    /**
     * Stops accepting new tasks and waits until all running tasks are finished.
     *
     * <p><b>Blocks the calling thread.</b> Call it only when the application stops, before the database is closed.
     */
    public static void shutdown() {
        EXECUTOR.close();
    }
}
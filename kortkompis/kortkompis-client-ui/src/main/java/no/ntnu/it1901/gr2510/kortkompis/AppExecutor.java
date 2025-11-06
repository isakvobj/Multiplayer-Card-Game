package no.ntnu.it1901.gr2510.kortkompis;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class AppExecutor {
    private AppExecutor() { }

    /**
     * Shared cached thread pool for running background or blocking
     * I/O tasks outside the JavaFX Application Thread. Threads are
     * marked as daemon so they don't prevent the application from existing.
     */
    public static final ExecutorService IO
    = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "io-");
            t.setDaemon(true);
            return t;
        });
}

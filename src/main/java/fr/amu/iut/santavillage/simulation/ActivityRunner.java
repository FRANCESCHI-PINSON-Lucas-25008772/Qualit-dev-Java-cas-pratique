package fr.amu.iut.santavillage.simulation;

import fr.amu.iut.santavillage.model.building.Building;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Runs the activities of the buildings in parallel, one task per building, on a pool of threads.
 * <p>
 * It is safe because a character is in one building only, and the only object shared between buildings,
 * the storehouse used by the candy shops, is synchronized. The events are given back in the order of the
 * buildings, whatever the order in which the threads finish, so the result does not depend on the threads.
 *
 * @author Kalvin Duran
 * @version 1.0
 */
public final class ActivityRunner implements AutoCloseable {

    private final ExecutorService executor;

    /**
     * Creates a runner with one thread per available processor.
     */
    public ActivityRunner() {
        this(Runtime.getRuntime().availableProcessors());
    }

    /**
     * Creates a runner.
     *
     * @param threads the number of threads, at least 1
     * @throws IllegalArgumentException if there is no thread
     */
    public ActivityRunner(int threads) {
        if (threads < 1) {
            throw new IllegalArgumentException("At least one thread is needed.");
        }
        AtomicInteger count = new AtomicInteger();
        this.executor = Executors.newFixedThreadPool(threads, task -> {
            Thread thread = new Thread(task, "activities-" + count.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Makes every building run its activities for one turn, in parallel, and waits for all of them.
     *
     * @param buildings the buildings
     * @return what happened, in the order of the buildings
     * @throws IllegalStateException if an activity failed or the thread was interrupted
     */
    public List<String> run(List<? extends Building> buildings) {
        List<Callable<List<String>>> tasks = new ArrayList<>(buildings.size());
        for (Building building : buildings) {
            tasks.add(building::runActivities);
        }
        List<String> happened = new ArrayList<>();
        try {
            for (Future<List<String>> result : executor.invokeAll(tasks)) {
                happened.addAll(result.get());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("The turn was interrupted.", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("An activity failed: " + e.getCause().getMessage(), e.getCause());
        }
        return happened;
    }

    /** Stops the threads. The runner cannot be used afterwards. */
    @Override
    public void close() {
        executor.shutdownNow();
    }

    /**
     * Tells whether the runner was closed.
     *
     * @return {@code true} once closed
     */
    public boolean isClosed() {
        return executor.isShutdown();
    }
}

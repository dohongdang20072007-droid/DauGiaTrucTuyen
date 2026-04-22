package Concurrency;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
public class BidExecutor {  private static final ExecutorService executor = Executors.newFixedThreadPool(10);

    public static void submitBid(Runnable task) {
        executor.submit(task);
    }

    public static void shutdown() {
        executor.shutdown();
    }
}
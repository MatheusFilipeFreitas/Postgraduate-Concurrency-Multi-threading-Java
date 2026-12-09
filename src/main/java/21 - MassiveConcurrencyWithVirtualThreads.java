import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

class MassiveConcurrencyWithVirtualThreads {

    class TimeCounter {
        private static long startTime;
        private static long endTime;

        static void startTimer() {
            startTime = System.nanoTime();
        }

        static void endTimer() {
            endTime = System.nanoTime();
        }

        static long getElapsedTime() {
            return (endTime - startTime) / 1_000_000;
        }
    }

    void main() {
        usingVirtualThreads();
    }

    private void usingVirtualThreads() {
        TimeCounter.startTimer();

        // Simulating 200.000 requests, each one being executed in one thread
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, 200_000).forEach(i -> {
               executor.submit(() -> {
                   // Simulating a IO job (getting data from database)
                   try {
                       Thread.sleep(1000);
                   } catch (InterruptedException e) {
                       Thread.currentThread().interrupt();
                   }
               });
            });
        }// it guarantees that all tasks were executed before continuing

        TimeCounter.endTimer();

        IO.println("200.000 requests processed in " + TimeCounter.getElapsedTime() + "ms");
    }
}

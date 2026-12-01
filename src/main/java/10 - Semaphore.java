import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

class Semaphore {

    class ConnectionPool {
        private final java.util.concurrent.Semaphore semaphore;

        ConnectionPool(int maxConnections) {
            this.semaphore = new java.util.concurrent.Semaphore(maxConnections, true);
        }

        public void useConnection(int threadId) throws InterruptedException {
            semaphore.acquire(); //acquire permission
            try {
                IO.println("Thread " + threadId + " is got connection pool");
                Thread.sleep(2000);
                IO.println("Thread " + threadId + " leaved connection pool");
            } finally {
                semaphore.release(); // release permission
            }
        }
    }

    void main () {
        // only 3 connections simultaneously
        ConnectionPool pool = new ConnectionPool(3);

        try (ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, 10).forEach(i -> {
               executorService.submit(() -> {
                  try {
                      pool.useConnection(i);
                  } catch (InterruptedException e) {
                      Thread.currentThread().interrupt();
                  }
               });
            });
        }
    }
}

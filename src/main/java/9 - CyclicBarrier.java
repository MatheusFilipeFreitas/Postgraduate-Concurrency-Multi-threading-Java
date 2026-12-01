import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

class CyclicBarrier {
    private int numberOfWorkers = 3;

    class Worker implements Runnable {
        private final int id;
        private final java.util.concurrent.CyclicBarrier barrier;

        Worker(int id, java.util.concurrent.CyclicBarrier barrier) {
            this.id = id;
            this.barrier = barrier;
        }

        @Override
        public void run() {
            try {
                // data processing
                IO.println("Worker " + id + " started phase 1");
                Thread.sleep(1000 + (id * 500));
                IO.println("Worker " + id + " finished phase 1");
                barrier.await();

                // data validation
                IO.println("Worker " + id + " started phase 2");
                Thread.sleep(1000 + (id * 500));
                IO.println("Worker " + id + " finished phase 2");
                barrier.await();

                IO.println("Worker  " + id + " finished.");

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (BrokenBarrierException e) {
                throw new RuntimeException(e);
            }
        }
    }

    void main() {
        usingCyclicBarrer();
    }

    private void usingCyclicBarrer() {
        Runnable barrierAction = () -> {
            IO.println("--- All workers concluded phase ---");
        };
        java.util.concurrent.CyclicBarrier barrier = new java.util.concurrent.CyclicBarrier(numberOfWorkers, barrierAction);

        try (ExecutorService executor = Executors.newFixedThreadPool(numberOfWorkers)) {
            for (int i = 0; i < numberOfWorkers; i++) {
                executor.submit(new Worker(i, barrier));
            }
        }
    }
}

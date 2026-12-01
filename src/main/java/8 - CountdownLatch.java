import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

class CountdownLatch {
    private int numberOfServices = 3; // used for starting multiple services using count

    class ServiceInitializer implements Runnable {
        private final String serviceName;
        private final CountDownLatch countDownLatch;
        private final int startTime;

        private ServiceInitializer(String serviceName, CountDownLatch countDownLatch, int startTime) {
            this.serviceName = serviceName;
            this.countDownLatch = countDownLatch;
            this.startTime = startTime;
        }

        @Override
        public void run() {
            try {
                IO.println("Starting service " + serviceName);
                Thread.sleep(startTime);
                IO.println("Service finished " + serviceName);
                countDownLatch.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }


    void main(String[] args) throws InterruptedException {
        initializeCountdownLatch();
    }

    private void initializeCountdownLatch() throws InterruptedException {
        CountDownLatch countDownLatch = new CountDownLatch(numberOfServices);

        try (ExecutorService executor = Executors.newFixedThreadPool(numberOfServices)) {
            executor.submit(new ServiceInitializer("DatabaseService", countDownLatch, 3000));
            executor.submit(new ServiceInitializer("CacheService", countDownLatch, 5000));
            executor.submit(new ServiceInitializer("MessagingService", countDownLatch, 7000));

            IO.println("Principal thread waiting services to start");
            countDownLatch.await();
            IO.println("All services are up");
        }
    }

}

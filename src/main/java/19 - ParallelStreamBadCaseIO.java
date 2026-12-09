import java.util.List;
import java.util.stream.IntStream;

class ParallelStreamBadCaseIO {
    private final List<Integer> ids = IntStream.range(0, 20).boxed().toList();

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
        usingParallelStreams();
    }

    private void usingParallelStreams() {
        TimeCounter.startTimer();

        ids.parallelStream().forEach(id -> {
            // simulation of network blocking task
            try{
                IO.println("Searching data from id: " + id + " in " + Thread.currentThread().getName());
                Thread.sleep(1000);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        });

        TimeCounter.endTimer();

        IO.println("Elapsed time: " + TimeCounter.getElapsedTime() + "ms");
        // it will run, but it will take more time than expected
    }
}

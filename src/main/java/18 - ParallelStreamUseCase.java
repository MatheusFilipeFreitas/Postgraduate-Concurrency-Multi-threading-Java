import java.util.List;
import java.util.stream.LongStream;

class ParallelStreamUseCase {
    private final List<Long> numbers = LongStream.rangeClosed(1, 10_000_000)
            .boxed()
            .toList();

    private static boolean isPrime(long number) {
        if (number <= 1) return false;
        for (int j = 2; j * j <= number; j++) {
            if (number % j == 0) return false;
        }
        return true;
    }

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

        static void clearTimer() {
            startTime = 0;
            endTime = 0;
        }
    }

    void main() {
        // CPU bound, stateless and task can be divided
        usingSequentialExecution();
        TimeCounter.clearTimer();
        usingParallelStreams();
    }

    private void usingParallelStreams() {
        TimeCounter.startTimer();
        long sum = numbers.parallelStream()
                .filter(ParallelStreamUseCase::isPrime)
                .mapToLong(n -> n * n)
                .sum();
        TimeCounter.endTimer();
        IO.println("Result in parallel stream: " + sum + " lasted: " + TimeCounter.getElapsedTime() + "ms");
    }

    private void usingSequentialExecution() {
        TimeCounter.startTimer();
        long sum = numbers.stream()
                .filter(ParallelStreamUseCase::isPrime)
                .mapToLong(n -> n * n)
                .sum();
        TimeCounter.endTimer();
        IO.println("Result in sequential execution: " + sum + " lasted: " + TimeCounter.getElapsedTime() + "ms");
    }
}

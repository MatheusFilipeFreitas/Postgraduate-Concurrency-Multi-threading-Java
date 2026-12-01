import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;
import java.util.stream.LongStream;

class ForkJoinSum {
    private long[] numbers = LongStream.rangeClosed(1, 1_000_000).toArray();
    private long result = 0;

    public static class CountdownRegister {
        private static long startTime;
        private static long endTime;

        public static void startCountDown() {
            startTime = System.currentTimeMillis();
        }

        public static void stopCountDown() {
            endTime = System.currentTimeMillis();
        }

        public static void getExecutionTime() {
             IO.println("Execution time: " + (endTime - startTime) + "ms");
        }
    }

    public class SumTask extends RecursiveTask<Long> {
        private static final int THRESHOLD = 10_000;
        private final long[] array;
        private final int start;
        private final int end;
        SumTask(long[] array, int start, int end) {
            this.array = array;
            this.start = start;
            this.end = end;
        }

        @Override
        protected Long compute() {
            int length = end - start;
            if (length <= THRESHOLD) {
                // solve directly (array is not too long)
                long sum = 0;
                for (int i = start; i < end; i++) {
                    sum += array[i];
                }

                return sum;
            }

            // use recursive
            int mid = start + length / 2;
            SumTask leftTask = new SumTask(array, start, mid);
            SumTask rightTask = new SumTask(array, mid, end);

            leftTask.fork(); // send to execute task async
            long resultRight = rightTask.compute(); // solve directly
            long resultLeft = leftTask.join(); // wait for response

            return resultRight + resultLeft;
        }
    }

    void main () {
        usingForJoinPool();
    }

    private void usingForJoinPool () {
        try (ForkJoinPool pool = ForkJoinPool.commonPool()) {
            CountdownRegister.startCountDown();
            // run operation
            runOperation(pool);
            CountdownRegister.stopCountDown();

            IO.println("Result: " + result);
            CountdownRegister.getExecutionTime();
        }
    }

    private void runOperation (ForkJoinPool pool) {
        result = pool.invoke(new SumTask(numbers, 0, numbers.length));
    }
}

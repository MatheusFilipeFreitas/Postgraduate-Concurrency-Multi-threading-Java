import java.util.concurrent.RecursiveTask;
import java.util.stream.LongStream;

class ForkJoinPool {
    private long[] numbers = LongStream.rangeClosed(1, 1_000_000).toArray();

    class SumTask extends RecursiveTask<Long> {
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

    void main() {
        for(int i = 0; i < numbers.length; i++) numbers[i] = numbers[i] + 1;
        usingCommonPool();
        usingCustomPool();
    }

    private void usingCommonPool() {
        java.util.concurrent.ForkJoinPool commonPool = java.util.concurrent.ForkJoinPool.commonPool();
        IO.println("Common pool parallelism: " + commonPool.getParallelism());
        long resultCommon = commonPool.invoke(new SumTask(numbers, 0, numbers.length - 1));
        IO.println("Common pool result: " + resultCommon);
    }

    private void usingCustomPool() {
        int customParallelism = 4;
        try (java.util.concurrent.ForkJoinPool commonPool = new java.util.concurrent.ForkJoinPool(customParallelism)) {
            IO.println("Custom pool parallelism: " + commonPool.getParallelism());
            long resultCommon = commonPool.invoke(new SumTask(numbers, 0, numbers.length - 1));
            IO.println("Custom pool result: " + resultCommon);
        }
    }
}

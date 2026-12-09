import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

class ParallelStreamBadCaseStateful {

    void main() {
        usingParallelWrongWay();
        usingParallelRightWay();
    }

    private void usingParallelWrongWay() {
        List<Integer> list = new ArrayList<Integer>();
        // incorrect:
        // execution order is not guaranteed
        // so multiple threads will modify a non-thread-safe list
        IntStream.range(0, 1000).parallel().forEach(list::add);

        IO.println("Wrong result: " + list.size());
    }

    private void usingParallelRightWay() {
        List<Integer> list = IntStream.range(0, 1000).parallel().boxed().toList();
        // correct:
        // use thread-safe collectors
        IO.println("Right result: " + list.size());
    }
}

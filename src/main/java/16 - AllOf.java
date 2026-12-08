import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

class AllOf {
    static CompletableFuture<String> downloadData(String source) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                int delay = 1000 + (int) (Math.random() * 1000);
                Thread.sleep(delay);
                IO.println("Data arrived after: " + delay + "ms");
            } catch (Exception e) {}
            return "Data of " + source;
        });
    }

    void main() {
        List<String> sources = List.of("API_1", "API_2", "API_3", "API_4");

        List<CompletableFuture<String>> futures = sources.stream()
                .map(AllOf::downloadData)
                .toList();

        // allOf returns CompletableFuture<Void> and it only tells that all tasks finished.
        CompletableFuture<Void> allDoneFuture = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));

        // process original futures list, after allDoneFuture.
        CompletableFuture<List<String>> allResultsFuture = allDoneFuture.thenApply(v ->
            futures.stream()
                    .map(CompletableFuture::join) // safe: we know that all are done
                    .toList()
        );

        List<String> results = allResultsFuture.join();
        IO.println("All results: " + results);
    }
}

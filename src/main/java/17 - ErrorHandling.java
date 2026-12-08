import java.util.concurrent.CompletableFuture;

class ErrorHandling {
    void main() {
        usingExceptionally();
        usingHandle();
    }

    private void usingHandle() {
        // process success or failure, like finally
        CompletableFuture<String> futureWithFallback = CompletableFuture.supplyAsync(() -> {
            if (Math.random() < 0.5) {
                throw new RuntimeException("Failure while simulating");
            }
            return "Success";
        }).handle((String result, Throwable ex) -> {
            if (ex != null) {
                System.err.println("Error: " + ex.getMessage());
                return "Error trying to process";
            }

            return "Success while processing " + result;
        });

        IO.println("Result handle: " + futureWithFallback.join());
    }

    private void usingExceptionally() {
        // fallback, like a catch
        CompletableFuture<String> futureWithFallback = CompletableFuture.supplyAsync(() -> {
            if (Math.random() < 0.5) {
                throw new RuntimeException("Failure while simulating");
            }
            return "Success";
        }).exceptionally(ex -> {
            System.err.println(ex.getMessage());
            return "Failure while simulating";
        });

        IO.println("Result exceptionally: " + futureWithFallback.join());
    }
}

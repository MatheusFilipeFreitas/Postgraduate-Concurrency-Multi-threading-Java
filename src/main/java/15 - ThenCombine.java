import java.util.concurrent.CompletableFuture;

class ThenCombine {
    static CompletableFuture<String> getOrderHistory() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(1000);
            } catch (Exception e) { }
            return "Order Histories";
        });
    }

    static CompletableFuture<String> getShippingPreferences() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(1200);
            } catch (Exception e) {}
            return "Shipping Preferences";
        });
    }

    void main() {
        IO.println("Getting customer's data");

        CompletableFuture<String> customerDataFuture =
                getOrderHistory().thenCombine(getShippingPreferences(), (history, prefs) -> {
                    return "Customer data: \n" + history + "\n" + prefs;
                });

        String customerData = customerDataFuture.join();
        IO.println(customerData);
    }
}

import java.util.concurrent.CompletableFuture;

class ThenApplyVsThenCompose {
    record User(int id, String name) {}
    record Profile(int userId, String details) {}

    static CompletableFuture<User> getUserById(int id) {
        return CompletableFuture.supplyAsync(() -> {
           IO.println("getUserById: " + id);
           return new User(id, "user" + id);
        });
    }

    static CompletableFuture<Profile> getProfileForUser(User user) {
        return CompletableFuture.supplyAsync(() -> {
            IO.println("get profile for user: " + user.id);
            return new Profile(user.id, "Details from profile");
        });
    }
    void main() {
        usingThenApplyIncorrectly();
        usingThenComposeCorrectly();
    }

    private void usingThenApplyIncorrectly() {
        // not used for cascading async operations
        CompletableFuture<CompletableFuture<Profile>> nestedFuture =
                getUserById(101).thenApply(user -> getProfileForUser(user));
        IO.println("Returned ThenApply: " + nestedFuture.getClass().getSimpleName());
    }

    private void usingThenComposeCorrectly() {
        // flat result
        CompletableFuture<Profile> flatFuture =
                getUserById(102).thenCompose(user -> getProfileForUser(user));
        IO.println("Returned ThenCompose: " + flatFuture.getClass().getSimpleName());

        Profile profile = flatFuture.join(); // blocks to return result
        IO.println("Returned Profile: " + profile);
    }
}

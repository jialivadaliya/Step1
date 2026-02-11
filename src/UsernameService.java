import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class UsernameService {

    // Stores existing usernames -> userId
    private final ConcurrentHashMap<String, Integer> users = new ConcurrentHashMap<>();

    // Stores attempt count
    private final ConcurrentHashMap<String, AtomicInteger> attemptCount = new ConcurrentHashMap<>();

    // Track most attempted username
    private volatile String mostAttempted = null;
    private final AtomicInteger maxAttempts = new AtomicInteger(0);

    // -----------------------------
    // Register a new user
    // -----------------------------
    public boolean registerUser(String username, int userId) {
        return users.putIfAbsent(username, userId) == null;
    }

    // -----------------------------
    // Check username availability
    // -----------------------------
    public boolean checkAvailability(String username) {

        // Increment attempt count
        int currentAttempts = attemptCount
                .computeIfAbsent(username, k -> new AtomicInteger(0))
                .incrementAndGet();

        // Update most attempted (thread-safe)
        updateMostAttempted(username, currentAttempts);

        return !users.containsKey(username);
    }

    // -----------------------------
    // Suggest alternatives
    // -----------------------------
    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();

        // Append numbers
        for (int i = 1; i <= 5; i++) {
            String suggestion = username + i;
            if (!users.containsKey(suggestion)) {
                suggestions.add(suggestion);
            }
        }

        // Replace underscore with dot
        if (username.contains("_")) {
            String alt = username.replace("_", ".");
            if (!users.containsKey(alt)) {
                suggestions.add(alt);
            }
        }

        return suggestions;
    }

    // -----------------------------
    // Get most attempted username
    // -----------------------------
    public String getMostAttempted() {
        return mostAttempted;
    }

    // -----------------------------
    // Helper to update max attempts
    // -----------------------------
    private void updateMostAttempted(String username, int attempts) {
        while (true) {
            int currentMax = maxAttempts.get();

            if (attempts > currentMax) {
                if (maxAttempts.compareAndSet(currentMax, attempts)) {
                    mostAttempted = username;
                    break;
                }
            } else {
                break;
            }
        }
    }

    // -----------------------------
    // Demo Main Method
    // -----------------------------
    public static void main(String[] args) {

        UsernameService service = new UsernameService();

        // Pre-register some users
        service.registerUser("john_doe", 1);
        service.registerUser("admin", 2);

        System.out.println(service.checkAvailability("john_doe"));   // false
        System.out.println(service.checkAvailability("jane_smith")); // true
        System.out.println(service.checkAvailability("admin"));
        System.out.println(service.checkAvailability("admin"));
        System.out.println(service.checkAvailability("admin"));

        System.out.println(service.suggestAlternatives("john_doe"));
        System.out.println("Most Attempted: " + service.getMostAttempted());
    }
}

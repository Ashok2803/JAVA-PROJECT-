package restaurant.ui;

import restaurant.exception.RestaurantException;
import restaurant.model.MenuItem;
import restaurant.model.Money;
import restaurant.model.Order;
import restaurant.service.Restaurant;
import restaurant.storage.CsvStorage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/** Menu-driven console interface. Errors are caught and shown; they never end the loop. */
public class ConsoleApp {

    private final Scanner in = new Scanner(System.in);
    private final CsvStorage storage = new CsvStorage();
    private final Path dataDir = Path.of("data");
    private Restaurant restaurant;

    public void run() {
        restaurant = loadOrCreate();
        boolean running = true;
        while (running) {
            printMenu();
            if (!in.hasNextLine()) break;
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> restaurant.getMenu().forEach(System.out::println);
                    case "2" -> search();
                    case "3" -> newOrder();
                    case "4" -> addItem();
                    case "5" -> advance();
                    case "6" -> cancel();
                    case "7" -> System.out.println(restaurant.getOrder(ask("Order id")).receipt());
                    case "8" -> report();
                    case "9" -> save();
                    case "0" -> running = false;
                    default -> System.out.println("Unknown option.");
                }
            } catch (RestaurantException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("File problem: " + e.getMessage());
            }
        }
        System.out.println("Goodbye.");
    }

    private Restaurant loadOrCreate() {
        try {
            if (Files.exists(dataDir.resolve("menu.csv"))) {
                System.out.println("Loaded saved data from " + dataDir.toAbsolutePath());
                return storage.load(dataDir);
            }
        } catch (IOException | RestaurantException | RuntimeException e) {
            System.out.println("Could not read saved data (" + e.getMessage() + "), using sample data.");
        }
        return SampleData.create();
    }

    private void printMenu() {
        System.out.println("\n--- Restaurant Ordering System ---");
        System.out.println("1 Menu   2 Search   3 New order   4 Add item   5 Advance order");
        System.out.println("6 Cancel order   7 Receipt   8 Sales report   9 Save   0 Exit");
        System.out.print("> ");
    }

    private String ask(String prompt) {
        System.out.print(prompt + ": ");
        return in.nextLine().trim();
    }

    private void search() {
        List<MenuItem> results = restaurant.search(ask("Keyword"));
        if (results.isEmpty()) System.out.println("No matches.");
        results.forEach(System.out::println);
    }

    private void newOrder() throws RestaurantException {
        Order o = restaurant.createOrder(ask("Customer id (C1 regular, C2 loyalty, C3 corporate)"));
        System.out.println("Created order " + o.getId());
    }

    private void addItem() throws RestaurantException {
        String orderId = ask("Order id");
        String itemId = ask("Item id");
        int qty = Integer.parseInt(ask("Quantity"));
        restaurant.addToOrder(orderId, itemId, qty);
        System.out.println("Added.");
    }

    private void advance() throws RestaurantException {
        Order o = restaurant.advanceOrder(ask("Order id"));
        System.out.println("Order " + o.getId() + " is now " + o.getStatus());
    }

    private void cancel() throws RestaurantException {
        Order o = restaurant.cancelOrder(ask("Order id"));
        System.out.println("Order " + o.getId() + " cancelled, stock returned.");
    }

    private void report() {
        restaurant.grossSalesByCategory().forEach((k, v) ->
                System.out.printf("%-12s %8s%n", k, Money.format(v)));
        System.out.println("Revenue after discounts: " + Money.format(restaurant.revenueCents()));
    }

    private void save() throws IOException {
        storage.save(restaurant, dataDir);
        System.out.println("Saved to " + dataDir.toAbsolutePath());
    }
}

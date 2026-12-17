package restaurant.ui;

import restaurant.exception.RestaurantException;
import restaurant.model.Customer;
import restaurant.model.Money;
import restaurant.model.Order;
import restaurant.service.Restaurant;
import restaurant.storage.CsvStorage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Non-interactive walkthrough. There is no clock involved, so output is identical on every run. */
public class DemoRunner {

    public static void run() throws IOException, RestaurantException {
        Restaurant r = SampleData.create();

        heading("1. Menu (four item types listed through one base type)");
        r.getMenu().forEach(System.out::println);
        System.out.println("Items per category: " + r.countByCategory());

        heading("2. Search for \"vegetarian\"");
        r.search("vegetarian").forEach(System.out::println);

        heading("3. Same basket, three customer types (polymorphic discounts)");
        for (String customerId : new String[] { "C1", "C2", "C3" }) {
            Order o = r.createOrder(customerId);
            r.addToOrder(o.getId(), "M2", 4);
            r.addToOrder(o.getId(), "D1", 4);
            r.addToOrder(o.getId(), "T1", 2);
            System.out.println(o.receipt());
            System.out.println();
        }

        heading("4. Order life cycle for O002 (Ben, loyalty customer)");
        Order o2 = r.getOrder("O002");
        Customer ben = o2.getCustomer();
        System.out.println(ben);
        while (o2.getStatus().next() != null) {
            r.advanceOrder("O002");
            System.out.println("-> " + o2.getStatus());
        }
        System.out.println(ben);

        heading("5. Business rules raise custom exceptions");
        attempt(() -> r.addToOrder(r.createOrder("C1").getId(), "M3", 3));
        attempt(() -> r.addToOrder("O001", "M9", 1));
        attempt(() -> r.addToOrder("O999", "M1", 1));
        attempt(() -> r.addToOrder("O002", "M1", 1));
        attempt(() -> r.advanceOrder("O002"));
        attempt(() -> r.advanceOrder("O004"));
        r.advanceOrder("O001");
        r.advanceOrder("O001");
        attempt(() -> r.cancelOrder("O001"));

        heading("6. Cancelling returns reserved stock");
        Order o5 = r.createOrder("C1");
        System.out.println("Grilled Salmon stock before: " + r.getMenuItem("M3").getStock());
        r.addToOrder(o5.getId(), "M3", 2);
        System.out.println("After adding 2 to " + o5.getId() + ":  " + r.getMenuItem("M3").getStock());
        r.cancelOrder(o5.getId());
        System.out.println("After cancelling:        " + r.getMenuItem("M3").getStock());

        heading("7. Pay the remaining orders and report");
        for (String id : new String[] { "O001", "O003" }) {
            while (r.getOrder(id).getStatus().next() != null) r.advanceOrder(id);
        }
        r.getOrders().forEach(o -> System.out.printf("%s  %-10s %-9s total %s%n",
                o.getId(), o.getStatus(), o.getCustomer().getType(), Money.format(o.totalCents())));
        r.grossSalesByCategory().forEach((k, v) ->
                System.out.printf("Gross sales %-12s %8s%n", k, Money.format(v)));
        System.out.println("Revenue after discounts: " + Money.format(r.revenueCents()));

        heading("8. Save to CSV and reload");
        Path dir = Files.createTempDirectory("restaurant-demo");
        CsvStorage storage = new CsvStorage();
        storage.save(r, dir);
        Restaurant copy = storage.load(dir);
        System.out.println("Reloaded menu items: " + copy.getMenu().size()
                + ", customers: " + copy.getCustomers().size());
        copy.getCustomers().forEach(System.out::println);
        System.out.println("Burger stock after reload: " + copy.getMenuItem("M2").getStock());
    }

    private static void heading(String text) {
        System.out.println();
        System.out.println("=== " + text + " ===");
    }

    @FunctionalInterface
    private interface Action {
        void run() throws RestaurantException;
    }

    private static void attempt(Action action) {
        try {
            action.run();
            System.out.println("Unexpected success");
        } catch (RestaurantException e) {
            System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}

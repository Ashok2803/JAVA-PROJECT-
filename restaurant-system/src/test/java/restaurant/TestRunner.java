package restaurant;

import restaurant.exception.InvalidOrderStateException;
import restaurant.exception.ItemNotFoundException;
import restaurant.exception.OutOfStockException;
import restaurant.model.CorporateCustomer;
import restaurant.model.Customer;
import restaurant.model.Dessert;
import restaurant.model.Drink;
import restaurant.model.LoyaltyCustomer;
import restaurant.model.MainCourse;
import restaurant.model.MenuItem;
import restaurant.model.Order;
import restaurant.model.OrderStatus;
import restaurant.model.RegularCustomer;
import restaurant.model.Starter;
import restaurant.service.Restaurant;
import restaurant.storage.CsvStorage;
import restaurant.ui.SampleData;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Dependency-free test runner (no JUnit download needed), so the tests run
 * with nothing but the JDK. Each test throws AssertionError on failure.
 */
public class TestRunner {

    private static int passed = 0;
    private static final List<String> failures = new ArrayList<>();

    public static void main(String[] args) {
        run("item types answer prep time and VAT polymorphically", TestRunner::itemPolymorphism);
        run("discount policy differs per customer type", TestRunner::discountPolicies);
        run("corporate bulk discount has a threshold", TestRunner::bulkThreshold);
        run("totals and included VAT are computed in cents", TestRunner::totalsAndVat);
        run("order is ready when the slowest item is", TestRunner::prepTime);
        run("adding items reserves stock", TestRunner::stockReserved);
        run("out-of-stock request fails and leaves stock unchanged", TestRunner::outOfStock);
        run("cancel returns stock", TestRunner::cancelRestocks);
        run("order moves through the full life cycle", TestRunner::lifecycle);
        run("illegal transitions are rejected", TestRunner::illegalTransitions);
        run("items cannot be added after the order is placed", TestRunner::noAddAfterPlaced);
        run("empty order cannot be placed", TestRunner::emptyOrder);
        run("loyalty points are earned on payment only", TestRunner::loyaltyPoints);
        run("unknown ids raise ItemNotFoundException", TestRunner::unknownIds);
        run("search is case-insensitive and sorted", TestRunner::searchWorks);
        run("sales report counts only PAID orders", TestRunner::salesReport);
        run("constructors validate their input", TestRunner::validation);
        run("CSV save and load round-trips menu and customers", TestRunner::csvRoundTrip);

        System.out.println();
        System.out.println(passed + " passed, " + failures.size() + " failed");
        failures.forEach(f -> System.out.println("  FAILED: " + f));
        if (!failures.isEmpty()) System.exit(1);
    }

    private interface Test { void run() throws Exception; }

    private static void run(String name, Test t) {
        try {
            t.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable e) {
            failures.add(name + " -> " + e);
            System.out.println("FAIL  " + name + " -> " + e);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void eq(long expected, long actual) {
        check(expected == actual, "expected " + expected + " but was " + actual);
    }

    private static Order payAll(Restaurant r, String orderId) throws Exception {
        while (r.getOrder(orderId).getStatus().next() != null) r.advanceOrder(orderId);
        return r.getOrder(orderId);
    }

    private static void itemPolymorphism() {
        MenuItem main = new MainCourse("m", "Pasta", 1000, 5, true, 0);
        MenuItem drink = new Drink("d", "Beer", 400, 5, 500, true);
        MenuItem dessert = new Dessert("t", "Cake", 500, 5, 300);
        MenuItem starter = new Starter("s", "Soup", 500, 5, true);
        eq(15, main.getPrepMinutes());
        eq(2, drink.getPrepMinutes());
        eq(4, dessert.getPrepMinutes());
        eq(5, starter.getPrepMinutes());
        check(main.getVatRate() == 0.07 && drink.getVatRate() == 0.19, "VAT rates");
    }

    private static void discountPolicies() {
        Customer regular = new RegularCustomer("a", "A");
        Customer loyal = new LoyaltyCustomer("b", "B");
        eq(0, regular.getDiscountPolicy().discountCents(10000));
        eq(1000, loyal.getDiscountPolicy().discountCents(10000));
    }

    private static void bulkThreshold() {
        Customer corp = new CorporateCustomer("c", "C");
        eq(0, corp.getDiscountPolicy().discountCents(7999));
        eq(400, corp.getDiscountPolicy().discountCents(8000));
    }

    private static void totalsAndVat() throws Exception {
        Restaurant r = SampleData.create();
        Order o = r.createOrder("C1");
        r.addToOrder(o.getId(), "M1", 2);            // 2 x 11.90 = 23.80 at 7% VAT
        eq(2380, o.subtotalCents());
        eq(0, o.discountCents());
        eq(2380, o.totalCents());
        eq(156, o.vatIncludedCents());               // 2380 - 2380/1.07 = 155.70 -> 156
        Order loyal = r.createOrder("C2");
        r.addToOrder(loyal.getId(), "M1", 2);
        eq(238, loyal.discountCents());
        eq(2142, loyal.totalCents());
    }

    private static void prepTime() throws Exception {
        Restaurant r = SampleData.create();
        Order o = r.createOrder("C1");
        eq(0, o.estimatedPrepMinutes());
        r.addToOrder(o.getId(), "D1", 1);
        eq(2, o.estimatedPrepMinutes());
        r.addToOrder(o.getId(), "M1", 1);
        eq(15, o.estimatedPrepMinutes());
    }

    private static void stockReserved() throws Exception {
        Restaurant r = SampleData.create();
        Order o = r.createOrder("C1");
        r.addToOrder(o.getId(), "M3", 1);
        r.addToOrder(o.getId(), "M3", 1);
        eq(0, r.getMenuItem("M3").getStock());
        eq(1, o.getLines().size());                  // same item merges into one line
        eq(2, o.getLines().get(0).getQuantity());
    }

    private static void outOfStock() throws Exception {
        Restaurant r = SampleData.create();
        Order o = r.createOrder("C1");
        try {
            r.addToOrder(o.getId(), "M3", 3);
            check(false, "expected OutOfStockException");
        } catch (OutOfStockException expected) { /* ok */ }
        eq(2, r.getMenuItem("M3").getStock());
        check(o.getLines().isEmpty(), "failed add must not create a line");
    }

    private static void cancelRestocks() throws Exception {
        Restaurant r = SampleData.create();
        Order o = r.createOrder("C1");
        r.addToOrder(o.getId(), "M3", 2);
        r.advanceOrder(o.getId());                   // PLACED: still cancellable
        r.cancelOrder(o.getId());
        eq(2, r.getMenuItem("M3").getStock());
        check(o.getStatus() == OrderStatus.CANCELLED, "status");
    }

    private static void lifecycle() throws Exception {
        Restaurant r = SampleData.create();
        Order o = r.createOrder("C1");
        r.addToOrder(o.getId(), "S1", 1);
        OrderStatus[] expected = { OrderStatus.PLACED, OrderStatus.PREPARING,
                OrderStatus.SERVED, OrderStatus.PAID };
        for (OrderStatus s : expected) {
            r.advanceOrder(o.getId());
            check(o.getStatus() == s, "expected " + s + " but was " + o.getStatus());
        }
    }

    private static void illegalTransitions() throws Exception {
        Restaurant r = SampleData.create();
        Order o = r.createOrder("C1");
        r.addToOrder(o.getId(), "S1", 1);
        payAll(r, o.getId());
        try { r.advanceOrder(o.getId()); check(false, "advance after PAID"); }
        catch (InvalidOrderStateException expected) { /* ok */ }
        try { r.cancelOrder(o.getId()); check(false, "cancel after PAID"); }
        catch (InvalidOrderStateException expected) { /* ok */ }

        Order p = r.createOrder("C1");
        r.addToOrder(p.getId(), "S1", 1);
        r.advanceOrder(p.getId());
        r.advanceOrder(p.getId());                   // PREPARING: too late to cancel
        try { r.cancelOrder(p.getId()); check(false, "cancel while PREPARING"); }
        catch (InvalidOrderStateException expected) { /* ok */ }
        eq(18, r.getMenuItem("S1").getStock());      // 2 orders took 1 each; failed cancel keeps it reserved
    }

    private static void noAddAfterPlaced() throws Exception {
        Restaurant r = SampleData.create();
        Order o = r.createOrder("C1");
        r.addToOrder(o.getId(), "S1", 1);
        r.advanceOrder(o.getId());
        try { r.addToOrder(o.getId(), "S1", 1); check(false, "expected exception"); }
        catch (InvalidOrderStateException expected) { /* ok */ }
        eq(19, r.getMenuItem("S1").getStock());
    }

    private static void emptyOrder() throws Exception {
        Restaurant r = SampleData.create();
        Order o = r.createOrder("C1");
        try { r.advanceOrder(o.getId()); check(false, "expected exception"); }
        catch (InvalidOrderStateException expected) { /* ok */ }
        check(o.getStatus() == OrderStatus.OPEN, "must stay OPEN");
    }

    private static void loyaltyPoints() throws Exception {
        Restaurant r = SampleData.create();
        LoyaltyCustomer ben = (LoyaltyCustomer) r.getCustomer("C2");
        Order o = r.createOrder("C2");
        r.addToOrder(o.getId(), "M1", 2);            // total 21.42 after 10% off
        r.advanceOrder(o.getId());
        eq(0, ben.getPoints());                      // not yet paid
        payAll(r, o.getId());
        eq(21, ben.getPoints());
        eq(2142, ben.getTotalSpentCents());
        Customer alice = r.getCustomer("C1");
        Order a = r.createOrder("C1");
        r.addToOrder(a.getId(), "M1", 1);
        payAll(r, a.getId());
        eq(1190, alice.getTotalSpentCents());
    }

    private static void unknownIds() throws Exception {
        Restaurant r = SampleData.create();
        try { r.createOrder("nobody"); check(false, "customer"); }
        catch (ItemNotFoundException expected) { /* ok */ }
        Order o = r.createOrder("C1");
        try { r.addToOrder(o.getId(), "zzz", 1); check(false, "item"); }
        catch (ItemNotFoundException expected) { /* ok */ }
        try { r.advanceOrder("O999"); check(false, "order"); }
        catch (ItemNotFoundException expected) { /* ok */ }
    }

    private static void searchWorks() {
        Restaurant r = SampleData.create();
        List<MenuItem> hits = r.search("DRINK");
        check(hits.size() == 2, "expected 2 drinks but got " + hits.size());
        check(hits.get(0).getName().equals("Cola"), "sorted by name, first was " + hits.get(0).getName());
        check(r.search("zzz").isEmpty(), "no match expected");
        check(r.search("vegetarian").size() == 2, "vegetarian items are the soup and the pizza");
    }

    private static void salesReport() throws Exception {
        Restaurant r = SampleData.create();
        Order paid = r.createOrder("C1");
        r.addToOrder(paid.getId(), "M1", 2);
        r.addToOrder(paid.getId(), "T1", 1);
        payAll(r, paid.getId());
        Order open = r.createOrder("C1");
        r.addToOrder(open.getId(), "D1", 5);
        Map<String, Long> report = r.grossSalesByCategory();
        eq(2380, report.get("Main course"));
        eq(720, report.get("Dessert"));
        check(!report.containsKey("Drink"), "unpaid order must not count");
        eq(3100, r.revenueCents());
    }

    private static void validation() {
        try { new Drink("d", " ", 100, 1, 200, false); check(false, "blank name"); }
        catch (IllegalArgumentException expected) { /* ok */ }
        try { new MainCourse("m", "x", 100, 1, true, 9); check(false, "spice"); }
        catch (IllegalArgumentException expected) { /* ok */ }
        try { new Starter("s", "x", -5, 1, true); check(false, "price"); }
        catch (IllegalArgumentException expected) { /* ok */ }
        try { new restaurant.model.PercentDiscount(150); check(false, "percent"); }
        catch (IllegalArgumentException expected) { /* ok */ }
        try {
            Restaurant r = SampleData.create();
            r.addToOrder(r.createOrder("C1").getId(), "S1", 0);
            check(false, "quantity");
        } catch (IllegalArgumentException expected) { /* ok */ }
        catch (Exception e) { throw new AssertionError("wrong exception " + e); }
    }

    private static void csvRoundTrip() throws Exception {
        Restaurant r = SampleData.create();
        Order o = r.createOrder("C2");
        r.addToOrder(o.getId(), "M2", 3);
        payAll(r, o.getId());
        Path dir = Files.createTempDirectory("restaurant-test");
        CsvStorage storage = new CsvStorage();
        storage.save(r, dir);
        Restaurant copy = storage.load(dir);
        eq(r.getMenu().size(), copy.getMenu().size());
        eq(r.getCustomers().size(), copy.getCustomers().size());
        eq(27, copy.getMenuItem("M2").getStock());
        check(copy.getMenuItem("D2") instanceof Drink && ((Drink) copy.getMenuItem("D2")).isAlcoholic(),
                "drink fields restored");
        LoyaltyCustomer ben = (LoyaltyCustomer) copy.getCustomer("C2");
        eq(4023, ben.getTotalSpentCents());          // 3 x 14.90 = 44.70, minus 10% = 40.23
        eq(40, ben.getPoints());
        check(copy.getCustomer("C3") instanceof CorporateCustomer, "corporate type restored");
    }
}

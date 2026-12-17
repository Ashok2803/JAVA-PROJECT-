package restaurant.storage;

import restaurant.exception.RestaurantException;
import restaurant.model.Customer;
import restaurant.model.CorporateCustomer;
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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads the menu (with stock) and the customers (with spending and
 * points) as CSV files, plus a sales ledger of paid orders. Fields are
 * separated by ';'. Open orders are deliberately not persisted.
 */
public class CsvStorage {

    private static final String SEP = ";";

    public void save(Restaurant restaurant, Path dir) throws IOException {
        Files.createDirectories(dir);

        List<String> menuLines = new ArrayList<>();
        for (MenuItem i : restaurant.getMenu()) {
            String[] x = i.getExtraFields();
            menuLines.add(String.join(SEP, i.getCategory(), i.getId(), clean(i.getName()),
                    String.valueOf(i.getPriceCents()), String.valueOf(i.getStock()), x[0], x[1]));
        }
        Files.write(dir.resolve("menu.csv"), menuLines);

        List<String> customerLines = new ArrayList<>();
        for (Customer c : restaurant.getCustomers()) {
            customerLines.add(String.join(SEP, c.getType(), c.getId(), clean(c.getName()),
                    String.valueOf(c.getTotalSpentCents()), c.getExtraField()));
        }
        Files.write(dir.resolve("customers.csv"), customerLines);

        List<String> ledger = new ArrayList<>();
        for (Order o : restaurant.getOrders()) {
            if (o.getStatus() == OrderStatus.PAID) {
                ledger.add(String.join(SEP, o.getId(), o.getCustomer().getId(),
                        String.valueOf(o.totalCents())));
            }
        }
        Files.write(dir.resolve("ledger.csv"), ledger);
    }

    public Restaurant load(Path dir) throws IOException, RestaurantException {
        Restaurant r = new Restaurant();

        for (String line : Files.readAllLines(dir.resolve("menu.csv"))) {
            if (line.isBlank()) continue;
            String[] f = line.split(SEP, -1);
            long price = Long.parseLong(f[3]);
            int stock = Integer.parseInt(f[4]);
            switch (f[0]) {
                case "Starter" -> r.addMenuItem(new Starter(f[1], f[2], price, stock, Boolean.parseBoolean(f[5])));
                case "Main course" -> r.addMenuItem(new MainCourse(f[1], f[2], price, stock,
                        Boolean.parseBoolean(f[5]), Integer.parseInt(f[6])));
                case "Drink" -> r.addMenuItem(new Drink(f[1], f[2], price, stock,
                        Integer.parseInt(f[5]), Boolean.parseBoolean(f[6])));
                case "Dessert" -> r.addMenuItem(new Dessert(f[1], f[2], price, stock, Integer.parseInt(f[5])));
                default -> throw new RestaurantException("Unknown menu category in file: " + f[0]);
            }
        }

        for (String line : Files.readAllLines(dir.resolve("customers.csv"))) {
            if (line.isBlank()) continue;
            String[] f = line.split(SEP, -1);
            long spent = Long.parseLong(f[3]);
            switch (f[0]) {
                case "Regular" -> r.addCustomer(new RegularCustomer(f[1], f[2], spent));
                case "Loyalty" -> r.addCustomer(new LoyaltyCustomer(f[1], f[2], spent, Long.parseLong(f[4])));
                case "Corporate" -> r.addCustomer(new CorporateCustomer(f[1], f[2], spent));
                default -> throw new RestaurantException("Unknown customer type in file: " + f[0]);
            }
        }
        return r;
    }

    /** Strips the separator so a value can never corrupt the file layout. */
    private static String clean(String s) {
        return s.replace(SEP, ",").replace("\n", " ");
    }
}

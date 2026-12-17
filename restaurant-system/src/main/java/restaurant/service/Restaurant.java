package restaurant.service;

import restaurant.exception.ItemNotFoundException;
import restaurant.exception.RestaurantException;
import restaurant.model.Customer;
import restaurant.model.MenuItem;
import restaurant.model.Order;
import restaurant.model.OrderLine;
import restaurant.model.OrderStatus;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Core service. Owns the menu, customers and orders and enforces the business
 * rules, so the UI and storage layers never touch the collections directly.
 */
public class Restaurant {

    private final Map<String, MenuItem> menu = new LinkedHashMap<>();
    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private final Map<String, Order> orders = new LinkedHashMap<>();
    private int orderCounter = 0;

    public void addMenuItem(MenuItem item) throws RestaurantException {
        if (menu.containsKey(item.getId())) {
            throw new RestaurantException("Duplicate menu item id: " + item.getId());
        }
        menu.put(item.getId(), item);
    }

    public void addCustomer(Customer customer) throws RestaurantException {
        if (customers.containsKey(customer.getId())) {
            throw new RestaurantException("Duplicate customer id: " + customer.getId());
        }
        customers.put(customer.getId(), customer);
    }

    public MenuItem getMenuItem(String id) throws ItemNotFoundException {
        MenuItem item = menu.get(id);
        if (item == null) throw new ItemNotFoundException("Menu item", id);
        return item;
    }

    public Customer getCustomer(String id) throws ItemNotFoundException {
        Customer c = customers.get(id);
        if (c == null) throw new ItemNotFoundException("Customer", id);
        return c;
    }

    public Order getOrder(String id) throws ItemNotFoundException {
        Order o = orders.get(id);
        if (o == null) throw new ItemNotFoundException("Order", id);
        return o;
    }

    public Order createOrder(String customerId) throws ItemNotFoundException {
        Customer customer = getCustomer(customerId);
        String id = String.format("O%03d", ++orderCounter);
        Order order = new Order(id, customer);
        orders.put(id, order);
        return order;
    }

    public void addToOrder(String orderId, String itemId, int quantity) throws RestaurantException {
        Order order = getOrder(orderId);
        MenuItem item = getMenuItem(itemId);
        order.addItem(item, quantity);
    }

    public Order advanceOrder(String orderId) throws RestaurantException {
        Order order = getOrder(orderId);
        order.advance();
        return order;
    }

    public Order cancelOrder(String orderId) throws RestaurantException {
        Order order = getOrder(orderId);
        order.cancel();
        return order;
    }

    /** Case-insensitive keyword search over name, category and details, sorted by name. */
    public List<MenuItem> search(String keyword) {
        return menu.values().stream()
                .filter(i -> i.matches(keyword))
                .sorted()
                .collect(Collectors.toList());
    }

    /** Gross sales per category for PAID orders only, before discounts, in cents. */
    public Map<String, Long> grossSalesByCategory() {
        return orders.values().stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .flatMap(o -> o.getLines().stream())
                .collect(Collectors.groupingBy(l -> l.getItem().getCategory(),
                        TreeMap::new, Collectors.summingLong(OrderLine::getTotalCents)));
    }

    /** Money actually received: totals of PAID orders after discounts. */
    public long revenueCents() {
        return orders.values().stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .mapToLong(Order::totalCents)
                .sum();
    }

    public Map<String, Long> countByCategory() {
        return menu.values().stream()
                .collect(Collectors.groupingBy(MenuItem::getCategory, TreeMap::new, Collectors.counting()));
    }

    public Collection<MenuItem> getMenu() { return Collections.unmodifiableCollection(menu.values()); }

    public Collection<Customer> getCustomers() { return Collections.unmodifiableCollection(customers.values()); }

    public Collection<Order> getOrders() { return Collections.unmodifiableCollection(orders.values()); }
}

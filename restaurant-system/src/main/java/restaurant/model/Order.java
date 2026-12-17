package restaurant.model;

import restaurant.exception.InvalidOrderStateException;
import restaurant.exception.RestaurantException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A customer's order. It owns its lines and status and computes totals using
 * the customer's DiscountPolicy and each item's VAT rate, without knowing the
 * concrete customer or item types.
 */
public class Order {

    private final String id;
    private final Customer customer;
    private final List<OrderLine> lines = new ArrayList<>();
    private OrderStatus status = OrderStatus.OPEN;

    public Order(String id, Customer customer) {
        this.id = id;
        this.customer = customer;
    }

    public String getId() { return id; }

    public Customer getCustomer() { return customer; }

    public OrderStatus getStatus() { return status; }

    public List<OrderLine> getLines() { return Collections.unmodifiableList(lines); }

    /** Adds items while the order is still open; reserves the stock immediately. */
    public void addItem(MenuItem item, int quantity) throws RestaurantException {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive: " + quantity);
        if (status != OrderStatus.OPEN) {
            throw new InvalidOrderStateException(
                    "Order " + id + " is " + status + "; items can only be added while OPEN");
        }
        item.take(quantity);
        for (OrderLine line : lines) {
            if (line.getItem() == item) {
                line.addQuantity(quantity);
                return;
            }
        }
        lines.add(new OrderLine(item, quantity));
    }

    /** Moves the order to its next state. Paying records the purchase on the customer. */
    public void advance() throws InvalidOrderStateException {
        OrderStatus target = status.next();
        if (target == null) {
            throw new InvalidOrderStateException("Order " + id + " is " + status + " and cannot advance");
        }
        if (status == OrderStatus.OPEN && lines.isEmpty()) {
            throw new InvalidOrderStateException("Order " + id + " is empty and cannot be placed");
        }
        status = target;
        if (status == OrderStatus.PAID) {
            customer.recordPurchase(totalCents());
        }
    }

    /** Cancels the order and returns all reserved stock. */
    public void cancel() throws InvalidOrderStateException {
        if (!status.canCancel()) {
            throw new InvalidOrderStateException(
                    "Order " + id + " is " + status + " and can no longer be cancelled");
        }
        for (OrderLine line : lines) {
            line.getItem().restock(line.getQuantity());
        }
        status = OrderStatus.CANCELLED;
    }

    public long subtotalCents() {
        return lines.stream().mapToLong(OrderLine::getTotalCents).sum();
    }

    public long discountCents() {
        return customer.getDiscountPolicy().discountCents(subtotalCents());
    }

    public long totalCents() {
        return subtotalCents() - discountCents();
    }

    /** VAT contained in the total (prices are gross), scaled down by any discount. */
    public long vatIncludedCents() {
        long subtotal = subtotalCents();
        if (subtotal == 0) return 0;
        double vat = 0;
        for (OrderLine l : lines) {
            double gross = l.getTotalCents();
            vat += gross - gross / (1 + l.getItem().getVatRate());
        }
        return Math.round(vat * totalCents() / subtotal);
    }

    /** The slowest item decides when the order is ready (kitchen works in parallel). */
    public int estimatedPrepMinutes() {
        return lines.stream().mapToInt(l -> l.getItem().getPrepMinutes()).max().orElse(0);
    }

    public String receipt() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Order %s  %s (%s)  status %s%n",
                id, customer.getName(), customer.getType(), status));
        for (OrderLine l : lines) {
            sb.append(String.format("  %2d x %-34s %8s%n", l.getQuantity(),
                    l.getItem().getName(), Money.format(l.getTotalCents())));
        }
        long discount = discountCents();
        sb.append(String.format("  %-40s %8s%n", "Subtotal", Money.format(subtotalCents())));
        sb.append(String.format("  %-40s %8s%n", "Discount (" + customer.getDiscountPolicy().describe() + ")",
                discount == 0 ? "0.00" : "-" + Money.format(discount)));
        sb.append(String.format("  %-40s %8s%n", "TOTAL", Money.format(totalCents())));
        sb.append(String.format("  %-40s %8s%n", "incl. VAT", Money.format(vatIncludedCents())));
        sb.append(String.format("  Ready about %d min after placing", estimatedPrepMinutes()));
        return sb.toString();
    }
}

package restaurant.model;

/** One menu item with a quantity inside an order. */
public class OrderLine {

    private final MenuItem item;
    private int quantity;

    OrderLine(MenuItem item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public MenuItem getItem() { return item; }

    public int getQuantity() { return quantity; }

    void addQuantity(int more) { quantity += more; }

    public long getTotalCents() { return item.getPriceCents() * quantity; }
}

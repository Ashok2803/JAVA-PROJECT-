package restaurant.model;

import restaurant.exception.OutOfStockException;

/**
 * Abstract base class for everything on the menu. Subclasses supply their own
 * category, preparation time, VAT rate and descriptive details (polymorphism).
 * Fields are private; stock can only change through take() and restock()
 * (encapsulation).
 */
public abstract class MenuItem implements Comparable<MenuItem> {

    private final String id;
    private final String name;
    private final long priceCents;
    private int stock;

    protected MenuItem(String id, String name, long priceCents, int stock) {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Menu item id and name must not be empty");
        }
        if (priceCents < 0 || stock < 0) {
            throw new IllegalArgumentException("Price and stock must not be negative");
        }
        this.id = id;
        this.name = name;
        this.priceCents = priceCents;
        this.stock = stock;
    }

    public String getId() { return id; }

    public String getName() { return name; }

    /** Gross price (VAT included) in cents. */
    public long getPriceCents() { return priceCents; }

    public int getStock() { return stock; }

    public abstract String getCategory();

    /** Minutes the kitchen or bar needs to prepare one portion. */
    public abstract int getPrepMinutes();

    /** VAT rate contained in the gross price, e.g. 0.07. */
    public abstract double getVatRate();

    /** Short description shown in listings, e.g. "vegetarian". */
    public abstract String getDetails();

    /** The two type-specific fields written to CSV storage. */
    public abstract String[] getExtraFields();

    /** Reserves stock for an order, or throws if there is not enough. */
    public void take(int quantity) throws OutOfStockException {
        if (quantity > stock) throw new OutOfStockException(name, quantity, stock);
        stock -= quantity;
    }

    public void restock(int quantity) {
        stock += quantity;
    }

    /** True if the keyword appears in the name, category or details (case-insensitive). */
    public boolean matches(String keyword) {
        String k = keyword.toLowerCase();
        return name.toLowerCase().contains(k)
                || getCategory().toLowerCase().contains(k)
                || getDetails().toLowerCase().contains(k);
    }

    @Override
    public int compareTo(MenuItem other) {
        return name.compareToIgnoreCase(other.name);
    }

    @Override
    public String toString() {
        return String.format("[%s] %-11s %-20s %7s  %-24s stock %d",
                id, getCategory(), name, Money.format(priceCents), getDetails(), stock);
    }
}

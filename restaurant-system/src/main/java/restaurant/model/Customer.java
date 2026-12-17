package restaurant.model;

/**
 * Abstract customer. The discount rule differs per customer category, so each
 * subclass returns its own DiscountPolicy (Strategy pattern) and may react to
 * a completed purchase in its own way.
 */
public abstract class Customer {

    private final String id;
    private final String name;
    private long totalSpentCents;

    protected Customer(String id, String name, long totalSpentCents) {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Customer id and name must not be empty");
        }
        this.id = id;
        this.name = name;
        this.totalSpentCents = totalSpentCents;
    }

    public String getId() { return id; }

    public String getName() { return name; }

    public long getTotalSpentCents() { return totalSpentCents; }

    public abstract String getType();

    public abstract DiscountPolicy getDiscountPolicy();

    /** Called once when an order is paid. Subclasses may extend it (e.g. loyalty points). */
    public void recordPurchase(long cents) {
        totalSpentCents += cents;
    }

    /** Type-specific value written to CSV storage (empty if there is none). */
    public String getExtraField() { return ""; }

    @Override
    public String toString() {
        return String.format("[%s] %-9s %-18s spent %8s  %s",
                id, getType(), name, Money.format(totalSpentCents), getDiscountPolicy().describe());
    }
}

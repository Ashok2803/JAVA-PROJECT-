package restaurant.model;

/** Gets 10% off every order and earns one point per whole euro spent. */
public class LoyaltyCustomer extends Customer {

    private static final DiscountPolicy POLICY = new PercentDiscount(10);
    private long points;

    public LoyaltyCustomer(String id, String name) {
        this(id, name, 0, 0);
    }

    public LoyaltyCustomer(String id, String name, long totalSpentCents, long points) {
        super(id, name, totalSpentCents);
        this.points = points;
    }

    public long getPoints() { return points; }

    @Override
    public String getType() { return "Loyalty"; }

    @Override
    public DiscountPolicy getDiscountPolicy() { return POLICY; }

    @Override
    public void recordPurchase(long cents) {
        super.recordPurchase(cents);
        points += cents / 100;
    }

    @Override
    public String getExtraField() { return String.valueOf(points); }

    @Override
    public String toString() { return super.toString() + "  points " + points; }
}

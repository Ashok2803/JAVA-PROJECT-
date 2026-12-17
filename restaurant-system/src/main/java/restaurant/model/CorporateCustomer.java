package restaurant.model;

/** Companies get 5% off, but only for orders of 80.00 or more. */
public class CorporateCustomer extends Customer {

    private static final DiscountPolicy POLICY = new BulkDiscount(8000, 5);

    public CorporateCustomer(String id, String name) {
        this(id, name, 0);
    }

    public CorporateCustomer(String id, String name, long totalSpentCents) {
        super(id, name, totalSpentCents);
    }

    @Override
    public String getType() { return "Corporate"; }

    @Override
    public DiscountPolicy getDiscountPolicy() { return POLICY; }
}

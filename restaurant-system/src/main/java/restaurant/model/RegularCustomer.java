package restaurant.model;

public class RegularCustomer extends Customer {

    private static final DiscountPolicy POLICY = new NoDiscount();

    public RegularCustomer(String id, String name) {
        this(id, name, 0);
    }

    public RegularCustomer(String id, String name, long totalSpentCents) {
        super(id, name, totalSpentCents);
    }

    @Override
    public String getType() { return "Regular"; }

    @Override
    public DiscountPolicy getDiscountPolicy() { return POLICY; }
}

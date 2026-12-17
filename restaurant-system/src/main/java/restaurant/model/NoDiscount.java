package restaurant.model;

public class NoDiscount implements DiscountPolicy {

    @Override
    public long discountCents(long subtotalCents) { return 0; }

    @Override
    public String describe() { return "no discount"; }
}

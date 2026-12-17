package restaurant.model;

/** A flat percentage off every order. */
public class PercentDiscount implements DiscountPolicy {

    private final int percent;

    public PercentDiscount(int percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Percent must be 0-100: " + percent);
        }
        this.percent = percent;
    }

    @Override
    public long discountCents(long subtotalCents) {
        return Math.round(subtotalCents * percent / 100.0);
    }

    @Override
    public String describe() { return percent + "% discount"; }
}

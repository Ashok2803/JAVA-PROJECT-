package restaurant.model;

/** A percentage off, but only once the subtotal reaches a threshold. */
public class BulkDiscount implements DiscountPolicy {

    private final long thresholdCents;
    private final int percent;

    public BulkDiscount(long thresholdCents, int percent) {
        this.thresholdCents = thresholdCents;
        this.percent = percent;
    }

    @Override
    public long discountCents(long subtotalCents) {
        return subtotalCents >= thresholdCents ? Math.round(subtotalCents * percent / 100.0) : 0;
    }

    @Override
    public String describe() {
        return percent + "% off orders from " + Money.format(thresholdCents);
    }
}

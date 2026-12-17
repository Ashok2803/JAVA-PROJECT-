package restaurant.model;

/**
 * Strategy interface: how a discount is computed for an order subtotal.
 * Each customer type supplies its own policy, so Order never needs to know
 * which kind of customer it is dealing with.
 */
public interface DiscountPolicy {

    /** Discount in cents for the given subtotal (never negative, never above the subtotal). */
    long discountCents(long subtotalCents);

    /** Short text for receipts, e.g. "10% loyalty". */
    String describe();
}

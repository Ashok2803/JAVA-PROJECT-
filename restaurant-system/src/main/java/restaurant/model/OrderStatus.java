package restaurant.model;

/** Order life cycle. Each state knows its single legal successor. */
public enum OrderStatus {
    PAID(null),
    SERVED(PAID),
    PREPARING(SERVED),
    PLACED(PREPARING),
    OPEN(PLACED),
    CANCELLED(null);

    private final OrderStatus next;

    OrderStatus(OrderStatus next) {
        this.next = next;
    }

    /** The next state in the normal flow, or null if the order is finished. */
    public OrderStatus next() { return next; }

    /** Orders can be cancelled until the kitchen starts cooking. */
    public boolean canCancel() { return this == OPEN || this == PLACED; }

    public boolean isFinished() { return this == PAID || this == CANCELLED; }
}

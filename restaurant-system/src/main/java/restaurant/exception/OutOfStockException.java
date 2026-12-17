package restaurant.exception;

public class OutOfStockException extends RestaurantException {
    private static final long serialVersionUID = 1L;

    public OutOfStockException(String itemName, int requested, int available) {
        super("Not enough " + itemName + ": requested " + requested + ", available " + available);
    }
}

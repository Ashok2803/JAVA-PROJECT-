package restaurant.exception;

/** Base checked exception for business-rule failures in the restaurant. */
public class RestaurantException extends Exception {
    private static final long serialVersionUID = 1L;

    public RestaurantException(String message) {
        super(message);
    }
}

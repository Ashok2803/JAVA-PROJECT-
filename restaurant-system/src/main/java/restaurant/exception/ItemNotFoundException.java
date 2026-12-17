package restaurant.exception;

/** Raised when a menu item, customer or order id does not exist. */
public class ItemNotFoundException extends RestaurantException {
    private static final long serialVersionUID = 1L;

    public ItemNotFoundException(String kind, String id) {
        super(kind + " not found: " + id);
    }
}

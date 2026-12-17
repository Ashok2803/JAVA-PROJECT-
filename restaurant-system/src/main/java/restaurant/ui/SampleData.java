package restaurant.ui;

import restaurant.exception.RestaurantException;
import restaurant.model.CorporateCustomer;
import restaurant.model.Dessert;
import restaurant.model.Drink;
import restaurant.model.LoyaltyCustomer;
import restaurant.model.MainCourse;
import restaurant.model.RegularCustomer;
import restaurant.model.Starter;
import restaurant.service.Restaurant;

/** A small starting menu and customer list so the app is usable straight away. */
public final class SampleData {

    private SampleData() { }

    public static Restaurant create() {
        Restaurant r = new Restaurant();
        try {
            r.addMenuItem(new Starter("S1", "Tomato Soup", 650, 20, true));
            r.addMenuItem(new Starter("S2", "Prawn Cocktail", 890, 20, false));
            r.addMenuItem(new MainCourse("M1", "Margherita Pizza", 1190, 20, true, 0));
            r.addMenuItem(new MainCourse("M2", "Beef Burger", 1490, 30, false, 1));
            r.addMenuItem(new MainCourse("M3", "Grilled Salmon", 1890, 2, false, 0));
            r.addMenuItem(new Drink("D1", "Cola", 390, 40, 400, false));
            r.addMenuItem(new Drink("D2", "House Wine", 590, 20, 250, true));
            r.addMenuItem(new Dessert("T1", "Tiramisu", 720, 20, 450));
            r.addMenuItem(new Dessert("T2", "Ice Cream", 550, 20, 280));
            r.addCustomer(new RegularCustomer("C1", "Alice Becker"));
            r.addCustomer(new LoyaltyCustomer("C2", "Ben Fischer"));
            r.addCustomer(new CorporateCustomer("C3", "Meyer GmbH"));
        } catch (RestaurantException e) {
            throw new IllegalStateException("Sample data is inconsistent", e);
        }
        return r;
    }
}

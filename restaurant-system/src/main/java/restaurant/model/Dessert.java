package restaurant.model;

public class Dessert extends MenuItem {

    private final int calories;

    public Dessert(String id, String name, long priceCents, int stock, int calories) {
        super(id, name, priceCents, stock);
        this.calories = calories;
    }

    public int getCalories() { return calories; }

    @Override
    public String getCategory() { return "Dessert"; }

    @Override
    public int getPrepMinutes() { return 4; }

    @Override
    public double getVatRate() { return 0.07; }

    @Override
    public String getDetails() { return calories + " kcal"; }

    @Override
    public String[] getExtraFields() { return new String[] { String.valueOf(calories), "" }; }
}

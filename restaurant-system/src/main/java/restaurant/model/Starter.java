package restaurant.model;

public class Starter extends MenuItem {

    private final boolean vegetarian;

    public Starter(String id, String name, long priceCents, int stock, boolean vegetarian) {
        super(id, name, priceCents, stock);
        this.vegetarian = vegetarian;
    }

    public boolean isVegetarian() { return vegetarian; }

    @Override
    public String getCategory() { return "Starter"; }

    @Override
    public int getPrepMinutes() { return 5; }

    @Override
    public double getVatRate() { return 0.07; }

    @Override
    public String getDetails() { return vegetarian ? "vegetarian" : "contains meat/fish"; }

    @Override
    public String[] getExtraFields() { return new String[] { String.valueOf(vegetarian), "" }; }
}

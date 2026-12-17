package restaurant.model;

public class MainCourse extends MenuItem {

    private final boolean vegetarian;
    private final int spiceLevel;

    public MainCourse(String id, String name, long priceCents, int stock,
                      boolean vegetarian, int spiceLevel) {
        super(id, name, priceCents, stock);
        if (spiceLevel < 0 || spiceLevel > 3) {
            throw new IllegalArgumentException("Spice level must be 0-3: " + spiceLevel);
        }
        this.vegetarian = vegetarian;
        this.spiceLevel = spiceLevel;
    }

    public boolean isVegetarian() { return vegetarian; }

    public int getSpiceLevel() { return spiceLevel; }

    @Override
    public String getCategory() { return "Main course"; }

    @Override
    public int getPrepMinutes() { return 15; }

    @Override
    public double getVatRate() { return 0.07; }

    @Override
    public String getDetails() {
        return (vegetarian ? "vegetarian" : "meat/fish") + ", spice " + spiceLevel;
    }

    @Override
    public String[] getExtraFields() {
        return new String[] { String.valueOf(vegetarian), String.valueOf(spiceLevel) };
    }
}

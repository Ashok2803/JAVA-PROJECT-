package restaurant.model;

public class Drink extends MenuItem {

    private final int volumeMl;
    private final boolean alcoholic;

    public Drink(String id, String name, long priceCents, int stock, int volumeMl, boolean alcoholic) {
        super(id, name, priceCents, stock);
        this.volumeMl = volumeMl;
        this.alcoholic = alcoholic;
    }

    public int getVolumeMl() { return volumeMl; }

    public boolean isAlcoholic() { return alcoholic; }

    @Override
    public String getCategory() { return "Drink"; }

    @Override
    public int getPrepMinutes() { return 2; }

    /** On-premises drinks carry the full VAT rate. */
    @Override
    public double getVatRate() { return 0.19; }

    @Override
    public String getDetails() { return volumeMl + " ml" + (alcoholic ? ", alcoholic" : ""); }

    @Override
    public String[] getExtraFields() {
        return new String[] { String.valueOf(volumeMl), String.valueOf(alcoholic) };
    }
}

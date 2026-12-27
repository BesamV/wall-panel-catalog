package catalog.model;

public class PriceKey implements Comparable<PriceKey> {

    private final double price;
    private final int id;

    public PriceKey(double price, int id) {
        this.price = price;
        this.id = id;
    }

    @Override
    public int compareTo(PriceKey other) {
        int result = Double.compare(price, other.price);
        if (result != 0) {
            return result;
        }
        return Integer.compare(id, other.id);
    }
}

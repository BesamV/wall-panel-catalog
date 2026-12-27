package catalog.model;

import java.util.Locale;

public class Panel {

    private static final double MAX_PRICE = 1_000_000;

    private final int id;
    private final String name;
    private final String category;
    private final double price;
    private final double rating;
    private final int popularity;

    public Panel(int id, String name, String category, double price, double rating, int popularity) {
        if (id <= 0) {
            throw new IllegalArgumentException("The ID must be a positive number.");
        }
        if (name.trim().isEmpty() || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Name and category cannot be empty.");
        }
        if (name.contains(",") || category.contains(",")) {
            throw new IllegalArgumentException("Name and category cannot contain a comma.");
        }
        if (!(price > 0 && price <= MAX_PRICE)) {
            throw new IllegalArgumentException("The price must be more than 0 and at most 1000000.");
        }
        if (!(rating >= 0 && rating <= 5)) {
            throw new IllegalArgumentException("The rating must be from 0 to 5.");
        }
        if (popularity < 0) {
            throw new IllegalArgumentException("The popularity cannot be negative.");
        }
        this.id = id;
        this.name = name.trim();
        this.category = category.trim();
        this.price = price;
        this.rating = rating;
        this.popularity = popularity;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public double getRating() {
        return rating;
    }

    public int getPopularity() {
        return popularity;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "#%-5d %-30s %-13s %8.0f MKD   rating %.1f   popularity %d",
                id, name, category, price, rating, popularity);
    }
}

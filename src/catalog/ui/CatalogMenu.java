package catalog.ui;

import catalog.data.ProductFile;
import catalog.model.Panel;
import catalog.model.PanelOrder;
import catalog.service.PanelCatalog;
import edu.princeton.cs.algs4.ST;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;

public class CatalogMenu {

    private static final int TOP = 10;

    private final PanelCatalog catalog;
    private final String file;

    public CatalogMenu(PanelCatalog catalog, String file) {
        this.catalog = catalog;
        this.file = file;
    }

    public void start() {
        while (true) {
            printMenu();
            int choice = ConsoleInput.readInt("Choose: ", 0, 12);
            if (choice == 0) {
                System.out.println("Goodbye!");
                return;
            }
            try {
                handle(choice);
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
            ConsoleInput.waitForEnter();
        }
    }

    private void printMenu() {
        System.out.println("\n===== Wall Panel Catalog (" + catalog.size() + " products) =====");
        System.out.println(" 1. Add a product");
        System.out.println(" 2. Update a product");
        System.out.println(" 3. Remove a product");
        System.out.println(" 4. Search by ID");
        System.out.println(" 5. Search by name");
        System.out.println(" 6. Filter by category and price");
        System.out.println(" 7. Sort products");
        System.out.println(" 8. Highest rated");
        System.out.println(" 9. Most popular");
        System.out.println("10. Cheapest and most expensive");
        System.out.println("11. Most searched products");
        System.out.println("12. Save the catalog");
        System.out.println(" 0. Exit");
    }

    private void handle(int choice) {
        switch (choice) {
            case 1:
                addProduct();
                break;
            case 2:
                updateProduct();
                break;
            case 3:
                removeProduct();
                break;
            case 4:
                System.out.println(catalog.searchById(readId()));
                break;
            case 5:
                System.out.println(catalog.searchByName(ConsoleInput.readText("Full name: ")));
                break;
            case 6:
                filterProducts();
                break;
            case 7:
                sortProducts();
                break;
            case 8:
                print(catalog.highestRated(TOP), TOP);
                break;
            case 9:
                print(catalog.mostPopular(TOP), TOP);
                break;
            case 10:
                showPriceExtremes();
                break;
            case 11:
                showMostSearched();
                break;
            default:
                save();
        }
    }

    private int readId() {
        return ConsoleInput.readInt("Product ID: ", 1, Integer.MAX_VALUE);
    }

    private void addProduct() {
        String name = ConsoleInput.readText("Name: ");
        showCategories();
        String category = ConsoleInput.readText("Category: ");
        double price = ConsoleInput.readNumber("Price (MKD): ");
        double rating = ConsoleInput.readNumber("Rating (0 to 5): ");
        int popularity = ConsoleInput.readInt("Popularity: ", 0, Integer.MAX_VALUE);
        Panel panel = new Panel(catalog.nextId(), name, category, price, rating, popularity);
        catalog.add(panel);
        System.out.println("Added: " + panel);
    }

    private void updateProduct() {
        Panel old = catalog.get(readId());
        System.out.println(old);
        System.out.println("Press Enter to keep the old value.");
        String name = readOrKeep("New name: ", old.getName());
        String category = readOrKeep("New category: ", old.getCategory());
        double price = parseNumber(readOrKeep("New price: ", String.valueOf(old.getPrice())));
        double rating = parseNumber(readOrKeep("New rating: ", String.valueOf(old.getRating())));
        int popularity = parseWholeNumber(readOrKeep("New popularity: ", String.valueOf(old.getPopularity())));
        Panel changed = new Panel(old.getId(), name, category, price, rating, popularity);
        catalog.update(changed);
        System.out.println("Updated: " + changed);
    }

    private String readOrKeep(String message, String oldValue) {
        String text = ConsoleInput.readLine(message);
        return text.isEmpty() ? oldValue : text;
    }

    private double parseNumber(String text) {
        try {
            return Double.parseDouble(text.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(text + " is not a number.");
        }
    }

    private int parseWholeNumber(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(text + " is not a whole number.");
        }
    }

    private void removeProduct() {
        int id = readId();
        System.out.println(catalog.get(id));
        if (ConsoleInput.readLine("Remove this product? (y/n): ").equalsIgnoreCase("y")) {
            catalog.remove(id);
            System.out.println("Removed.");
        }
    }

    private void showCategories() {
        ST<String, Integer> counts = catalog.countByCategory();
        System.out.println("Categories:");
        for (String category : counts.keys()) {
            System.out.println("  " + category + " (" + counts.get(category) + ")");
        }
    }

    private void filterProducts() {
        showCategories();
        String category = ConsoleInput.readLine("Category (Enter for all): ");
        double min = ConsoleInput.readNumber("Lowest price: ");
        double max = ConsoleInput.readNumber("Highest price: ");
        print(catalog.filter(category, min, max), readLimit());
    }

    private void sortProducts() {
        int field = ConsoleInput.readInt("Sort by 1) price  2) rating  3) popularity: ", 1, 3);
        int direction = ConsoleInput.readInt("Order 1) low to high  2) high to low: ", 1, 2);
        Comparator<Panel> comparator = PanelOrder.BY_PRICE;
        if (field == 2) {
            comparator = PanelOrder.BY_RATING;
        } else if (field == 3) {
            comparator = PanelOrder.BY_POPULARITY;
        }
        if (direction == 2) {
            comparator = comparator.reversed();
        }
        print(catalog.sort(comparator), readLimit());
    }

    private int readLimit() {
        return ConsoleInput.readInt("How many to show: ", 1, Integer.MAX_VALUE);
    }

    private void showPriceExtremes() {
        System.out.println("--- Cheapest ---");
        print(catalog.cheapest(TOP), TOP);
        System.out.println("--- Most expensive ---");
        print(catalog.mostExpensive(TOP), TOP);
    }

    private void showMostSearched() {
        List<Panel> panels = catalog.mostSearched(TOP);
        if (panels.isEmpty()) {
            System.out.println("Nothing has been searched yet.");
        }
        for (Panel panel : panels) {
            System.out.println("Searches: " + catalog.getSearchCount(panel.getId()) + "   " + panel);
        }
    }

    private void print(List<Panel> panels, int limit) {
        if (panels.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        int shown = Math.min(limit, panels.size());
        for (int i = 0; i < shown; i++) {
            System.out.println(panels.get(i));
        }
        System.out.println("Showing " + shown + " of " + panels.size() + ".");
    }

    private void save() {
        try {
            ProductFile.save(file, catalog);
            System.out.println("Saved to " + file);
        } catch (IOException e) {
            System.out.println("Error: could not save the file.");
        }
    }
}

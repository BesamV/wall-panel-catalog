package catalog.data;

import catalog.model.Panel;
import catalog.service.PanelCatalog;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DataGenerator {

    private static final String[] CATEGORIES = {"PVC", "3D PVC", "Brick Foam", "WPC", "Solid Wood",
            "Hexagon Wood", "Slat Wood", "PU Stone", "Marble Sheet", "Acoustic"};
    private static final int[] MIN_PRICE = {150, 180, 120, 450, 700, 300, 1500, 1200, 900, 600};
    private static final int[] MAX_PRICE = {350, 450, 250, 900, 1800, 650, 2600, 2400, 2000, 1400};
    private static final String[] COLORS = {"White", "Ivory", "Grey", "Graphite", "Black",
            "Beige", "Sand", "Cream", "Brown", "Silver"};

    public static List<Panel> generate(int count, long seed) {
        Random random = new Random(seed);
        List<Panel> panels = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            int category = i % CATEGORIES.length;
            String name = COLORS[random.nextInt(COLORS.length)] + " " + CATEGORIES[category] + " " + (i + 1);
            int steps = (MAX_PRICE[category] - MIN_PRICE[category]) / 10;
            double price = MIN_PRICE[category] + random.nextInt(steps + 1) * 10;
            double rating = (30 + random.nextInt(21)) / 10.0;
            int popularity = random.nextInt(1001);
            panels.add(new Panel(1001 + i, name, CATEGORIES[category], price, rating, popularity));
        }
        return panels;
    }

    public static void main(String[] args) throws IOException {
        int count = args.length > 0 ? Integer.parseInt(args[0]) : 600;
        String path = args.length > 1 ? args[1] : "data/panels.csv";
        PanelCatalog catalog = new PanelCatalog();
        for (Panel panel : generate(count, 42)) {
            catalog.add(panel);
        }
        ProductFile.save(path, catalog);
        System.out.println("Wrote " + count + " products to " + path);
    }
}

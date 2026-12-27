package catalog.test;

import catalog.algorithms.MergeSort;
import catalog.data.DataGenerator;
import catalog.data.ProductFile;
import catalog.model.Panel;
import catalog.model.PanelOrder;
import catalog.service.PanelCatalog;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class CatalogTests {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws IOException {
        testAddAndSearch();
        testDuplicatesRejected();
        testInvalidValuesRejected();
        testUpdate();
        testRemove();
        testPriceFilter();
        testMergeSort();
        testTopLists();
        testSearchCounting();
        testEmptyCatalog();
        testBadFileLines();
        testDatasetSizes();
        System.out.println("\nPassed: " + passed + "   Failed: " + failed);
    }

    private static void testAddAndSearch() {
        title("Add and search");
        PanelCatalog catalog = sample();
        check("search by ID finds the product", catalog.searchById(2).getName().equals("Oak Slat"));
        check("search by name ignores upper and lower case", catalog.searchByName("oak slat").getId() == 2);
        check("unknown ID gives an error", fails(() -> catalog.searchById(99)));
        check("unknown name gives an error", fails(() -> catalog.searchByName("Nothing")));
    }

    private static void testDuplicatesRejected() {
        title("Duplicate keys");
        PanelCatalog catalog = sample();
        check("same ID is rejected", fails(() -> catalog.add(new Panel(1, "Other", "PVC", 10, 4, 1))));
        check("same name is rejected", fails(() -> catalog.add(new Panel(9, "OAK SLAT", "PVC", 10, 4, 1))));
        check("the catalog did not change", catalog.size() == 4);
    }

    private static void testInvalidValuesRejected() {
        title("Invalid input");
        check("price 0 is rejected", fails(() -> new Panel(9, "A", "PVC", 0, 4, 1)));
        check("rating 6 is rejected", fails(() -> new Panel(9, "A", "PVC", 10, 6, 1)));
        check("empty name is rejected", fails(() -> new Panel(9, "  ", "PVC", 10, 4, 1)));
        check("negative popularity is rejected", fails(() -> new Panel(9, "A", "PVC", 10, 4, -1)));
        check("comma in a name is rejected", fails(() -> new Panel(9, "A,B", "PVC", 10, 4, 1)));
    }

    private static void testUpdate() {
        title("Update");
        PanelCatalog catalog = sample();
        catalog.update(new Panel(1, "White Wave New", "3D PVC", 900, 4.0, 50));
        check("new name is found", catalog.searchByName("White Wave New").getId() == 1);
        check("old name is gone", fails(() -> catalog.searchByName("White Wave")));
        check("price order is updated", catalog.getAll().get(2).getId() == 1);
        check("size stays the same", catalog.size() == 4);
        check("name of another product is rejected",
                fails(() -> catalog.update(new Panel(1, "Oak Slat", "PVC", 10, 4, 1))));
    }

    private static void testRemove() {
        title("Remove");
        PanelCatalog catalog = sample();
        catalog.searchById(2);
        catalog.remove(2);
        check("size goes down", catalog.size() == 3);
        check("removed product is not found", fails(() -> catalog.searchById(2)));
        check("removed product leaves the price filter", catalog.filter("", 0, 10000).size() == 3);
        check("removed product leaves the search report", catalog.mostSearched(10).isEmpty());
        check("removing it again gives an error", fails(() -> catalog.remove(2)));
    }

    private static void testPriceFilter() {
        title("Filter by category and price");
        PanelCatalog catalog = sample();
        check("both limits are included", catalog.filter("", 180, 700).size() == 3);
        check("category is applied", catalog.filter("pu stone", 0, 10000).size() == 1);
        check("empty range gives an empty list", catalog.filter("", 2000, 3000).isEmpty());
        check("lowest above highest gives an error", fails(() -> catalog.filter("", 500, 100)));
    }

    private static void testMergeSort() {
        title("Own merge sort");
        Comparator<Integer> natural = Comparator.naturalOrder();
        List<Integer> empty = new ArrayList<>();
        MergeSort.sort(empty, natural);
        check("empty list", empty.isEmpty());

        List<Integer> numbers = new ArrayList<>(Arrays.asList(5, 1, 4, 1, 3));
        MergeSort.sort(numbers, natural);
        check("duplicates", numbers.equals(Arrays.asList(1, 1, 3, 4, 5)));
        MergeSort.sort(numbers, natural.reversed());
        check("high to low", numbers.equals(Arrays.asList(5, 4, 3, 1, 1)));

        Random random = new Random(7);
        List<Integer> mine = new ArrayList<>();
        for (int i = 0; i < 10000; i++) {
            mine.add(random.nextInt(500));
        }
        List<Integer> expected = new ArrayList<>(mine);
        Collections.sort(expected);
        MergeSort.sort(mine, natural);
        check("10000 random numbers match Java's sort", mine.equals(expected));

        List<Panel> panels = sample().sort(PanelOrder.BY_POPULARITY.reversed());
        check("products sorted by popularity", panels.get(0).getPopularity() == 900);
    }

    private static void testTopLists() {
        title("Priority queue lists");
        PanelCatalog catalog = sample();
        check("highest rated", catalog.highestRated(1).get(0).getId() == 3);
        check("most popular", catalog.mostPopular(1).get(0).getId() == 4);
        check("cheapest", catalog.cheapest(1).get(0).getId() == 1);
        check("most expensive", catalog.mostExpensive(1).get(0).getId() == 3);
        check("asking for more than exists returns all", catalog.cheapest(100).size() == 4);
        check("asking for 0 returns nothing", catalog.highestRated(0).isEmpty());
    }

    private static void testSearchCounting() {
        title("Search counting");
        PanelCatalog catalog = sample();
        catalog.searchById(3);
        catalog.searchById(3);
        catalog.searchByName("Oak Slat");
        check("counts are correct", catalog.getSearchCount(3) == 2 && catalog.getSearchCount(2) == 1);
        check("most searched comes first", catalog.mostSearched(10).get(0).getId() == 3);
        check("unsearched products are not listed", catalog.mostSearched(10).size() == 2);
    }

    private static void testEmptyCatalog() {
        title("Empty catalog");
        PanelCatalog catalog = new PanelCatalog();
        check("no products in lists", catalog.getAll().isEmpty() && catalog.cheapest(5).isEmpty());
        check("filter returns nothing", catalog.filter("", 0, 100).isEmpty());
        check("search gives an error", fails(() -> catalog.searchById(1)));
    }

    private static void testBadFileLines() throws IOException {
        title("File with mistakes");
        Path file = Files.createTempFile("panels", ".csv");
        Files.write(file, Arrays.asList("id,name,category,price,rating,popularity",
                "1,Good,PVC,100,4.0,5", "2,Bad price,PVC,abc,4.0,5", "3,Too short,PVC",
                "1,Same id,PVC,100,4.0,5", "4,Also good,PVC,200,3.5,1"), StandardCharsets.UTF_8);
        PanelCatalog catalog = new PanelCatalog();
        List<String> problems = ProductFile.load(file.toString(), catalog);
        Files.delete(file);
        check("good lines are loaded", catalog.size() == 2);
        check("bad lines are reported", problems.size() == 3);
    }

    private static void testDatasetSizes() {
        title("Different dataset sizes");
        for (int size : new int[]{500, 5000, 50000}) {
            PanelCatalog catalog = new PanelCatalog();
            for (Panel panel : DataGenerator.generate(size, 1)) {
                catalog.add(panel);
            }
            check(size + " products are stored and found",
                    catalog.size() == size && catalog.searchById(1000 + size).getId() == 1000 + size);
        }
    }

    private static PanelCatalog sample() {
        PanelCatalog catalog = new PanelCatalog();
        catalog.add(new Panel(1, "White Wave", "3D PVC", 180, 4.1, 300));
        catalog.add(new Panel(2, "Oak Slat", "Slat Wood", 700, 4.5, 100));
        catalog.add(new Panel(3, "Grey Rock", "PU Stone", 1450, 4.9, 250));
        catalog.add(new Panel(4, "Hex Oak", "Hexagon Wood", 320, 3.8, 900));
        return catalog;
    }

    private static void title(String text) {
        System.out.println("\n" + text);
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((ok ? "  PASS  " : "  FAIL  ") + name);
    }

    private static boolean fails(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }
}

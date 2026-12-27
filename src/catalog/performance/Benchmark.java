package catalog.performance;

import catalog.algorithms.MergeSort;
import catalog.data.DataGenerator;
import catalog.model.Panel;
import catalog.model.PanelOrder;
import catalog.service.PanelCatalog;
import edu.princeton.cs.algs4.BST;
import edu.princeton.cs.algs4.SeparateChainingHashST;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class Benchmark {

    private static final int[] SIZES = {1000, 5000, 10000, 50000, 100000};
    private static final int RUNS = 9;
    private static int found = 0;

    public static void main(String[] args) {
        for (int i = 0; i < 5; i++) {
            compareTables(10000);
            sortAndRange(10000);
        }

        System.out.println("BST vs HashST, time in ms for N operations (median of " + RUNS + " runs)");
        System.out.println("N,BST insert,Hash insert,BST found,Hash found,BST missing,Hash missing");
        for (int size : SIZES) {
            print(size, compareTables(size));
        }

        System.out.println();
        System.out.println("Own merge sort, and 1000 price range queries, time in ms");
        System.out.println("N,merge sort by price,tree range queries,checking every product");
        for (int size : SIZES) {
            print(size, sortAndRange(size));
        }
    }

    private static double[] compareTables(int size) {
        Random random = new Random(size);
        Set<Integer> unique = new LinkedHashSet<>();
        while (unique.size() < 2 * size) {
            unique.add(random.nextInt(Integer.MAX_VALUE));
        }
        List<Integer> keys = new ArrayList<>(unique);
        List<Integer> stored = keys.subList(0, size);
        List<Integer> missing = keys.subList(size, 2 * size);

        double[][] times = new double[6][RUNS];
        for (int run = 0; run < RUNS; run++) {
            BST<Integer, Integer> tree = new BST<>();
            SeparateChainingHashST<Integer, Integer> table = new SeparateChainingHashST<>();

            long start = System.nanoTime();
            for (Integer key : stored) {
                tree.put(key, key);
            }
            times[0][run] = since(start);

            start = System.nanoTime();
            for (Integer key : stored) {
                table.put(key, key);
            }
            times[1][run] = since(start);

            times[2][run] = searchTree(tree, stored);
            times[3][run] = searchTable(table, stored);
            times[4][run] = searchTree(tree, missing);
            times[5][run] = searchTable(table, missing);
        }
        return medians(times);
    }

    private static double searchTree(BST<Integer, Integer> tree, List<Integer> keys) {
        long start = System.nanoTime();
        for (Integer key : keys) {
            if (tree.get(key) != null) {
                found++;
            }
        }
        return since(start);
    }

    private static double searchTable(SeparateChainingHashST<Integer, Integer> table, List<Integer> keys) {
        long start = System.nanoTime();
        for (Integer key : keys) {
            if (table.get(key) != null) {
                found++;
            }
        }
        return since(start);
    }

    private static double[] sortAndRange(int size) {
        List<Panel> panels = DataGenerator.generate(size, 5);
        PanelCatalog catalog = new PanelCatalog();
        for (Panel panel : panels) {
            catalog.add(panel);
        }

        double[][] times = new double[3][RUNS];
        for (int run = 0; run < RUNS; run++) {
            List<Panel> copy = new ArrayList<>(panels);
            long start = System.nanoTime();
            MergeSort.sort(copy, PanelOrder.BY_PRICE);
            times[0][run] = since(start);

            start = System.nanoTime();
            for (int i = 0; i < 1000; i++) {
                found += catalog.filter("", 2500 + i % 10, 2510 + i % 10).size();
            }
            times[1][run] = since(start);

            start = System.nanoTime();
            for (int i = 0; i < 1000; i++) {
                for (Panel panel : panels) {
                    if (panel.getPrice() >= 2500 + i % 10 && panel.getPrice() <= 2510 + i % 10) {
                        found++;
                    }
                }
            }
            times[2][run] = since(start);
        }
        return medians(times);
    }

    private static double since(long start) {
        return (System.nanoTime() - start) / 1_000_000.0;
    }

    private static double[] medians(double[][] times) {
        double[] result = new double[times.length];
        for (int i = 0; i < times.length; i++) {
            Arrays.sort(times[i]);
            result[i] = times[i][RUNS / 2];
        }
        return result;
    }

    private static void print(int size, double[] values) {
        StringBuilder line = new StringBuilder().append(size);
        for (double value : values) {
            line.append(String.format(Locale.US, ",%.3f", value));
        }
        System.out.println(line);
    }
}

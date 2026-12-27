package catalog.service;

import catalog.algorithms.MergeSort;
import catalog.model.Panel;
import catalog.model.PanelOrder;
import catalog.model.PriceKey;
import edu.princeton.cs.algs4.MaxPQ;
import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.RedBlackBST;
import edu.princeton.cs.algs4.ST;
import edu.princeton.cs.algs4.SeparateChainingHashST;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class PanelCatalog {

    private final SeparateChainingHashST<Integer, Panel> byId = new SeparateChainingHashST<>();
    private final SeparateChainingHashST<String, Panel> byName = new SeparateChainingHashST<>();
    private final RedBlackBST<PriceKey, Panel> byPrice = new RedBlackBST<>();
    private final SeparateChainingHashST<Integer, Integer> searchCounts = new SeparateChainingHashST<>();
    private int highestId = 1000;

    public void add(Panel panel) {
        if (byId.contains(panel.getId())) {
            throw new IllegalArgumentException("A product with ID " + panel.getId() + " already exists.");
        }
        if (byName.contains(nameKey(panel.getName()))) {
            throw new IllegalArgumentException("A product named " + panel.getName() + " already exists.");
        }
        insert(panel);
        highestId = Math.max(highestId, panel.getId());
    }

    public void update(Panel changed) {
        Panel old = get(changed.getId());
        Panel sameName = byName.get(nameKey(changed.getName()));
        if (sameName != null && sameName.getId() != changed.getId()) {
            throw new IllegalArgumentException("A product named " + changed.getName() + " already exists.");
        }
        delete(old);
        insert(changed);
    }

    public void remove(int id) {
        delete(get(id));
        searchCounts.delete(id);
    }

    private void insert(Panel panel) {
        byId.put(panel.getId(), panel);
        byName.put(nameKey(panel.getName()), panel);
        byPrice.put(new PriceKey(panel.getPrice(), panel.getId()), panel);
    }

    private void delete(Panel panel) {
        byId.delete(panel.getId());
        byName.delete(nameKey(panel.getName()));
        byPrice.delete(new PriceKey(panel.getPrice(), panel.getId()));
    }

    private String nameKey(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }

    public Panel get(int id) {
        Panel panel = byId.get(id);
        if (panel == null) {
            throw new IllegalArgumentException("There is no product with ID " + id + ".");
        }
        return panel;
    }

    public Panel searchById(int id) {
        Panel panel = get(id);
        countSearch(panel);
        return panel;
    }

    public Panel searchByName(String name) {
        Panel panel = byName.get(nameKey(name));
        if (panel == null) {
            throw new IllegalArgumentException("There is no product named " + name + ".");
        }
        countSearch(panel);
        return panel;
    }

    private void countSearch(Panel panel) {
        searchCounts.put(panel.getId(), getSearchCount(panel.getId()) + 1);
    }

    public int getSearchCount(int id) {
        Integer count = searchCounts.get(id);
        return count == null ? 0 : count;
    }

    public List<Panel> mostSearched(int limit) {
        List<Panel> searched = new ArrayList<>();
        for (int id : searchCounts.keys()) {
            searched.add(byId.get(id));
        }
        Comparator<Panel> byCount =
                (first, second) -> Integer.compare(getSearchCount(first.getId()), getSearchCount(second.getId()));
        MergeSort.sort(searched, byCount.reversed());
        return searched.subList(0, Math.min(limit, searched.size()));
    }

    public List<Panel> getAll() {
        List<Panel> result = new ArrayList<>();
        for (PriceKey key : byPrice.keys()) {
            result.add(byPrice.get(key));
        }
        return result;
    }

    public List<Panel> filter(String category, double minPrice, double maxPrice) {
        if (minPrice > maxPrice) {
            throw new IllegalArgumentException("The lowest price cannot be more than the highest price.");
        }
        PriceKey from = new PriceKey(minPrice, 0);
        PriceKey to = new PriceKey(maxPrice, Integer.MAX_VALUE);
        List<Panel> result = new ArrayList<>();
        for (PriceKey key : byPrice.keys(from, to)) {
            Panel panel = byPrice.get(key);
            if (category.isEmpty() || panel.getCategory().equalsIgnoreCase(category)) {
                result.add(panel);
            }
        }
        return result;
    }

    public List<Panel> sort(Comparator<Panel> comparator) {
        List<Panel> result = getAll();
        MergeSort.sort(result, comparator);
        return result;
    }

    public List<Panel> highestRated(int limit) {
        return takeLargest(PanelOrder.BY_RATING, limit);
    }

    public List<Panel> mostPopular(int limit) {
        return takeLargest(PanelOrder.BY_POPULARITY, limit);
    }

    public List<Panel> mostExpensive(int limit) {
        return takeLargest(PanelOrder.BY_PRICE, limit);
    }

    public List<Panel> cheapest(int limit) {
        MinPQ<Panel> queue = new MinPQ<>(PanelOrder.BY_PRICE);
        for (Panel panel : getAll()) {
            queue.insert(panel);
        }
        List<Panel> result = new ArrayList<>();
        while (result.size() < limit && !queue.isEmpty()) {
            result.add(queue.delMin());
        }
        return result;
    }

    private List<Panel> takeLargest(Comparator<Panel> comparator, int limit) {
        MaxPQ<Panel> queue = new MaxPQ<>(comparator);
        for (Panel panel : getAll()) {
            queue.insert(panel);
        }
        List<Panel> result = new ArrayList<>();
        while (result.size() < limit && !queue.isEmpty()) {
            result.add(queue.delMax());
        }
        return result;
    }

    public ST<String, Integer> countByCategory() {
        ST<String, Integer> counts = new ST<>();
        for (Panel panel : getAll()) {
            Integer count = counts.get(panel.getCategory());
            counts.put(panel.getCategory(), count == null ? 1 : count + 1);
        }
        return counts;
    }

    public int size() {
        return byId.size();
    }

    public int nextId() {
        return highestId + 1;
    }
}

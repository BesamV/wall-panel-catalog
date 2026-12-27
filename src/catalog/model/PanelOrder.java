package catalog.model;

import java.util.Comparator;

public class PanelOrder {

    public static final Comparator<Panel> BY_PRICE =
            (first, second) -> Double.compare(first.getPrice(), second.getPrice());

    public static final Comparator<Panel> BY_POPULARITY =
            (first, second) -> Integer.compare(first.getPopularity(), second.getPopularity());

    public static final Comparator<Panel> BY_RATING = (first, second) -> {
        int result = Double.compare(first.getRating(), second.getRating());
        if (result != 0) {
            return result;
        }
        return Integer.compare(first.getPopularity(), second.getPopularity());
    };
}

package catalog.data;

import catalog.algorithms.MergeSort;
import catalog.model.Panel;
import catalog.service.PanelCatalog;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class ProductFile {

    private static final String HEADER = "id,name,category,price,rating,popularity";

    public static List<String> load(String file, PanelCatalog catalog) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(file), StandardCharsets.UTF_8);
        List<String> problems = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            try {
                catalog.add(parse(line));
            } catch (IllegalArgumentException e) {
                problems.add("Line " + (i + 1) + " skipped: " + e.getMessage());
            }
        }
        return problems;
    }

    private static Panel parse(String line) {
        String[] parts = line.split(",");
        if (parts.length != 6) {
            throw new IllegalArgumentException("Expected 6 values but found " + parts.length + ".");
        }
        return new Panel(Integer.parseInt(parts[0].trim()), parts[1], parts[2],
                Double.parseDouble(parts[3].trim()), Double.parseDouble(parts[4].trim()),
                Integer.parseInt(parts[5].trim()));
    }

    public static void save(String file, PanelCatalog catalog) throws IOException {
        List<Panel> panels = catalog.getAll();
        Comparator<Panel> byId = (first, second) -> Integer.compare(first.getId(), second.getId());
        MergeSort.sort(panels, byId);

        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Panel panel : panels) {
            lines.add(String.format(Locale.US, "%d,%s,%s,%.2f,%.1f,%d", panel.getId(), panel.getName(),
                    panel.getCategory(), panel.getPrice(), panel.getRating(), panel.getPopularity()));
        }
        Path path = Paths.get(file);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.write(path, lines, StandardCharsets.UTF_8);
    }
}

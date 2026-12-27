package catalog;

import catalog.data.ProductFile;
import catalog.service.PanelCatalog;
import catalog.ui.CatalogMenu;

import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        String file = args.length > 0 ? args[0] : "data/panels.csv";
        PanelCatalog catalog = new PanelCatalog();
        try {
            for (String problem : ProductFile.load(file, catalog)) {
                System.out.println(problem);
            }
            System.out.println("Loaded " + catalog.size() + " products from " + file);
        } catch (IOException e) {
            System.out.println("Could not read " + file + ". Starting with an empty catalog.");
        }
        new CatalogMenu(catalog, file).start();
    }
}

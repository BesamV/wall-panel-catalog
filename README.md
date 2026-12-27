# Wall Panel Catalog

Data Structures term project 2026/2027, Project 3: E-commerce Product Search and Ranking System. The products are decorative wall panels.

Besam Veseli, student ID 1008984, International Balkan University

Repository: https://github.com/BesamV/wall-panel-catalog

## Requirements

- Java JDK 11 or newer
- The algs4 library is included in `lib/algs4.jar`. It is built from https://github.com/kevin-wayne/algs4 (licence in `lib/algs4-LICENSE.txt`).

## Run

Open a terminal in the project folder and compile:

```
javac -encoding UTF-8 -cp lib/algs4.jar -sourcepath src -d out src/catalog/Main.java src/catalog/test/CatalogTests.java src/catalog/performance/Benchmark.java src/catalog/data/DataGenerator.java
```

Start the program on Windows:

```
java -cp "out;lib/algs4.jar" catalog.Main
```

Start the program on macOS or Linux:

```
java -cp out:lib/algs4.jar catalog.Main
```

In VS Code, install the Extension Pack for Java, open the project folder, open `src/catalog/Main.java` and press Run.

## Menu

| Option | Action |
|---|---|
| 1, 2, 3 | Add, update, remove a product |
| 4, 5 | Search by ID or by name |
| 6 | Filter by category and price range |
| 7 | Sort by price, rating or popularity |
| 8, 9 | Highest rated and most popular products |
| 10 | Cheapest and most expensive products |
| 11 | Most searched products |
| 12 | Save the catalog to the CSV file |

## Tests and benchmark

The commands below are for Windows. On macOS or Linux use `out:lib/algs4.jar`.

```
java -cp "out;lib/algs4.jar" catalog.test.CatalogTests
java -cp "out;lib/algs4.jar" catalog.performance.Benchmark
```

The tests have 12 groups with 48 checks and end with `Passed: 48   Failed: 0`. The benchmark compares BST and hash table for 1,000 to 100,000 keys, and also times sorting and price range queries.

## Dataset

`data/panels.csv` holds 600 simulated products in 10 categories, with the columns `id,name,category,price,rating,popularity`. Prices are in MKD. To generate the file again:

```
java -cp "out;lib/algs4.jar" catalog.data.DataGenerator 600 data/panels.csv
```

## Project structure

| Folder | Content |
|---|---|
| `src/catalog` | `Main` |
| `src/catalog/model` | `Panel`, `PriceKey`, `PanelOrder` |
| `src/catalog/service` | `PanelCatalog` |
| `src/catalog/algorithms` | `MergeSort` |
| `src/catalog/data` | `ProductFile`, `DataGenerator` |
| `src/catalog/ui` | `CatalogMenu`, `ConsoleInput` |
| `src/catalog/test` | `CatalogTests` |
| `src/catalog/performance` | `Benchmark` |
| `data` | Product dataset |
| `results` | Output of the tests, the benchmark and a sample session |
| `docs` | Report and UML class diagram |

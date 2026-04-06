// Q1B.3 + Q1C driver
// ============================================================
package search;

import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

// main driver for Q1 - generates dataset, benchmarks searches, demos hybrid index
// run: java -cp src search.SearchBenchmark
public class SearchBenchmark {

    static final int    N    = 100_000;
    static final int    RUNS = 5;
    static final Random RNG  = new Random(42);

    static final String[] CATS = {
        "Electronics", "Laptops", "Phones", "Tablets", "Accessories"
    };

    public static void main(String[] args) {

        // generate N unique product IDs from [1, 200000]
        Integer[] pool = new Integer[200_000];
        for (int i = 0; i < pool.length; i++) pool[i] = i + 1;
        Collections.shuffle(Arrays.asList(pool), RNG);

        Product[] products = new Product[N];
        for (int i = 0; i < N; i++) {
            int id = pool[i];
            products[i] = new Product(id, "Product_" + id, CATS[i % CATS.length],
                                      10 + RNG.nextDouble() * 990, RNG.nextInt(100));
        }

        // sort by id - required before binary search can work
        Arrays.sort(products, (a, b) -> Integer.compare(a.getProductId(), b.getProductId()));

        System.out.println("================================================================");
        System.out.printf("TECHMART SEARCH PERFORMANCE ANALYSIS (n = %,d products)%n", N);
        System.out.println("================================================================\n");

        System.out.println("SEQUENTIAL SEARCH:");
        System.out.printf("  Best Case  (ID at index 0):   %8.3f ms%n",
            time(() -> SearchAlgorithms.sequentialSearchById(products, products[0].getProductId())));
        System.out.printf("  Average Case (ID at middle):  %8.3f ms%n",
            time(() -> SearchAlgorithms.sequentialSearchById(products, products[N/2].getProductId())));
        double seqAvg = time(() -> SearchAlgorithms.sequentialSearchById(products, products[N/2].getProductId()));
        System.out.printf("  Worst Case (ID not found):    %8.3f ms%n%n",
            time(() -> SearchAlgorithms.sequentialSearchById(products, -1)));

        System.out.println("BINARY SEARCH:");
        System.out.printf("  Best Case  (ID at middle):    %8.3f ms%n",
            time(() -> SearchAlgorithms.binarySearchById(products, products[N/2].getProductId())));
        double binAvg = time(() -> SearchAlgorithms.binarySearchById(products, products[N/4].getProductId()));
        System.out.printf("  Average Case (random pos):    %8.3f ms%n", binAvg);
        System.out.printf("  Worst Case (ID not found):    %8.3f ms%n%n",
            time(() -> SearchAlgorithms.binarySearchById(products, -1)));

        System.out.printf("PERFORMANCE IMPROVEMENT: Binary search is ~%.0fx faster on average%n%n",
            seqAvg / binAvg);

        // hybrid index demo
        System.out.println("HYBRID NAME SEARCH:");
        HybridIndex idx = new HybridIndex();
        idx.bulkLoad(products);

        String target = products[N/2].getProductName();
        System.out.printf("  Average search time (by name): %8.6f ms%n",
            time(() -> idx.searchByName(target)));

        // time 100 individual inserts
        Product[] newProds = new Product[100];
        for (int i = 0; i < 100; i++) {
            int id = pool[N + i];
            newProds[i] = new Product(id, "NewProduct_" + id, "New", 50.0, 10);
        }
        long insertTotal = 0;
        for (Product p : newProds) {
            long t = System.nanoTime(); idx.addProduct(p); insertTotal += System.nanoTime() - t;
        }
        System.out.printf("  Average insert time (addProduct): %8.3f ms%n",
            insertTotal / (double) newProds.length / 1_000_000.0);

        System.out.println("\n================================================================");

        // small addProduct demo
        System.out.println("\nDEMO: addProduct on small sorted array");
        Product[] sm = {
            new Product(10, "Alpha",   "A", 9.99,  5),
            new Product(30, "Charlie", "C", 29.99, 2),
            new Product(50, "Echo",    "E", 49.99, 8)
        };
        Product np = new Product(20, "Bravo", "B", 19.99, 3);
        System.out.println("  Before: " + Arrays.toString(Arrays.stream(sm).mapToInt(Product::getProductId).toArray()));
        sm = SearchAlgorithms.addProduct(sm, np);
        System.out.println("  After:  " + Arrays.toString(Arrays.stream(sm).mapToInt(Product::getProductId).toArray()));
        System.out.println("================================================================");
    }

    // runs op RUNS times and returns average ms
    static double time(Runnable op) {
        long total = 0;
        for (int i = 0; i < RUNS; i++) {
            long t = System.nanoTime(); op.run(); total += System.nanoTime() - t;
        }
        return total / (double) RUNS / 1_000_000.0;
    }
}
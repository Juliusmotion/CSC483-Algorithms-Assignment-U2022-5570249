// Q2C driver
// ============================================================
package sorting;

import java.util.Random;

// benchmarks the three sorting algorithms across 5 dataset types and 4 sizes
// run: java -cp src sorting.SortBenchmark
public class SortBenchmark {

    static final int    RUNS = 5;
    static final int[]  SIZES = {100, 1_000, 10_000, 100_000};
    static final Random RNG   = new Random(42);
    static final String[] TYPES = {
        "Random", "Sorted", "Reverse Sorted", "Nearly Sorted", "Many Duplicates"
    };

    public static void main(String[] args) {
        System.out.println("================================================================");
        System.out.println("SORTING ALGORITHMS COMPARISON");
        System.out.println("Algorithms: Insertion Sort, Merge Sort, Quick Sort");
        System.out.println("Runs per config: " + RUNS);
        System.out.println("================================================================");

        for (String type : TYPES) {
            System.out.println("\n--- " + type.toUpperCase() + " DATA ---");
            header();

            for (int n : SIZES) {
                int[] base = makeData(type, n);

                boolean skip = n >= 100_000 &&
                    (type.equals("Random") || type.equals("Reverse Sorted") || type.equals("Many Duplicates"));

                if (skip) {
                    System.out.printf("  %-16s %8d  %-12s  %-12s  %-14s  %s%n",
                        "Insertion", n, "N/A", "N/A", "N/A", "N/A");
                } else {
                    bench("Insertion", base, "insertion");
                }
                bench("Merge", base, "merge");
                bench("Quick", base, "quick");
                System.out.println();
            }
        }
        System.out.println("================================================================");
    }

    static void bench(String name, int[] base, String key) {
        double[] times = new double[RUNS];
        long comps = 0, sa = 0;
        for (int r = 0; r < RUNS; r++) {
            SortAlgorithms.SortResult res;
            if      (key.equals("insertion")) res = SortAlgorithms.insertionSort(base);
            else if (key.equals("merge"))     res = SortAlgorithms.mergeSort(base);
            else                              res = SortAlgorithms.quickSort(base);
            times[r] = res.timeMs;
            comps = res.comparisons;
            sa    = res.swapsOrAssigns;
        }
        double mean = mean(times), std = std(times, mean);
        System.out.printf("  %-16s %8d  %-12.3f  %-12.3f  %-14d  %d%n",
            name, base.length, mean, std, comps, sa);
    }

    static void header() {
        System.out.printf("  %-16s %8s  %-12s  %-12s  %-14s  %s%n",
            "Algorithm", "n", "Mean (ms)", "StdDev (ms)", "Comparisons", "Swaps/Assigns");
        System.out.println("  " + "-".repeat(85));
    }

    static double mean(double[] v) {
        double s=0; for (double x:v) s+=x; return s/v.length;
    }

    static double std(double[] v, double m) {
        double s=0; for (double x:v) s+=(x-m)*(x-m); return Math.sqrt(s/v.length);
    }

    static int[] makeData(String type, int n) {
        int[] a = new int[n];
        switch (type) {
            case "Random":
                for (int i=0;i<n;i++) a[i]=RNG.nextInt(n*10); break;
            case "Sorted":
                for (int i=0;i<n;i++) a[i]=i; break;
            case "Reverse Sorted":
                for (int i=0;i<n;i++) a[i]=n-i; break;
            case "Nearly Sorted":
                for (int i=0;i<n;i++) a[i]=i;
                int sw=Math.max(1,n/10);
                for (int i=0;i<sw;i++) {
                    int x=RNG.nextInt(n), y=RNG.nextInt(n);
                    int t=a[x]; a[x]=a[y]; a[y]=t;
                }
                break;
            case "Many Duplicates":
                for (int i=0;i<n;i++) a[i]=RNG.nextInt(10); break;
        }
        return a;
    }
}

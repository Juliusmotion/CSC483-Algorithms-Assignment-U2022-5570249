// Q2C - three sorting algorithm implementations
// ============================================================
package sorting;

import java.util.Arrays;

// Insertion Sort, Merge Sort, Quick Sort for Q2C benchmarking.
// Each method takes an int[], copies it internally, sorts the copy,
// and returns a SortResult with time, comparisons, and swaps/assigns.
public class SortAlgorithms {

    public static class SortResult {
        public final long comparisons;
        public final long swapsOrAssigns;
        public final double timeMs;
        SortResult(long c, long s, double t) { comparisons=c; swapsOrAssigns=s; timeMs=t; }
    }

    // INSERTION SORT - O(n) best / O(n²) avg+worst / O(1) space / stable
    public static SortResult insertionSort(int[] input) {
        int[] a = Arrays.copyOf(input, input.length);
        long comps = 0, swaps = 0;
        long t0 = System.nanoTime();

        for (int i = 1; i < a.length; i++) {
            int key = a[i];
            int j = i - 1;
            while (j >= 0) {
                comps++;
                if (a[j] > key) { a[j+1] = a[j]; swaps++; j--; }
                else break;
            }
            a[j+1] = key;
        }

        return new SortResult(comps, swaps, (System.nanoTime()-t0)/1e6);
    }

    // MERGE SORT - O(n log n) all cases / O(n) space / stable
    // tracks assignments instead of swaps (uses auxiliary array)
    public static SortResult mergeSort(int[] input) {
        int[] a = Arrays.copyOf(input, input.length);
        long[] c = {0}, s = {0};
        long t0 = System.nanoTime();
        mSort(a, 0, a.length-1, c, s);
        return new SortResult(c[0], s[0], (System.nanoTime()-t0)/1e6);
    }

    private static void mSort(int[] a, int l, int r, long[] c, long[] s) {
        if (l >= r) return;
        int m = (l+r)/2;
        mSort(a, l, m, c, s);
        mSort(a, m+1, r, c, s);
        merge(a, l, m, r, c, s);
    }

    private static void merge(int[] a, int l, int m, int r, long[] c, long[] s) {
        int[] tmp = new int[r-l+1];
        int i=l, j=m+1, k=0;
        while (i<=m && j<=r) {
            c[0]++;
            tmp[k++] = (a[i] <= a[j]) ? a[i++] : a[j++];
            s[0]++;
        }
        while (i<=m) { tmp[k++]=a[i++]; s[0]++; }
        while (j<=r) { tmp[k++]=a[j++]; s[0]++; }
        for (int x=0; x<tmp.length; x++) { a[l+x]=tmp[x]; s[0]++; }
    }

    // QUICK SORT - O(n log n) avg / O(n²) worst / O(log n) space / not stable
    // randomized pivot avoids worst case on sorted input
    public static SortResult quickSort(int[] input) {
        int[] a = Arrays.copyOf(input, input.length);
        long[] c = {0}, s = {0};
        long t0 = System.nanoTime();
        qSort(a, 0, a.length-1, c, s);
        return new SortResult(c[0], s[0], (System.nanoTime()-t0)/1e6);
    }

    private static void qSort(int[] a, int lo, int hi, long[] c, long[] s) {
        if (lo >= hi) return;
        int p = part(a, lo, hi, c, s);
        qSort(a, lo,   p-1, c, s);
        qSort(a, p+1,  hi,  c, s);
    }

    private static int part(int[] a, int lo, int hi, long[] c, long[] s) {
        int rp = lo + (int)(Math.random()*(hi-lo+1));
        swap(a, rp, hi, s);  // move pivot to end
        int piv = a[hi], wall = lo-1;
        for (int j=lo; j<hi; j++) {
            c[0]++;
            if (a[j] <= piv) swap(a, ++wall, j, s);
        }
        swap(a, wall+1, hi, s);
        return wall+1;
    }

    private static void swap(int[] a, int i, int j, long[] s) {
        if (i==j) return;
        int t=a[i]; a[i]=a[j]; a[j]=t; s[0]++;
    }
}

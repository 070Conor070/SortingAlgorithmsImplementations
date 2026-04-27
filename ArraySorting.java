import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

/**
 * ArraySorting.java
 * CS 3345 - Data Structures & Algorithm Analysis
 * Assignment 3 - Spring 2026
 *
 * Implements and benchmarks: Insertion Sort, Heap Sort, Merge Sort,
 * Quick Sort (no cutoff), and Quick Sort with cutoffs (10, 50, 200).
 * Records runtimes using System.nanoTime() and memory usage.
 * Outputs results to console and results.csv.
 */
public class ArraySorting {

    // ─────────────────────────────────────────────────────────────────────────
    // 1. INSERTION SORT
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Sorts the given array in-place using Insertion Sort.
     * Best case: O(n) | Average/Worst: O(n^2)
     */
    public static void insertionSort(int[] arr) {
        int n = arr.length;
        for (int i = 1; i < n; i++) {
            int key = arr[i];
            int j = i - 1;
            // Shift elements larger than key one position to the right
            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2. HEAP SORT
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Sorts the given array in-place using Heap Sort.
     * Time: O(n log n) in all cases.
     */
    public static void heapSort(int[] arr) {
        int n = arr.length;

        // Build max-heap
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(arr, n, i);
        }

        // Extract elements from heap one by one
        for (int i = n - 1; i > 0; i--) {
            // Move current root (max) to end
            int temp = arr[0];
            arr[0] = arr[i];
            arr[i] = temp;

            // Heapify the reduced heap
            heapify(arr, i, 0);
        }
    }

    /**
     * Maintains the max-heap property for subtree rooted at index i,
     * within a heap of size n.
     */
    private static void heapify(int[] arr, int n, int i) {
        int largest = i;
        int left    = 2 * i + 1;
        int right   = 2 * i + 2;

        if (left  < n && arr[left]  > arr[largest]) largest = left;
        if (right < n && arr[right] > arr[largest]) largest = right;

        if (largest != i) {
            int temp = arr[i];
            arr[i]       = arr[largest];
            arr[largest] = temp;
            heapify(arr, n, largest);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3. MERGE SORT
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Sorts the given array using Merge Sort (divide and conquer).
     * Time: O(n log n) | Space: O(n)
     */
    public static void mergeSort(int[] arr) {
        if (arr.length <= 1) return;
        mergeSortHelper(arr, 0, arr.length - 1);
    }

    private static void mergeSortHelper(int[] arr, int left, int right) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSortHelper(arr, left, mid);
            mergeSortHelper(arr, mid + 1, right);
            merge(arr, left, mid, right);
        }
    }

    /**
     * Merges two sorted sub-arrays: arr[left..mid] and arr[mid+1..right].
     */
    private static void merge(int[] arr, int left, int mid, int right) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        int[] L = new int[n1];
        int[] R = new int[n2];

        System.arraycopy(arr, left,     L, 0, n1);
        System.arraycopy(arr, mid + 1,  R, 0, n2);

        int i = 0, j = 0, k = left;
        while (i < n1 && j < n2) {
            if (L[i] <= R[j]) arr[k++] = L[i++];
            else               arr[k++] = R[j++];
        }
        while (i < n1) arr[k++] = L[i++];
        while (j < n2) arr[k++] = R[j++];
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 4. QUICK SORT — no cutoff
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Sorts the given array using Quick Sort with no cutoff.
     * Average: O(n log n) | Worst: O(n^2)
     */
    public static void quickSort(int[] arr) {
        quickSortHelper(arr, 0, arr.length - 1);
    }

    private static void quickSortHelper(int[] arr, int low, int high) {
        if (low < high) {
            int pivotIdx = partition(arr, low, high);
            quickSortHelper(arr, low, pivotIdx - 1);
            quickSortHelper(arr, pivotIdx + 1, high);
        }
    }

    /**
     * Partitions arr[low..high] around a median-of-three pivot.
     * Returns the final position of the pivot.
     */
    private static int partition(int[] arr, int low, int high) {
        // Median-of-three pivot selection
        int mid = low + (high - low) / 2;
        if (arr[low] > arr[mid]) swap(arr, low, mid);
        if (arr[low] > arr[high]) swap(arr, low, high);
        if (arr[mid] > arr[high]) swap(arr, mid, high);
        // arr[mid] is now the median; place pivot at high-1
        swap(arr, mid, high);
        int pivot = arr[high];

        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j] <= pivot) {
                i++;
                swap(arr, i, j);
            }
        }
        swap(arr, i + 1, high);
        return i + 1;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 5. QUICK SORT — with cutoff (delegates to Insertion Sort for small n)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Sorts the given array using Quick Sort with the specified cutoff.
     * Sub-arrays smaller than 'cutoff' are sorted using Insertion Sort.
     */
    public static void quickSortWithCutoff(int[] arr, int cutoff) {
        quickSortCutoffHelper(arr, 0, arr.length - 1, cutoff);
    }

    private static void quickSortCutoffHelper(int[] arr, int low, int high, int cutoff) {
        if (high - low + 1 <= cutoff) {
            // Use Insertion Sort for small sub-arrays
            insertionSortRange(arr, low, high);
        } else {
            int pivotIdx = partition(arr, low, high);
            quickSortCutoffHelper(arr, low, pivotIdx - 1, cutoff);
            quickSortCutoffHelper(arr, pivotIdx + 1, high, cutoff);
        }
    }

    /**
     * Insertion Sort on a sub-range arr[low..high] (inclusive).
     */
    private static void insertionSortRange(int[] arr, int low, int high) {
        for (int i = low + 1; i <= high; i++) {
            int key = arr[i];
            int j   = i - 1;
            while (j >= low && arr[j] > key) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UTILITY
    // ─────────────────────────────────────────────────────────────────────────

    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i]   = arr[j];
        arr[j]   = temp;
    }

    /**
     * Returns a deep copy of the given array so each algorithm
     * sorts an identical, unmodified input.
     */
    private static int[] copyArray(int[] original) {
        int[] copy = new int[original.length];
        System.arraycopy(original, 0, copy, 0, original.length);
        return copy;
    }

    /**
     * Generates an array of 'size' random integers in [0, range).
     */
    private static int[] generateRandomArray(int size, int range, Random rng) {
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) {
            arr[i] = rng.nextInt(range);
        }
        return arr;
    }

    /**
     * Measures used heap memory before and after sorting.
     * Returns memory delta in bytes.
     */
    private static long measureMemory(Runnable sortTask) {
        Runtime rt = Runtime.getRuntime();
        rt.gc();
        long before = rt.totalMemory() - rt.freeMemory();
        sortTask.run();
        long after = rt.totalMemory() - rt.freeMemory();
        return Math.max(0, after - before);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // MAIN — benchmark driver
    // ─────────────────────────────────────────────────────────────────────────

    public static void main(String[] args) {

        // Array sizes to test
        int[] sizes = {50, 500, 1000, 2000, 5000, 10000};

        // Number of trials per (algorithm, size) pair (averaged for smoother data)
        int TRIALS = 5;

        // Value range for random integers
        int RANGE = 100_000;

        // Algorithm names for display
        String[] algNames = {
            "InsertionSort",
            "HeapSort",
            "MergeSort",
            "QuickSort_NoCutoff",
            "QuickSort_Cutoff10",
            "QuickSort_Cutoff50",
            "QuickSort_Cutoff200"
        };

        Random rng = new Random(42); // fixed seed for reproducibility

        // Header
        System.out.println("=".repeat(90));
        System.out.printf("%-25s %10s %15s %20s%n",
                          "Algorithm", "Size", "Time (ms)", "Memory (bytes)");
        System.out.println("=".repeat(90));

        // CSV output
        try (PrintWriter csv = new PrintWriter(new FileWriter("results.csv"))) {

            csv.println("Algorithm,ArraySize,Trial,RuntimeNs,RuntimeMs,MemoryBytes");

            for (int size : sizes) {

                // Runtime accumulators per algorithm
                long[] totalNs  = new long[algNames.length];
                long[] totalMem = new long[algNames.length];

                for (int t = 0; t < TRIALS; t++) {

                    // Generate a fresh random array for this trial
                    int[] base = generateRandomArray(size, RANGE, rng);

                    // ── Insertion Sort ────────────────────────────────────────
                    {
                        int[] arr  = copyArray(base);
                        long  mem  = measureMemory(() -> insertionSort(arr));
                        int[] arr2 = copyArray(base);
                        long  t0   = System.nanoTime();
                        insertionSort(arr2);
                        long  ns   = System.nanoTime() - t0;
                        totalNs[0]  += ns;
                        totalMem[0] += mem;
                        csv.printf("InsertionSort,%d,%d,%d,%.4f,%d%n",
                                   size, t + 1, ns, ns / 1e6, mem);
                    }

                    // ── Heap Sort ─────────────────────────────────────────────
                    {
                        int[] arr  = copyArray(base);
                        long  mem  = measureMemory(() -> heapSort(arr));
                        int[] arr2 = copyArray(base);
                        long  t0   = System.nanoTime();
                        heapSort(arr2);
                        long  ns   = System.nanoTime() - t0;
                        totalNs[1]  += ns;
                        totalMem[1] += mem;
                        csv.printf("HeapSort,%d,%d,%d,%.4f,%d%n",
                                   size, t + 1, ns, ns / 1e6, mem);
                    }

                    // ── Merge Sort ────────────────────────────────────────────
                    {
                        int[] arr  = copyArray(base);
                        long  mem  = measureMemory(() -> mergeSort(arr));
                        int[] arr2 = copyArray(base);
                        long  t0   = System.nanoTime();
                        mergeSort(arr2);
                        long  ns   = System.nanoTime() - t0;
                        totalNs[2]  += ns;
                        totalMem[2] += mem;
                        csv.printf("MergeSort,%d,%d,%d,%.4f,%d%n",
                                   size, t + 1, ns, ns / 1e6, mem);
                    }

                    // ── Quick Sort (no cutoff) ────────────────────────────────
                    {
                        int[] arr  = copyArray(base);
                        long  mem  = measureMemory(() -> quickSort(arr));
                        int[] arr2 = copyArray(base);
                        long  t0   = System.nanoTime();
                        quickSort(arr2);
                        long  ns   = System.nanoTime() - t0;
                        totalNs[3]  += ns;
                        totalMem[3] += mem;
                        csv.printf("QuickSort_NoCutoff,%d,%d,%d,%.4f,%d%n",
                                   size, t + 1, ns, ns / 1e6, mem);
                    }

                    // ── Quick Sort cutoff = 10 ────────────────────────────────
                    {
                        int[] arr  = copyArray(base);
                        long  mem  = measureMemory(() -> quickSortWithCutoff(arr, 10));
                        int[] arr2 = copyArray(base);
                        long  t0   = System.nanoTime();
                        quickSortWithCutoff(arr2, 10);
                        long  ns   = System.nanoTime() - t0;
                        totalNs[4]  += ns;
                        totalMem[4] += mem;
                        csv.printf("QuickSort_Cutoff10,%d,%d,%d,%.4f,%d%n",
                                   size, t + 1, ns, ns / 1e6, mem);
                    }

                    // ── Quick Sort cutoff = 50 ────────────────────────────────
                    {
                        int[] arr  = copyArray(base);
                        long  mem  = measureMemory(() -> quickSortWithCutoff(arr, 50));
                        int[] arr2 = copyArray(base);
                        long  t0   = System.nanoTime();
                        quickSortWithCutoff(arr2, 50);
                        long  ns   = System.nanoTime() - t0;
                        totalNs[5]  += ns;
                        totalMem[5] += mem;
                        csv.printf("QuickSort_Cutoff50,%d,%d,%d,%.4f,%d%n",
                                   size, t + 1, ns, ns / 1e6, mem);
                    }

                    // ── Quick Sort cutoff = 200 ───────────────────────────────
                    {
                        int[] arr  = copyArray(base);
                        long  mem  = measureMemory(() -> quickSortWithCutoff(arr, 200));
                        int[] arr2 = copyArray(base);
                        long  t0   = System.nanoTime();
                        quickSortWithCutoff(arr2, 200);
                        long  ns   = System.nanoTime() - t0;
                        totalNs[6]  += ns;
                        totalMem[6] += mem;
                        csv.printf("QuickSort_Cutoff200,%d,%d,%d,%.4f,%d%n",
                                   size, t + 1, ns, ns / 1e6, mem);
                    }
                }

                // Print averages to console
                for (int a = 0; a < algNames.length; a++) {
                    double avgMs  = (totalNs[a] / (double) TRIALS) / 1e6;
                    long   avgMem = totalMem[a] / TRIALS;
                    System.out.printf("%-25s %10d %15.4f %20d%n",
                                      algNames[a], size, avgMs, avgMem);
                }
                System.out.println("-".repeat(90));
            }

        } catch (IOException e) {
            System.err.println("ERROR: Could not write results.csv — " + e.getMessage());
        }

        System.out.println("\nDone. Results saved to results.csv");
    }
}

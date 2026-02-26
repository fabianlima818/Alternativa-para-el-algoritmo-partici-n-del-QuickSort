import java.util.Arrays;
import java.util.Random;

/**
 * Comparación:
 * 1) QuickSort clásico (Lomuto, pivote al final) - versión iterativa.
 * 2) QuickSort con pivote en la posición media (partición Hoare) - versión iterativa.
 *
 * Ejecución:
 *   javac QuickSortPivoteMedioVsClasico.java
 *   java QuickSortPivoteMedioVsClasico
 *
 * Salida (CSV):
 *   size,scenario,alg,avg_ms
 */
public class QuickSortPivoteMedioVsClasico {

    // =========================
    // 1) QuickSort CLÁSICO (Lomuto, pivote al final) - Iterativo
    // =========================
    public static void quickSortClasico(int[] a) {
        if (a == null || a.length < 2) return;

        int[] stackLow = new int[a.length];
        int[] stackHigh = new int[a.length];
        int top = -1;

        top++;
        stackLow[top] = 0;
        stackHigh[top] = a.length - 1;

        while (top >= 0) {
            int low = stackLow[top];
            int high = stackHigh[top];
            top--;

            while (low < high) {
                int p = particionLomuto(a, low, high);

                int leftLow = low, leftHigh = p - 1;
                int rightLow = p + 1, rightHigh = high;

                int leftSize = leftHigh - leftLow;
                int rightSize = rightHigh - rightLow;

                // procesar primero partición pequeña, apilar la grande
                if (leftSize < rightSize) {
                    if (rightLow < rightHigh) {
                        top++;
                        stackLow[top] = rightLow;
                        stackHigh[top] = rightHigh;
                    }
                    high = leftHigh;
                } else {
                    if (leftLow < leftHigh) {
                        top++;
                        stackLow[top] = leftLow;
                        stackHigh[top] = leftHigh;
                    }
                    low = rightLow;
                }
            }
        }
    }

    private static int particionLomuto(int[] a, int low, int high) {
        int pivote = a[high];
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (a[j] <= pivote) {
                i++;
                int tmp = a[i];
                a[i] = a[j];
                a[j] = tmp;
            }
        }

        int tmp = a[i + 1];
        a[i + 1] = a[high];
        a[high] = tmp;

        return i + 1;
    }

    // =========================
    // 2) QuickSort PIVOTE MEDIO (Hoare, pivote en el centro) - Iterativo
    // =========================
    public static void quickSortPivoteMedio(int[] a) {
        if (a == null || a.length < 2) return;

        int[] stackLow = new int[a.length];
        int[] stackHigh = new int[a.length];
        int top = -1;

        top++;
        stackLow[top] = 0;
        stackHigh[top] = a.length - 1;

        while (top >= 0) {
            int low = stackLow[top];
            int high = stackHigh[top];
            top--;

            while (low < high) {
                int p = particionHoarePivoteMedio(a, low, high);
                // Hoare devuelve un índice p tal que:
                // [low..p] <= pivote y [p+1..high] >= pivote

                int leftLow = low, leftHigh = p;
                int rightLow = p + 1, rightHigh = high;

                int leftSize = leftHigh - leftLow;
                int rightSize = rightHigh - rightLow;

                // procesar primero partición pequeña, apilar la grande
                if (leftSize < rightSize) {
                    if (rightLow < rightHigh) {
                        top++;
                        stackLow[top] = rightLow;
                        stackHigh[top] = rightHigh;
                    }
                    high = leftHigh;
                } else {
                    if (leftLow < leftHigh) {
                        top++;
                        stackLow[top] = leftLow;
                        stackHigh[top] = leftHigh;
                    }
                    low = rightLow;
                }
            }
        }
    }

    // Partición Hoare con pivote tomado del centro
    private static int particionHoarePivoteMedio(int[] a, int low, int high) {
        int pivote = a[(low + high) / 2];
        int i = low - 1;
        int j = high + 1;

        while (true) {
            do { i++; } while (a[i] < pivote);
            do { j--; } while (a[j] > pivote);

            if (i >= j) return j;

            int tmp = a[i];
            a[i] = a[j];
            a[j] = tmp;
        }
    }

    // =========================
    // Generadores de arreglos
    // =========================
    public static int[] generarAleatorio(int n, long seed) {
        Random r = new Random(seed);
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = r.nextInt(n * 10 + 1);
        return a;
    }

    public static int[] generarCreciente(int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i;
        return a;
    }

    public static int[] generarDecreciente(int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = (n - 1) - i;
        return a;
    }

    // =========================
    // Benchmark
    // =========================
    public static double medirPromedioMs(int[] base, int repeticiones, String alg) {
        long totalNs = 0;

        for (int k = 0; k < repeticiones; k++) {
            int[] copia = Arrays.copyOf(base, base.length);
            long t0 = System.nanoTime();

            if ("clasico".equals(alg)) {
                quickSortClasico(copia);
            } else {
                quickSortPivoteMedio(copia);
            }

            long t1 = System.nanoTime();
            totalNs += (t1 - t0);
        }

        return (totalNs / 1_000_000.0) / repeticiones; // ms
    }

    public static void main(String[] args) {
        // Mismos escenarios que el original
        int[] sizes = new int[] {1000, 2000, 4000, 8000, 12000, 16000};
        int reps = 10;

        System.out.println("size,scenario,alg,avg_ms");

        long seedBase = 2026L;

        for (int n : sizes) {
            // ========= Aleatorio =========
            int[] rand = generarAleatorio(n, seedBase + n);
            double msC1 = medirPromedioMs(rand, reps, "clasico");
            double msM1 = medirPromedioMs(rand, reps, "medio");
            System.out.printf("%d,aleatorio,clasico,%.6f%n", n, msC1);
            System.out.printf("%d,aleatorio,pivote_medio,%.6f%n", n, msM1);

            // ========= Creciente =========
            int[] asc = generarCreciente(n);
            double msC2 = medirPromedioMs(asc, reps, "clasico");
            double msM2 = medirPromedioMs(asc, reps, "medio");
            System.out.printf("%d,creciente,clasico,%.6f%n", n, msC2);
            System.out.printf("%d,creciente,pivote_medio,%.6f%n", n, msM2);

            // ========= Decreciente =========
            int[] desc = generarDecreciente(n);
            double msC3 = medirPromedioMs(desc, reps, "clasico");
            double msM3 = medirPromedioMs(desc, reps, "medio");
            System.out.printf("%d,decreciente,clasico,%.6f%n", n, msC3);
            System.out.printf("%d,decreciente,pivote_medio,%.6f%n", n, msM3);
        }
    }
}

package src;

import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.style.Styler;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.BitmapEncoder.BitmapFormat;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Main {
    static int[] SIZES = { 500, 1000, 2000, 4000, 8000, 16000, 32000, 64000, 128000, 250000 };
    static String[] SORT_ALGORITHMS = { "Quick Sort", "Insertion Sort", "Merge Sort", "Shell Sort", "Radix Sort" };

    public static void main(String[] args) {
        String csvFile = "all_stocks_5yr.csv";
        int[] allData = null;

        try {
            allData = parseCSV(csvFile);
        } catch (Exception e) {
            System.err.println("Error reading file.");
            e.printStackTrace();
            return;
        }

        double[][] randomTimes = new double[5][10];
        double[][] sortedTimes = new double[5][10];
        double[][] reverseTimes = new double[5][10];

        for (int i = 0; i < SIZES.length; i++) {
            int n = SIZES[i];
            if (n > allData.length) {
                n = allData.length;
                SIZES[i] = n;
            }

            int[] randomData = Arrays.copyOf(allData, n);

            int[] sortedData = runExperimentReturnSorted(randomData, randomTimes, i, "Random");

            runExperiment(sortedData, sortedTimes, i, "Sorted");

            int[] reversedData = reverseArray(sortedData);
            runExperiment(reversedData, reverseTimes, i, "Reversed");
        }

        printTable("Random Input Data Timing Results in ms", randomTimes);
        printTable("Sorted Input Data Timing Results in ms", sortedTimes);
        printTable("Reversely Sorted Input Data Timing Results in ms", reverseTimes);

        try {
            plotAndSaveChart("Random Data Performance", "Random_Data_Plot", randomTimes);
            plotAndSaveChart("Sorted Data Performance", "Sorted_Data_Plot", sortedTimes);
            plotAndSaveChart("Reversely Sorted Data Performance", "Reversely_Sorted_Data_Plot", reverseTimes);

            double[][] customTimes = new double[2][10];
            customTimes[0] = randomTimes[1];
            customTimes[1] = randomTimes[3];
            plotAndSaveCustomChart("Insertion vs Shell Sort (Random Data)", "Insertion_vs_Shell_Plot", customTimes, new String[] { "Insertion Sort", "Shell Sort" });
        } catch (Exception e) {
            System.err.println("Error while plotting charts.");
            e.printStackTrace();
        }
    }

    private static int[] parseCSV(String fileName) throws IOException {
        List<Integer> volumeList = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(fileName));
        String line;
        boolean isHeader = true;
        
        while ((line = br.readLine()) != null) {
            if (isHeader) {
                isHeader = false;
                continue;
            }
            String[] values = line.split(",");
            if (values.length >= 6) {
                try {
                    int volume = Integer.parseInt(values[5]);
                    volumeList.add(volume);
                } catch (NumberFormatException e) {
                }
            }
            if (volumeList.size() >= 250000) {
                break;
            }
        }
        br.close();
        
        int[] result = new int[volumeList.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = volumeList.get(i);
        }
        return result;
    }

    private static int[] runExperimentReturnSorted(int[] inputData, double[][] times, int sizeIndex, String dataName) {
        int[] sortedData = null;
        for (int algIndex = 0; algIndex < 5; algIndex++) {
            double avgTime = 0;
            for (int r = 0; r < 10; r++) {
                int[] arrCopy = Arrays.copyOf(inputData, inputData.length);
                long startTime = System.nanoTime();
                dispatchSort(algIndex, arrCopy);
                long endTime = System.nanoTime();
                avgTime += (endTime - startTime) / 1000000.0;
                
                if (r == 0 && algIndex == 2) {
                    sortedData = Arrays.copyOf(arrCopy, arrCopy.length);
                }
            }
            times[algIndex][sizeIndex] = avgTime / 10.0;
        }
        
        if (sortedData != null) {
            return sortedData;
        } else {
            return inputData;
        }
    }

    private static void runExperiment(int[] inputData, double[][] times, int sizeIndex, String dataName) {
        for (int algIndex = 0; algIndex < 5; algIndex++) {
            double avgTime = 0;
            for (int r = 0; r < 10; r++) {
                int[] arrCopy = Arrays.copyOf(inputData, inputData.length);
                long startTime = System.nanoTime();
                dispatchSort(algIndex, arrCopy);
                long endTime = System.nanoTime();
                avgTime += (endTime - startTime) / 1000000.0;
            }
            times[algIndex][sizeIndex] = avgTime / 10.0;
        }
    }

    private static void dispatchSort(int index, int[] arr) {
        switch (index) {
            case 0:
                Quick_sort.quickSort(arr, 0, arr.length - 1);
                break;
            case 1:
                Insertion_sort.insertionSort(arr);
                break;
            case 2:
                Merge_sort.mergeSort(arr, 0, arr.length - 1);
                break;
            case 3:
                Shell_sort.shellSort(arr);
                break;
            case 4:
                int max = arr[0];
                for (int num : arr) {
                    if (num > max) {
                        max = num;
                    }
                }
                Radix_sort.radixSort(arr, max);
                break;
        }
    }

    private static int[] reverseArray(int[] arr) {
        int[] rev = new int[arr.length];
        for (int i = 0; i < arr.length; i++) {
            rev[i] = arr[arr.length - 1 - i];
        }
        return rev;
    }

    private static void printTable(String title, double[][] times) {
        System.out.println("\n--- " + title + " ---");
        System.out.print(String.format("%-15s", "Algorithm"));
        for (int s : SIZES) {
            System.out.print(String.format("%-10s", s));
        }
        System.out.println();
        for (int algIndex = 0; algIndex < SORT_ALGORITHMS.length; algIndex++) {
            System.out.print(String.format("%-15s", SORT_ALGORITHMS[algIndex]));
            for (int i = 0; i < SIZES.length; i++) {
                System.out.print(String.format("%-10.2f", times[algIndex][i]));
            }
            System.out.println();
        }
    }

    private static void plotAndSaveChart(String title, String fileName, double[][] times) throws IOException {
        XYChart chart = new XYChartBuilder().width(800).height(600).title(title)
                .xAxisTitle("Input Size").yAxisTitle("Time in ms").build();

        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNW);

        double[] xData = new double[SIZES.length];
        for (int i = 0; i < SIZES.length; i++) {
            xData[i] = SIZES[i];
        }

        for (int i = 0; i < SORT_ALGORITHMS.length; i++) {
            chart.addSeries(SORT_ALGORITHMS[i], xData, times[i]);
        }

        BitmapEncoder.saveBitmap(chart, "./" + fileName, BitmapFormat.PNG);
    }

    private static void plotAndSaveCustomChart(String title, String fileName, double[][] times,
            String[] customAlgorithms) throws IOException {
        XYChart chart = new XYChartBuilder().width(800).height(600).title(title)
                .xAxisTitle("Input Size").yAxisTitle("Time in ms").build();
        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNW);
        double[] xData = new double[SIZES.length];
        for (int i = 0; i < SIZES.length; i++) {
            xData[i] = SIZES[i];
        }
        for (int i = 0; i < customAlgorithms.length; i++) {
            chart.addSeries(customAlgorithms[i], xData, times[i]);
        }
        BitmapEncoder.saveBitmap(chart, "./" + fileName, BitmapFormat.PNG);
    }
}

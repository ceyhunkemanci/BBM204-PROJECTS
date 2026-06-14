package src;

public class Merge_sort {
    static void mergeSort(int[] arr, int l, int r) {
        int n = arr.length;
        int[] temp = new int[n];
        int currentSize = 1;
        while (currentSize < n) {
            int leftStart = 0;
            while (leftStart < n - 1) {
                int mid = Math.min(leftStart + currentSize - 1, n - 1);
                int rightEnd = Math.min(leftStart + 2 * currentSize - 1, n - 1);
                merge(arr, temp, leftStart, mid, rightEnd);
                leftStart += 2 * currentSize;
            }
            currentSize *= 2;
        }
    }

    static void merge(int[] arr, int[] temp, int l, int m, int r) {
        int i = l;
        int j = m + 1;
        int k = l;
        while (i <= m && j <= r) {
            if (arr[i] <= arr[j]) {
                temp[k] = arr[i];
                i++;
            } else {
                temp[k] = arr[j];
                j++;
            }
            k++;
        }
        while (i <= m) {
            temp[k] = arr[i];
            i++;
            k++;
        }
        while (j <= r) {
            temp[k] = arr[j];
            j++;
            k++;
        }
        for (i = l; i <= r; i++) {
            arr[i] = temp[i];
        }
    }
}

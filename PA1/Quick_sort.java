package src;

public class Quick_sort {
    

    static void quickSort(int[] arr, int low, int high) {
        int pivot;
        int stackSize = high - low + 1;
        int[] stack = new int[stackSize];
        int top = -1;
        top++;
        stack[top] = low;
        top ++;
        stack[top] = high;
        while (top >= 0) {
            high = stack[top];
            top --;
            low = stack[top];
            top --;
            pivot = partition(arr, low, high);
            if (pivot - 1 > low) {
                top ++;
                stack[top] = low;
                top ++;
                stack[top] = pivot - 1;
            }
            if (pivot + 1 < high) {
                top ++;
                stack[top] = pivot + 1;
                top ++;
                stack[top] = high;
            }
        }    

    }

    static int partition(int[] arr, int low, int high) {
        int pivot = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j] < pivot) {
                i++;
                swap(arr, i, j);

            }
        }
        swap(arr, i + 1, high);
        return i + 1;    
    }

    static int swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
        return 0;
    }

}

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PowerGrid {

    public static boolean isConnected(Graph graphObj) {
        if (graphObj == null || graphObj.V() <= 1) {
            return true;
        }
        boolean[] isVisited = new boolean[graphObj.V()];
        int[] dfsStack = new int[graphObj.V()];
        int ptr = 0;
        dfsStack[ptr++] = 0;
        isVisited[0] = true;
        int visitedCount = 1;
        while (ptr > 0) {
            int current = dfsStack[--ptr];
            for (Edge edgeObj : graphObj.adj(current)) {
                int neighbor = edgeObj.other(current);
                if (!isVisited[neighbor]) {
                    isVisited[neighbor] = true;
                    dfsStack[ptr++] = neighbor;
                    visitedCount++;
                }
            }
        }
        return visitedCount == graphObj.V();
    }

    public static List<Edge> kruskalMST(Graph graphObj) {
        List<Edge> minTree = new ArrayList<>();
        if (graphObj == null || graphObj.V() == 0) {
            return minTree;
        }

        List<Edge> allEdges = new ArrayList<>();
        int i = 0;
        while (i < graphObj.V()) {
            for (Edge edgeObj : graphObj.adj(i)) {
                if (edgeObj.other(i) > i) {
                    allEdges.add(edgeObj);
                }
            }
            i++;
        }

        Collections.sort(allEdges);

        int[] rootArr = new int[graphObj.V()];
        int[] heightArr = new int[graphObj.V()];
        int k = 0;
        while (k < graphObj.V()) {
            rootArr[k] = k;
            heightArr[k] = 0;
            k++;
        }

        for (Edge edgeObj : allEdges) {
            int node1 = edgeObj.either();
            int node2 = edgeObj.other(node1);

            int p1 = node1;
            while (p1 != rootArr[p1]) {
                rootArr[p1] = rootArr[rootArr[p1]];
                p1 = rootArr[p1];
            }

            int p2 = node2;
            while (p2 != rootArr[p2]) {
                rootArr[p2] = rootArr[rootArr[p2]];
                p2 = rootArr[p2];
            }

            if (p1 != p2) {
                minTree.add(edgeObj);
                if (heightArr[p1] < heightArr[p2]) {
                    rootArr[p1] = p2;
                } else if (heightArr[p1] > heightArr[p2]) {
                    rootArr[p2] = p1;
                } else {
                    rootArr[p2] = p1;
                    heightArr[p1]++;
                }
            }
        }

        return minTree;
    }
}

import java.util.List;

public class BioLeakContainment {

    public static List<Integer> dfsReachable(Digraph networkGraph, int startNode, String[] nodeLabels) {
        System.out.println("=== Part D, Task 1 " + nodeLabels[startNode] + "(" + startNode + ") ===");
        
        boolean[] seen = new boolean[networkGraph.V()];
        List<Integer> reachedNodes = new java.util.ArrayList<>();
        int[] dfsStack = new int[networkGraph.V()];
        int stackPtr = 0;
        
        dfsStack[stackPtr++] = startNode;
        seen[startNode] = true;
        
        while (stackPtr > 0) {
            int current = dfsStack[--stackPtr];
            reachedNodes.add(current);
            
            List<Integer> adjNodes = new java.util.ArrayList<>();
            for (int neighbor : networkGraph.adj(current)) {
                adjNodes.add(neighbor);
            }
            int idx = adjNodes.size() - 1;
            while (idx >= 0) {
                int nxt = adjNodes.get(idx);
                if (!seen[nxt]) {
                    seen[nxt] = true;
                    dfsStack[stackPtr++] = nxt;
                }
                idx--;
            }
        }
        
        System.out.println("Stations at risk (" + reachedNodes.size() + "):");
        for (int val : reachedNodes) {
            System.out.println("  " + nodeLabels[val] + "(" + val + ")");
        }
        System.out.println();
        return reachedNodes;
    }

    public static List<List<Integer>> bfsLayers(Digraph networkGraph, int startNode, String[] nodeLabels) {
        System.out.println("=== Part D, Task 2 " + nodeLabels[startNode] + "(" + startNode + ") ===");
        System.out.println("Evacuation priority layers:");
        
        boolean[] seen = new boolean[networkGraph.V()];
        List<List<Integer>> priorityLayers = new java.util.ArrayList<>();
        
        java.util.Queue<Integer> bfsQueue = new java.util.LinkedList<>();
        bfsQueue.add(startNode);
        seen[startNode] = true;
        
        int lvlIndex = 0;
        while (!bfsQueue.isEmpty()) {
            int qSize = bfsQueue.size();
            List<Integer> layerList = new java.util.ArrayList<>();
            int idx = 0;
            while (idx < qSize) {
                int curr = bfsQueue.poll();
                layerList.add(curr);
                
                for (int nxt : networkGraph.adj(curr)) {
                    if (!seen[nxt]) {
                        seen[nxt] = true;
                        bfsQueue.add(nxt);
                    }
                }
                idx++;
            }
            java.util.Collections.sort(layerList);
            priorityLayers.add(layerList);
            
            System.out.print("  Layer " + lvlIndex + " ");
            if (lvlIndex == 0) {
                System.out.print("(source)     : ");
            } else {
                System.out.print("(priority " + lvlIndex + "): ");
            }
            
            int j = 0;
            while (j < layerList.size()) {
                int element = layerList.get(j);
                System.out.print(nodeLabels[element] + "(" + element + ")");
                if (j < layerList.size() - 1) {
                    System.out.print(", ");
                }
                j++;
            }
            System.out.println();
            lvlIndex++;
        }
        
        return priorityLayers;
    }
}

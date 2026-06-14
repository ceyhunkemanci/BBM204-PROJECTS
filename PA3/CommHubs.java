public class CommHubs {

    public static void findHighInteractionZones(Digraph graphObj, String[] nameList) {
        System.out.println("=== Part C: Secure Communication Hubs ===");

        int numVertices = graphObj.V();
        Digraph revGraph = graphObj.reverse();

        int[][] revAdjacency = new int[numVertices][];
        int idx = 0;
        while (idx < numVertices) {
            java.util.List<Integer> tempList = new java.util.ArrayList<>();
            for (int neighbor : revGraph.adj(idx)) {
                tempList.add(neighbor);
            }
            revAdjacency[idx] = new int[tempList.size()];
            int jdx = 0;
            while (jdx < tempList.size()) {
                revAdjacency[idx][jdx] = tempList.get(jdx);
                jdx++;
            }
            idx++;
        }

        boolean[] seen = new boolean[numVertices];
        java.util.List<Integer> reversePostOrder = new java.util.ArrayList<>();
        int[] eIndex = new int[numVertices];
        int[] dfsStack = new int[numVertices];
        int ptr = 0;

        int kdx = 0;
        while (kdx < numVertices) {
            if (!seen[kdx]) {
                dfsStack[ptr++] = kdx;
                seen[kdx] = true;
                while (ptr > 0) {
                    int current = dfsStack[ptr - 1];
                    boolean neighborFound = false;
                    while (eIndex[current] < revAdjacency[current].length) {
                        int nxt = revAdjacency[current][eIndex[current]++];
                        if (!seen[nxt]) {
                            seen[nxt] = true;
                            dfsStack[ptr++] = nxt;
                            neighborFound = true;
                            break;
                        }
                    }
                    if (!neighborFound) {
                        ptr--;
                        reversePostOrder.add(current);
                    }
                }
            }
            kdx++;
        }

        seen = new boolean[numVertices];
        java.util.List<java.util.List<Integer>> stronglyConnectedComps = new java.util.ArrayList<>();

        int mdx = reversePostOrder.size() - 1;
        while (mdx >= 0) {
            int beginNode = reversePostOrder.get(mdx);
            if (!seen[beginNode]) {
                java.util.List<Integer> currentComponent = new java.util.ArrayList<>();
                ptr = 0;
                dfsStack[ptr++] = beginNode;
                seen[beginNode] = true;

                while (ptr > 0) {
                    int currNode = dfsStack[--ptr];
                    currentComponent.add(currNode);
                    for (int neighbor : graphObj.adj(currNode)) {
                        if (!seen[neighbor]) {
                            seen[neighbor] = true;
                            dfsStack[ptr++] = neighbor;
                        }
                    }
                }
                stronglyConnectedComps.add(currentComponent);
            }
            mdx--;
        }

        System.out.println("Total SCCs found: " + stronglyConnectedComps.size());
        int highIntZonesCount = 0;

        int ndx = 0;
        while (ndx < stronglyConnectedComps.size()) {
            java.util.List<Integer> compList = stronglyConnectedComps.get(ndx);
            java.util.Collections.sort(compList);
            boolean checkHigh = compList.size() > 1;
            if (checkHigh) {
                highIntZonesCount++;
            }

            System.out.print("  SCC-" + ndx + (checkHigh ? " [HIGH-INTERACTION ZONE]: {" : ": {"));
            int pdx = 0;
            while (pdx < compList.size()) {
                System.out.print(nameList[compList.get(pdx)]);
                if (pdx < compList.size() - 1) {
                    System.out.print(", ");
                }
                pdx++;
            }
            System.out.println("}");
            ndx++;
        }
        System.out.println("High-Interaction Zones: " + highIntZonesCount);
    }
}

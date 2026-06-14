import java.util.List;

public class BootSequence {

    public static java.util.List<Integer> computeBootSequence(Digraph graphObj, String[] nodeNames) {
        System.out.println("=== Part B: Master Boot Sequence ===");

        int vertexCount = graphObj.V();
        boolean[] isVisited = new boolean[vertexCount];
        boolean[] inStack = new boolean[vertexCount];
        java.util.List<Integer> topologicalOrder = new java.util.ArrayList<>();

        boolean[] hasCycle = { false };
        int[] cyclePair = { -1, -1 };

        int nodeIndex = 0;
        while (nodeIndex < vertexCount) {
            if (!isVisited[nodeIndex] && !hasCycle[0]) {
                explore(graphObj, nodeIndex, isVisited, inStack, topologicalOrder, hasCycle, cyclePair);
            }
            nodeIndex++;
        }

        if (hasCycle[0]) {
            System.out.println("  [Cycle detected] Edge " + cyclePair[0] + " \u2192 " + cyclePair[1]
                    + " creates a circular dependency.");
            System.out.println("SYSTEM INFEASIBLE: Circular reference (deadlock) detected!");
            return new java.util.ArrayList<>();
        }

        java.util.List<Integer> finalSequence = new java.util.ArrayList<>();
        int i = topologicalOrder.size() - 1;
        while (i >= 0) {
            finalSequence.add(topologicalOrder.get(i));
            i--;
        }

        if (nodeNames != null) {
            System.out.println("Valid boot sequence found:");
            int stepIndex = 0;
            while (stepIndex < finalSequence.size()) {
                int currNode = finalSequence.get(stepIndex);
                System.out.println("  Step  " + (stepIndex + 1) + ": " + nodeNames[currNode] + " (id=" + currNode + ")");
                stepIndex++;
            }
        }

        return finalSequence;
    }

    private static void explore(Digraph g, int curr, boolean[] vis, boolean[] stck, java.util.List<Integer> orderList,
            boolean[] cycFlag, int[] cycEdges) {
        vis[curr] = true;
        stck[curr] = true;

        for (int neighbor : g.adj(curr)) {
            if (cycFlag[0]) {
                return;
            }
            if (!vis[neighbor]) {
                explore(g, neighbor, vis, stck, orderList, cycFlag, cycEdges);
            } else if (stck[neighbor]) {
                cycFlag[0] = true;
                cycEdges[0] = curr;
                cycEdges[1] = neighbor;
                return;
            }
        }
        stck[curr] = false;
        orderList.add(curr);
    }
}

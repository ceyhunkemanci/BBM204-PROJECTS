import java.util.*;

public class LaunchPlan {

    String name;
    List<Operation> ops;

    public LaunchPlan(String n, List<Operation> o) {
        name = n;
        ops = o;
    }

    /**
     * Computes the earliest possible start times for all operations.
     * You should consider dependency constraints between operations.
     */
    public int[] earliest() {
        // TODO: Implement topological sorting + scheduling

        int maxCode = 0;
        for (Operation op : ops) {
            if (op.code > maxCode)
                maxCode = op.code;
        }

        int[] startTime = new int[maxCode + 1];
        Map<Integer, Integer> indegree = new HashMap<>();
        Map<Integer, List<Integer>> adj = new HashMap<>();

        for (Operation op : ops) {
            indegree.put(op.code, op.prereq.size());
            adj.putIfAbsent(op.code, new ArrayList<>());
            for (int p : op.prereq) {
                adj.putIfAbsent(p, new ArrayList<>());
                adj.get(p).add(op.code);
            }
        }

        Queue<Integer> q = new LinkedList<>();
        for (Integer id : indegree.keySet()) {
            if (indegree.get(id) == 0) {
                q.add(id);
            }
        }

        List<Integer> topo = new ArrayList<>();
        while (!q.isEmpty()) {
            int current = q.poll();
            topo.add(current);

            Operation currOp = null;
            for (Operation o : ops) {
                if (o.code == current) {
                    currOp = o;
                    break;
                }
            }

            for (int next : adj.getOrDefault(current, new ArrayList<>())) {
                startTime[next] = Math.max(startTime[next], startTime[current] + currOp.time);
                indegree.put(next, indegree.get(next) - 1);
                if (indegree.get(next) == 0) {
                    q.add(next);
                }
            }
        }

        if (topo.size() != ops.size()) {
            throw new RuntimeException("Cycle detected!");
        }

        return startTime;
    }
    /**
     * Computes total time required to complete all operations.
     */
    public int total(int[] schedule) {
        // TODO: Compute maximum finish time
        int max = 0;
        for (Operation op : ops) {
            int finishTime = schedule[op.code] + op.time;
            if (finishTime > max) {
                max = finishTime;
            }
        }
        return max;
    }
    /**
     * Helper function to print separator line
     */
    public static void printLine(int n) {
        for (int i = 0; i < n; i++)
            System.out.print("-");
        System.out.println();
    }
    /**
     * Prints the launch plan timeline in required format.
     */
    public void print() {
        int[] schedule = earliest();
        int width = 65;

        printLine(width);
        System.out.println("Launch Plan: " + name);
        printLine(width);

        // Header
        System.out.printf("%-8s%-35s%-8s%-8s\n", "Code", "Operation", "Begin", "Finish");
        printLine(width);

        // TODO:
        // Print each operation with:
        // code, label, start time, finish time

        for (Operation op : ops) {
            System.out.printf("%-8d%-35s%-8d%-8d\n", op.code, op.label, schedule[op.code], schedule[op.code] + op.time);
        }

        printLine(width);

        // TODO:
        // Print total duration in format:
        // Launch-ready in X hour(s).
        
        System.out.printf("Launch-ready in %d hour(s).\n", total(schedule));
        printLine(width);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof LaunchPlan))
            return false;

        LaunchPlan other = (LaunchPlan) o;

        return name.equals(other.name) && ops.equals(other.ops);
    }
}
import java.util.*;

public class SpaceportTransitPlanner {

    Map<Station, Station> prev = new HashMap<>();
    Map<String, Double> cost = new HashMap<>();

    double dist(Station a, Station b) {
        double dx = a.p.x - b.p.x;
        double dy = a.p.y - b.p.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    void addUndirected(Station a, Station b, double speed) {
        // TODO: Add bidirectional walking edge
        double w = dist(a, b) / speed;
        a.edges.add(new Edge(b, w));
        b.edges.add(new Edge(a, w));
    }

    void addDirected(Station a, Station b, double speed) {
        // TODO: Add directed shuttle edge
        double w = dist(a, b) / speed;
        a.edges.add(new Edge(b, w));
    }

    public List<RouteInstruction> solve(SpaceportTransitNetwork net) {
        List<RouteInstruction> route = new ArrayList<>();

        // TODO:
        // 1. Build graph
        List<Station> allStations = new ArrayList<>();
        allStations.add(net.start);
        allStations.add(net.end);
        for (ShuttleCorridor corridor : net.corridors) {
            allStations.addAll(corridor.stations);
        }

        // 2. Add walking edges
        for (int i = 0; i < allStations.size(); i++) {
            for (int j = i + 1; j < allStations.size(); j++) {
                addUndirected(allStations.get(i), allStations.get(j), net.walkSpeed);
            }
        }

        // 3. Add directed shuttle edges
        for (ShuttleCorridor corridor : net.corridors) {
            for (int i = 0; i < corridor.stations.size() - 1; i++) {
                addDirected(corridor.stations.get(i), corridor.stations.get(i + 1), net.shuttleSpeed);
            }
        }

        // 4. Run Dijkstra
        PriorityQueue<Edge> pq = new PriorityQueue<>();
        for (Station s : allStations) {
            cost.put(s.name, Double.MAX_VALUE);
        }
        cost.put(net.start.name, 0.0);
        pq.add(new Edge(net.start, 0.0));

        while (!pq.isEmpty()) {
            Edge cur = pq.poll();
            Station u = cur.to;
            double curCost = cur.w;

            if (curCost > cost.get(u.name))
                continue;

            if (u.name.equals(net.end.name))
                break;

            for (Edge e : u.edges) {
                Station v = e.to;
                double newCost = curCost + e.w;
                if (newCost < cost.get(v.name)) {
                    cost.put(v.name, newCost);
                    prev.put(v, u);
                    pq.add(new Edge(v, newCost));
                }
            }
        }

        // 5. Reconstruct path
        Station curr = net.end;
        if (prev.containsKey(curr) || curr == net.start) {
            List<Station> path = new ArrayList<>();
            while (curr != null) {
                path.add(curr);
                curr = prev.get(curr);
            }
            Collections.reverse(path);

            for (int i = 0; i < path.size() - 1; i++) {
                Station from = path.get(i);
                Station to = path.get(i + 1);
                double stepCost = cost.get(to.name) - cost.get(from.name);

                double walkTime = dist(from, to) / net.walkSpeed;
                boolean isShuttle = Math.abs(stepCost - walkTime) > 1e-6;

                route.add(new RouteInstruction(from.name, to.name, stepCost, isShuttle));
            }
        }

        return route;
    }

    public void print(List<RouteInstruction> r) {
        // TODO: Print route exactly in required format
        double total = 0;
        for (RouteInstruction inst : r)
            total += inst.t;
        System.out.println("Fastest route takes " + Math.round(total) + " minute(s).");
        System.out.println("Route Instructions");
        System.out.println("------------------");
        int step = 1;
        for (RouteInstruction inst : r) {
            String type = inst.shuttle ? "Take the shuttle" : "Walk";
            System.out.printf(java.util.Locale.US, "%d. %s from \"%s\" to \"%s\" for %.2f minutes.\n", step++, type,
                    inst.a, inst.b, inst.t);
        }
    }
}
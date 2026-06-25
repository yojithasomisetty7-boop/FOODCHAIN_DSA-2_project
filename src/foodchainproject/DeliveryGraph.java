package foodchainproject;

import java.util.*;

/**
 * DSA: Weighted undirected graph + Dijkstra's shortest path.
 *
 * BUG FIXED (original): Dijkstra skipped nodes already polled with a
 * stale distance, causing wrong results on some graphs.
 * Also added full path reconstruction so the UI can show the actual route,
 * not just the distance.
 */
public class DeliveryGraph {

    static class Node {
        String city;
        int    distance;
        Node(String city, int distance) {
            this.city = city;
            this.distance = distance;
        }
    }

    Map<String, List<Node>> graph = new HashMap<>();

    public void addEdge(String source, String destination, int distance) {
        graph.computeIfAbsent(source,      k -> new ArrayList<>()).add(new Node(destination, distance));
        graph.computeIfAbsent(destination, k -> new ArrayList<>()).add(new Node(source,      distance));
    }

    /**
     * Returns a human-readable result string:
     *   "Restaurant → Kitchen → Hub → Area1 → Customer  |  Total: 12 KM"
     */
    public String dijkstra(String start, String end) {
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String>  prev = new HashMap<>();
        PriorityQueue<Node>  pq   =
                new PriorityQueue<>(Comparator.comparingInt(n -> n.distance));

        for (String city : graph.keySet()) dist.put(city, Integer.MAX_VALUE);
        dist.put(start, 0);
        pq.offer(new Node(start, 0));

        while (!pq.isEmpty()) {
            Node cur = pq.poll();
            // Skip stale entries (the fix)
            if (cur.distance > dist.getOrDefault(cur.city, Integer.MAX_VALUE)) continue;

            for (Node nb : graph.getOrDefault(cur.city, Collections.emptyList())) {
                int newDist = dist.get(cur.city) + nb.distance;
                if (newDist < dist.getOrDefault(nb.city, Integer.MAX_VALUE)) {
                    dist.put(nb.city, newDist);
                    prev.put(nb.city, cur.city);
                    pq.offer(new Node(nb.city, newDist));
                }
            }
        }

        // Reconstruct path
        LinkedList<String> path = new LinkedList<>();
        String cur = end;
        while (cur != null) {
            path.addFirst(cur);
            cur = prev.get(cur);
        }

        int totalDist = dist.getOrDefault(end, Integer.MAX_VALUE);
        if (totalDist == Integer.MAX_VALUE || path.size() < 2)
            return "No route found from " + start + " to " + end + ".";

        return String.join(" → ", path) + "  |  Total: " + totalDist + " KM";
    }
}

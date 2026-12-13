package com.designpatterns.system.loadbalancer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Weighted round robin using the smooth algorithm (the one nginx uses).
 * <p>
 * A server with weight 5 receives five times the traffic of a server with weight 1, and the
 * choices are interleaved rather than sent in bursts, which keeps load even on every tick.
 */
public class WeightedRoundRobinLoadBalancer extends AbstractLoadBalancer {

    private final Map<Server, Integer> currentWeights = new HashMap<>();

    @Override
    public Server select() {
        List<Server> healthy = requireHealthyServers();

        int totalWeight = 0;
        for (Server server : healthy) {
            totalWeight += server.getWeight();
        }
        if (totalWeight <= 0) {
            throw new NoAvailableServerException("No healthy servers with a positive weight");
        }

        Server best = null;
        for (Server server : healthy) {
            int current = currentWeights.getOrDefault(server, 0) + server.getWeight();
            currentWeights.put(server, current);
            if (best == null || current > currentWeights.get(best)) {
                best = server;
            }
        }

        currentWeights.put(best, currentWeights.get(best) - totalWeight);
        best.acquire();
        return best;
    }
}

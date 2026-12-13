package com.designpatterns.system.loadbalancer;

import java.util.List;

/**
 * Least connections: sends the request to the healthy server with the fewest active connections.
 * Better than round robin when requests take very different amounts of time, because a slow
 * server naturally accumulates connections and stops being picked.
 */
public class LeastConnectionsLoadBalancer extends AbstractLoadBalancer {

    @Override
    public Server select() {
        List<Server> healthy = requireHealthyServers();

        Server best = healthy.get(0);
        for (Server candidate : healthy) {
            if (candidate.getActiveConnections() < best.getActiveConnections()) {
                best = candidate;
            }
        }
        best.acquire();
        return best;
    }
}

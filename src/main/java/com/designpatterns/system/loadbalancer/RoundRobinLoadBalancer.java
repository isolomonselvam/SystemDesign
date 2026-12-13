package com.designpatterns.system.loadbalancer;

import java.util.List;

/**
 * Round robin: each request goes to the next healthy server in order, wrapping around.
 * Simple, predictable, and good when every server handles requests in about the same time.
 */
public class RoundRobinLoadBalancer extends AbstractLoadBalancer {

    private int nextIndex = 0;

    @Override
    public Server select() {
        List<Server> servers = getServers();
        requireHealthyServers();

        int size = servers.size();
        int start = Math.floorMod(nextIndex, size);
        for (int offset = 0; offset < size; offset++) {
            int index = Math.floorMod(start + offset, size);
            Server server = servers.get(index);
            if (server.isHealthy()) {
                nextIndex = Math.floorMod(index + 1, size);
                server.acquire();
                return server;
            }
        }
        throw new NoAvailableServerException("No healthy servers available");
    }
}

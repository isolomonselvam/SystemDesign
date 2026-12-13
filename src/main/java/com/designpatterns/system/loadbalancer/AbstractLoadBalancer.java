package com.designpatterns.system.loadbalancer;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared server pool handling for the strategies: registration, removal, health checks,
 * and the error raised when nothing can take traffic.
 */
public abstract class AbstractLoadBalancer implements LoadBalancer {

    private final List<Server> servers = new ArrayList<>();

    @Override
    public void addServer(Server server) {
        if (server == null) {
            throw new IllegalArgumentException("Server cannot be null");
        }
        if (find(server.getId()) != null) {
            throw new IllegalArgumentException("Server already registered: " + server.getId());
        }
        servers.add(server);
    }

    @Override
    public boolean removeServer(String serverId) {
        Server server = find(serverId);
        return server != null && servers.remove(server);
    }

    @Override
    public void setHealthy(String serverId, boolean healthy) {
        Server server = find(serverId);
        if (server == null) {
            throw new IllegalArgumentException("Unknown server: " + serverId);
        }
        server.setHealthy(healthy);
    }

    @Override
    public List<Server> getServers() {
        return List.copyOf(servers);
    }

    @Override
    public List<Server> getHealthyServers() {
        List<Server> healthy = new ArrayList<>();
        for (Server server : servers) {
            if (server.isHealthy()) {
                healthy.add(server);
            }
        }
        return healthy;
    }

    /**
     * Finds a registered server by id.
     *
     * @param serverId the id to look for
     * @return the server, or null if it is not registered
     */
    protected Server find(String serverId) {
        for (Server server : servers) {
            if (server.getId().equals(serverId)) {
                return server;
            }
        }
        return null;
    }

    /**
     * @return the healthy servers, or an exception if there are none
     */
    protected List<Server> requireHealthyServers() {
        if (servers.isEmpty()) {
            throw new NoAvailableServerException("No servers registered");
        }
        List<Server> healthy = getHealthyServers();
        if (healthy.isEmpty()) {
            throw new NoAvailableServerException("No healthy servers available");
        }
        return healthy;
    }
}

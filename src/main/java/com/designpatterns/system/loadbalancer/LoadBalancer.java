package com.designpatterns.system.loadbalancer;

import java.util.List;

/**
 * Distributes requests across a pool of servers.
 * Implementations differ only in how they choose the next server.
 */
public interface LoadBalancer {

    /**
     * Adds a server to the pool.
     *
     * @param server the server to add
     * @throws IllegalArgumentException if a server with the same id is already registered
     */
    void addServer(Server server);

    /**
     * Removes a server from the pool.
     *
     * @param serverId the server to remove
     * @return true if it was present
     */
    boolean removeServer(String serverId);

    /**
     * Marks a server healthy or unhealthy. Unhealthy servers receive no traffic.
     *
     * @param serverId the server to update
     * @param healthy  the new health value
     */
    void setHealthy(String serverId, boolean healthy);

    /**
     * Chooses a healthy server and marks one connection as assigned to it.
     *
     * @return the chosen server
     * @throws NoAvailableServerException if no healthy server can take the request
     */
    Server select();

    /**
     * @return every registered server, healthy or not
     */
    List<Server> getServers();

    /**
     * @return the servers currently eligible for traffic
     */
    List<Server> getHealthyServers();
}

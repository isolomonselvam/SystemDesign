package com.designpatterns.system.loadbalancer;

/**
 * A backend server that can take traffic.
 * <p>
 * It tracks its own health and how many connections are currently assigned to it, which is
 * what the least-connections strategy reads and what makes each strategy's choices provable.
 */
public class Server {

    private final String id;
    private final int weight;
    private boolean healthy = true;
    private int activeConnections = 0;

    public Server(String id) {
        this(id, 1);
    }

    /**
     * @param id     server identifier, unique within one load balancer
     * @param weight relative share of traffic for weighted strategies, at least 1
     */
    public Server(String id, int weight) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Server id cannot be blank");
        }
        if (weight < 1) {
            throw new IllegalArgumentException("Server weight must be at least 1: " + weight);
        }
        this.id = id;
        this.weight = weight;
    }

    /**
     * Marks one connection as assigned to this server.
     */
    public void acquire() {
        activeConnections++;
    }

    /**
     * Marks one connection as finished.
     */
    public void release() {
        if (activeConnections > 0) {
            activeConnections--;
        }
    }

    public String getId() {
        return id;
    }

    public int getWeight() {
        return weight;
    }

    public boolean isHealthy() {
        return healthy;
    }

    public void setHealthy(boolean healthy) {
        this.healthy = healthy;
    }

    public int getActiveConnections() {
        return activeConnections;
    }

    @Override
    public String toString() {
        return id + (healthy ? "" : "(down)") + " [" + activeConnections + " active]";
    }
}

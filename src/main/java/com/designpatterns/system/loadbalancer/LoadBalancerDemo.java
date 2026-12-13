package com.designpatterns.system.loadbalancer;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Demo class to demonstrate load balancing strategies.
 * Runs the same traffic through three strategies and prints where the requests went.
 */
public class LoadBalancerDemo {

    public static void main(String[] args) {
        System.out.println("=== Load Balancer Demo ===\n");

        System.out.println("1. Round robin across three servers (9 requests):");
        LoadBalancer roundRobin = new RoundRobinLoadBalancer();
        roundRobin.addServer(new Server("app-1"));
        roundRobin.addServer(new Server("app-2"));
        roundRobin.addServer(new Server("app-3"));
        printDistribution(runTraffic(roundRobin, 9));

        System.out.println("\n2. Round robin with app-2 marked unhealthy:");
        roundRobin.setHealthy("app-2", false);
        printDistribution(runTraffic(roundRobin, 6));
        System.out.println("   app-2 received nothing while down");

        System.out.println("\n3. Least connections (app-1 starts with 2 open connections):");
        LoadBalancer leastConnections = new LeastConnectionsLoadBalancer();
        Server app1 = new Server("app-1");
        Server app2 = new Server("app-2");
        Server app3 = new Server("app-3");
        leastConnections.addServer(app1);
        leastConnections.addServer(app2);
        leastConnections.addServer(app3);
        app1.acquire();
        app1.acquire();
        System.out.println("   active before: app-1=" + app1.getActiveConnections()
                + ", app-2=" + app2.getActiveConnections()
                + ", app-3=" + app3.getActiveConnections());
        // Connections stay open here, which is what least-connections is for
        Map<String, Integer> spread = new LinkedHashMap<>();
        for (int i = 0; i < 3; i++) {
            Server chosen = leastConnections.select();
            spread.merge(chosen.getId(), 1, Integer::sum);
        }
        printDistribution(spread);
        System.out.println("   active after:  app-1=" + app1.getActiveConnections()
                + ", app-2=" + app2.getActiveConnections()
                + ", app-3=" + app3.getActiveConnections()
                + " (connections still open)");

        System.out.println("\n4. Weighted round robin, weights app-1=5, app-2=1 (12 requests):");
        LoadBalancer weighted = new WeightedRoundRobinLoadBalancer();
        weighted.addServer(new Server("app-1", 5));
        weighted.addServer(new Server("app-2", 1));
        printDistribution(runTraffic(weighted, 12));

        System.out.println("\n5. Every server down:");
        LoadBalancer empty = new RoundRobinLoadBalancer();
        empty.addServer(new Server("app-1"));
        empty.setHealthy("app-1", false);
        try {
            empty.select();
        } catch (NoAvailableServerException e) {
            System.out.println("   " + e.getMessage());
        }

        System.out.println("\n=== Load Balancer Demo Complete ===");
    }

    /**
     * Sends a number of requests through a balancer and counts where each one landed.
     * Connections are released immediately, so the counters reflect routing, not open sockets.
     */
    private static Map<String, Integer> runTraffic(LoadBalancer balancer, int requests) {
        Map<String, Integer> distribution = new LinkedHashMap<>();
        for (int i = 0; i < requests; i++) {
            Server server = balancer.select();
            distribution.merge(server.getId(), 1, Integer::sum);
            server.release();
        }
        return distribution;
    }

    private static void printDistribution(Map<String, Integer> distribution) {
        distribution.forEach((server, count) ->
                System.out.println("   " + server + ": " + count + " requests"));
    }
}

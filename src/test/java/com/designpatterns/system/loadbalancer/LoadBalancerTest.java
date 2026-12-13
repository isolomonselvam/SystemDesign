package com.designpatterns.system.loadbalancer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Unit tests for the load balancer strategies.
 */
class LoadBalancerTest {

    /**
     * Sends requests through a balancer, releasing each connection, and returns where they landed.
     */
    private Map<String, Integer> traffic(LoadBalancer balancer, int requests) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (int i = 0; i < requests; i++) {
            Server server = balancer.select();
            counts.merge(server.getId(), 1, Integer::sum);
            server.release();
        }
        return counts;
    }

    @Test
    @DisplayName("Round robin should spread requests evenly across healthy servers")
    void testRoundRobinEvenSpread() {
        LoadBalancer balancer = new RoundRobinLoadBalancer();
        balancer.addServer(new Server("app-1"));
        balancer.addServer(new Server("app-2"));
        balancer.addServer(new Server("app-3"));

        Map<String, Integer> counts = traffic(balancer, 9);

        assertEquals(3, counts.get("app-1"));
        assertEquals(3, counts.get("app-2"));
        assertEquals(3, counts.get("app-3"));
    }

    @Test
    @DisplayName("Round robin should follow registration order")
    void testRoundRobinOrder() {
        LoadBalancer balancer = new RoundRobinLoadBalancer();
        balancer.addServer(new Server("app-1"));
        balancer.addServer(new Server("app-2"));

        List<String> order = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            Server server = balancer.select();
            order.add(server.getId());
            server.release();
        }

        assertEquals(List.of("app-1", "app-2", "app-1", "app-2"), order);
    }

    @Test
    @DisplayName("Round robin should skip an unhealthy server")
    void testRoundRobinSkipsUnhealthy() {
        LoadBalancer balancer = new RoundRobinLoadBalancer();
        balancer.addServer(new Server("app-1"));
        balancer.addServer(new Server("app-2"));
        balancer.addServer(new Server("app-3"));
        balancer.setHealthy("app-2", false);

        Map<String, Integer> counts = traffic(balancer, 6);

        assertFalse(counts.containsKey("app-2"), "An unhealthy server must receive no traffic");
        assertEquals(3, counts.get("app-1"));
        assertEquals(3, counts.get("app-3"));
    }

    @Test
    @DisplayName("Round robin should return a recovered server to rotation")
    void testRoundRobinRecoversServer() {
        LoadBalancer balancer = new RoundRobinLoadBalancer();
        balancer.addServer(new Server("app-1"));
        balancer.addServer(new Server("app-2"));
        balancer.setHealthy("app-2", false);

        traffic(balancer, 2);
        balancer.setHealthy("app-2", true);
        Map<String, Integer> after = traffic(balancer, 2);

        assertEquals(1, after.get("app-1"));
        assertEquals(1, after.get("app-2"));
    }

    @Test
    @DisplayName("Should throw when every server is unhealthy")
    void testAllServersDown() {
        LoadBalancer balancer = new RoundRobinLoadBalancer();
        balancer.addServer(new Server("app-1"));
        balancer.setHealthy("app-1", false);

        assertThrows(NoAvailableServerException.class, balancer::select);
    }

    @Test
    @DisplayName("Should throw when no servers are registered")
    void testNoServers() {
        LoadBalancer balancer = new RoundRobinLoadBalancer();

        NoAvailableServerException error =
                assertThrows(NoAvailableServerException.class, balancer::select);
        assertTrue(error.getMessage().contains("No servers registered"));
    }

    @Test
    @DisplayName("Least connections should prefer the least loaded server")
    void testLeastConnectionsPicksLeastLoaded() {
        LoadBalancer balancer = new LeastConnectionsLoadBalancer();
        Server busy = new Server("busy");
        Server quiet = new Server("quiet");
        balancer.addServer(busy);
        balancer.addServer(quiet);

        busy.acquire();
        busy.acquire();
        busy.acquire();

        assertSame(quiet, balancer.select());
    }

    @Test
    @DisplayName("Least connections should spread new connections instead of piling onto one server")
    void testLeastConnectionsSpreadsLoad() {
        LoadBalancer balancer = new LeastConnectionsLoadBalancer();
        Server one = new Server("app-1");
        Server two = new Server("app-2");
        balancer.addServer(one);
        balancer.addServer(two);

        // Connections stay open, as they would on a real server
        balancer.select();
        balancer.select();

        assertEquals(1, one.getActiveConnections());
        assertEquals(1, two.getActiveConnections());
    }

    @Test
    @DisplayName("Least connections should ignore unhealthy servers even when they look idle")
    void testLeastConnectionsIgnoresUnhealthy() {
        LoadBalancer balancer = new LeastConnectionsLoadBalancer();
        Server busy = new Server("busy");
        Server down = new Server("down");
        balancer.addServer(busy);
        balancer.addServer(down);
        busy.acquire();
        balancer.setHealthy("down", false);

        assertSame(busy, balancer.select());
    }

    @Test
    @DisplayName("Weighted round robin should respect the weight ratio")
    void testWeightedRatio() {
        LoadBalancer balancer = new WeightedRoundRobinLoadBalancer();
        balancer.addServer(new Server("app-1", 5));
        balancer.addServer(new Server("app-2", 1));

        Map<String, Integer> counts = traffic(balancer, 12);

        assertEquals(10, counts.get("app-1"));
        assertEquals(2, counts.get("app-2"));
    }

    @Test
    @DisplayName("Weighted round robin should interleave rather than burst")
    void testWeightedSmoothness() {
        LoadBalancer balancer = new WeightedRoundRobinLoadBalancer();
        balancer.addServer(new Server("app-1", 5));
        balancer.addServer(new Server("app-2", 1));

        List<String> order = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            Server server = balancer.select();
            order.add(server.getId());
            server.release();
        }

        // The light server should appear once, and not only at the end
        assertEquals(1, order.stream().filter("app-2"::equals).count());
        assertTrue(order.indexOf("app-2") < 5, "Expected interleaving, got " + order);
    }

    @Test
    @DisplayName("Weighted round robin should skip unhealthy servers")
    void testWeightedSkipsUnhealthy() {
        LoadBalancer balancer = new WeightedRoundRobinLoadBalancer();
        balancer.addServer(new Server("app-1", 3));
        balancer.addServer(new Server("app-2", 1));
        balancer.setHealthy("app-2", false);

        Map<String, Integer> counts = traffic(balancer, 6);

        assertFalse(counts.containsKey("app-2"));
        assertEquals(6, counts.get("app-1"));
    }

    @Test
    @DisplayName("Should track connection counts on the server")
    void testConnectionAccounting() {
        Server server = new Server("app-1");

        server.acquire();
        server.acquire();
        assertEquals(2, server.getActiveConnections());

        server.release();
        assertEquals(1, server.getActiveConnections());

        server.release();
        server.release();
        assertEquals(0, server.getActiveConnections(), "Release must never go below zero");
    }

    @Test
    @DisplayName("Should reject duplicate server ids")
    void testDuplicateServer() {
        LoadBalancer balancer = new RoundRobinLoadBalancer();
        balancer.addServer(new Server("app-1"));

        assertThrows(IllegalArgumentException.class, () -> balancer.addServer(new Server("app-1")));
    }

    @Test
    @DisplayName("Should remove a server from the pool")
    void testRemoveServer() {
        LoadBalancer balancer = new RoundRobinLoadBalancer();
        balancer.addServer(new Server("app-1"));
        balancer.addServer(new Server("app-2"));

        assertTrue(balancer.removeServer("app-1"));
        assertFalse(balancer.removeServer("app-1"));
        assertEquals(1, balancer.getServers().size());
        assertEquals(1, balancer.getHealthyServers().size());
    }

    @Test
    @DisplayName("Should reject invalid server definitions and unknown ids")
    void testValidation() {
        assertThrows(IllegalArgumentException.class, () -> new Server(""));
        assertThrows(IllegalArgumentException.class, () -> new Server(null));
        assertThrows(IllegalArgumentException.class, () -> new Server("app-1", 0));

        LoadBalancer balancer = new RoundRobinLoadBalancer();
        assertThrows(IllegalArgumentException.class, () -> balancer.addServer(null));
        assertThrows(IllegalArgumentException.class, () -> balancer.setHealthy("missing", false));
    }
}

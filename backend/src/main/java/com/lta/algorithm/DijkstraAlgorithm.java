package com.lta.algorithm;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.*;

/**
 * 改进Dijkstra算法 - 支持距离和路费双权重的多目标路径优化。
 * 经典Dijkstra基于单一距离权重寻找最短路径，
 * 本算法在此基础上加入路费指标，通过加权系数alpha实现：
 *   - alpha=1.0: 纯距离最短（经典模式）
 *   - alpha=0.0: 纯费用最低
 *   - 0<alpha<1: 距离与费用的综合最优
 * 综合权重 = alpha * (distance/maxDistance) + (1-alpha) * (fee/maxFee)
 */
public class DijkstraAlgorithm {

    @Data
    @AllArgsConstructor
    public static class Edge {
        private Long fromId;
        private Long toId;
        private BigDecimal distance;
        private BigDecimal tollFee;
        private Integer duration;
    }

    @Data
    public static class RouteResult {
        private List<Long> path;
        private BigDecimal totalDistance;
        private BigDecimal totalFee;
        private Integer totalDuration;
        private String mode;

        public RouteResult() {
            this.path = new ArrayList<>();
            this.totalDistance = BigDecimal.ZERO;
            this.totalFee = BigDecimal.ZERO;
            this.totalDuration = 0;
        }
    }

    private final Map<Long, List<Edge>> graph = new HashMap<>();
    private BigDecimal maxDistance = BigDecimal.ONE;
    private BigDecimal maxFee = BigDecimal.ONE;

    public void buildGraph(List<Edge> edges) {
        graph.clear();
        for (Edge edge : edges) {
            graph.computeIfAbsent(edge.getFromId(), k -> new ArrayList<>()).add(edge);
            if (edge.getDistance().compareTo(maxDistance) > 0) maxDistance = edge.getDistance();
            if (edge.getTollFee().compareTo(maxFee) > 0) maxFee = edge.getTollFee();
        }
    }

    /**
     * 经典Dijkstra - 仅按距离寻找最短路径
     */
    public RouteResult findShortestPath(Long startId, Long endId) {
        return findOptimalPath(startId, endId, 1.0, "SHORTEST");
    }

    /**
     * 改进Dijkstra - 按距离和路费综合权重寻找最优路径
     * @param alpha 距离权重系数 (0~1)，值越大越偏向距离最短
     */
    public RouteResult findOptimalPath(Long startId, Long endId, double alpha, String mode) {
        if (!graph.containsKey(startId)) return null;

        Map<Long, Double> weights = new HashMap<>();
        Map<Long, BigDecimal> distances = new HashMap<>();
        Map<Long, BigDecimal> fees = new HashMap<>();
        Map<Long, Integer> durations = new HashMap<>();
        Map<Long, Long> prev = new HashMap<>();
        Set<Long> visited = new HashSet<>();

        // 优先队列按综合权重排序: [weight, nodeId]
        PriorityQueue<double[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[0]));

        weights.put(startId, 0.0);
        distances.put(startId, BigDecimal.ZERO);
        fees.put(startId, BigDecimal.ZERO);
        durations.put(startId, 0);
        pq.offer(new double[]{0.0, startId});

        while (!pq.isEmpty()) {
            double[] current = pq.poll();
            Long currentId = (long) current[1];

            if (visited.contains(currentId)) continue;
            visited.add(currentId);

            if (currentId.equals(endId)) break;

            List<Edge> neighbors = graph.getOrDefault(currentId, Collections.emptyList());
            for (Edge edge : neighbors) {
                Long nextId = edge.getToId();
                if (visited.contains(nextId)) continue;

                double normalizedDist = edge.getDistance().doubleValue() / maxDistance.doubleValue();
                double normalizedFee = edge.getTollFee().doubleValue() / maxFee.doubleValue();
                double edgeWeight = alpha * normalizedDist + (1 - alpha) * normalizedFee;

                double newWeight = weights.getOrDefault(currentId, Double.MAX_VALUE) + edgeWeight;

                if (newWeight < weights.getOrDefault(nextId, Double.MAX_VALUE)) {
                    weights.put(nextId, newWeight);
                    distances.put(nextId, distances.get(currentId).add(edge.getDistance()));
                    fees.put(nextId, fees.get(currentId).add(edge.getTollFee()));
                    durations.put(nextId, durations.get(currentId) + edge.getDuration());
                    prev.put(nextId, currentId);
                    pq.offer(new double[]{newWeight, nextId});
                }
            }
        }

        if (!prev.containsKey(endId) && !startId.equals(endId)) return null;

        RouteResult result = new RouteResult();
        result.setMode(mode);
        result.setTotalDistance(distances.getOrDefault(endId, BigDecimal.ZERO));
        result.setTotalFee(fees.getOrDefault(endId, BigDecimal.ZERO));
        result.setTotalDuration(durations.getOrDefault(endId, 0));

        LinkedList<Long> path = new LinkedList<>();
        Long node = endId;
        while (node != null) {
            path.addFirst(node);
            node = prev.get(node);
        }
        result.setPath(path);

        return result;
    }

    /**
     * 寻找最经济路径 (最低路费)
     */
    public RouteResult findCheapestPath(Long startId, Long endId) {
        return findOptimalPath(startId, endId, 0.0, "CHEAPEST");
    }

    /**
     * 寻找综合最优路径 (距离与路费平衡)
     */
    public RouteResult findBalancedPath(Long startId, Long endId) {
        return findOptimalPath(startId, endId, 0.5, "BALANCED");
    }
}

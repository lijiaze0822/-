package com.lta.service;

import com.lta.algorithm.DijkstraAlgorithm;
import com.lta.entity.RouteSegment;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RouteOptimizeService {

    private final RouteSegmentService routeSegmentService;

    @Cacheable(value = "routeGraph", key = "'dijkstra'")
    public DijkstraAlgorithm buildCachedGraph() {
        List<RouteSegment> segments = routeSegmentService.list();
        List<DijkstraAlgorithm.Edge> edges = segments.stream()
                .map(s -> new DijkstraAlgorithm.Edge(
                        s.getStartStationId(), s.getEndStationId(),
                        s.getDistance(), s.getTollFee(), s.getDuration()))
                .collect(Collectors.toList());
        DijkstraAlgorithm dijkstra = new DijkstraAlgorithm();
        dijkstra.buildGraph(edges);
        return dijkstra;
    }

    @CacheEvict(value = "routeGraph", allEntries = true)
    public void clearGraphCache() {
    }

    public DijkstraAlgorithm.RouteResult findShortestPath(Long startId, Long endId) {
        return buildCachedGraph().findShortestPath(startId, endId);
    }

    public DijkstraAlgorithm.RouteResult findCheapestPath(Long startId, Long endId) {
        return buildCachedGraph().findCheapestPath(startId, endId);
    }

    public DijkstraAlgorithm.RouteResult findBalancedPath(Long startId, Long endId) {
        return buildCachedGraph().findBalancedPath(startId, endId);
    }
}

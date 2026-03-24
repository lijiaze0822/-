package com.lta.controller;

import com.lta.algorithm.DijkstraAlgorithm;
import com.lta.entity.RouteSegment;
import com.lta.entity.Station;
import com.lta.service.RouteOptimizeService;
import com.lta.service.RouteSegmentService;
import com.lta.service.StationService;
import com.lta.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 路径优化控制器 - 基于改进Dijkstra算法的智能路径规划与路段管理
 */
@RestController
@RequestMapping("/api/route")
@RequiredArgsConstructor
public class RouteController {

    private final RouteSegmentService routeSegmentService;
    private final StationService stationService;
    private final RouteOptimizeService routeOptimizeService;

    @GetMapping("/optimize")
    public Result<?> optimize(@RequestParam Long startStationId,
                              @RequestParam Long endStationId,
                              @RequestParam(defaultValue = "ALL") String mode) {
        if (startStationId.equals(endStationId)) {
            return Result.fail("始发和目的网点不能相同");
        }

        Map<String, Object> result = new HashMap<>();

        if ("SHORTEST".equals(mode) || "ALL".equals(mode)) {
            result.put("shortest", routeOptimizeService.findShortestPath(startStationId, endStationId));
        }
        if ("CHEAPEST".equals(mode) || "ALL".equals(mode)) {
            result.put("cheapest", routeOptimizeService.findCheapestPath(startStationId, endStationId));
        }
        if ("BALANCED".equals(mode) || "ALL".equals(mode)) {
            result.put("balanced", routeOptimizeService.findBalancedPath(startStationId, endStationId));
        }

        Map<Long, Station> stationMap = stationService.list().stream()
                .collect(Collectors.toMap(Station::getId, s -> s));
        result.put("stations", stationMap);

        return Result.ok(result);
    }

    @GetMapping("/segments")
    public Result<?> segments() {
        return Result.ok(routeSegmentService.list());
    }

    @PostMapping("/segment")
    public Result<?> addSegment(@RequestBody RouteSegment segment) {
        routeSegmentService.save(segment);
        routeOptimizeService.clearGraphCache();
        return Result.ok();
    }

    @PutMapping("/segment")
    public Result<?> updateSegment(@RequestBody RouteSegment segment) {
        routeSegmentService.updateById(segment);
        routeOptimizeService.clearGraphCache();
        return Result.ok();
    }

    @DeleteMapping("/segment/{id}")
    public Result<?> deleteSegment(@PathVariable Long id) {
        routeSegmentService.removeById(id);
        routeOptimizeService.clearGraphCache();
        return Result.ok();
    }
}

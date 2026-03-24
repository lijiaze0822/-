package com.lta.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lta.algorithm.CarbonCalculator;
import com.lta.algorithm.DijkstraAlgorithm;
import com.lta.entity.*;
import com.lta.service.*;
import com.lta.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 碳足迹控制器 - 碳排放核算、减排对比与绿色运输报告生成
 */
@RestController
@RequestMapping("/api/carbon")
@RequiredArgsConstructor
public class CarbonController {

    private final CarbonEmissionService carbonService;
    private final LogisticsOrderService orderService;
    private final VehicleService vehicleService;
    private final RouteOptimizeService routeOptimizeService;

    @PostMapping("/calculate/{orderId}")
    public Result<?> calculate(@PathVariable Long orderId) {
        LogisticsOrder order = orderService.getById(orderId);
        if (order == null) return Result.fail("订单不存在");

        CarbonEmission existing = carbonService.getOne(new LambdaQueryWrapper<CarbonEmission>()
                .eq(CarbonEmission::getOrderId, orderId).last("LIMIT 1"));
        if (existing != null) return Result.ok(existing);

        return Result.ok(doCalculate(order));
    }

    @PostMapping("/batch-calculate")
    public Result<?> batchCalculate() {
        List<LogisticsOrder> orders = orderService.list(new LambdaQueryWrapper<LogisticsOrder>()
                .in(LogisticsOrder::getStatus, "DISPATCHED", "IN_TRANSIT", "DELIVERED", "SIGNED"));

        Set<Long> existingOrderIds = carbonService.list().stream()
                .map(CarbonEmission::getOrderId).collect(Collectors.toSet());

        int count = 0;
        for (LogisticsOrder order : orders) {
            if (!existingOrderIds.contains(order.getId())) {
                doCalculate(order);
                count++;
            }
        }
        return Result.ok(count);
    }

    private CarbonEmission doCalculate(LogisticsOrder order) {
        Vehicle vehicle = order.getVehicleId() != null ? vehicleService.getById(order.getVehicleId()) : null;
        BigDecimal ef = vehicle != null ? vehicle.getEmissionFactor() : new BigDecimal("2.61");
        BigDecimal fc = vehicle != null ? vehicle.getFuelConsumption() : new BigDecimal("30");
        BigDecimal maxLoad = vehicle != null ? vehicle.getMaxLoad() : new BigDecimal("10");
        BigDecimal distance = order.getPlannedDistance() != null ? order.getPlannedDistance() : new BigDecimal("300");

        BigDecimal co2 = CarbonCalculator.calculate(distance, fc, ef, order.getWeight(), maxLoad);

        BigDecimal optimizedDistance = null;
        BigDecimal optimizedCo2 = null;
        BigDecimal reduction = null;
        BigDecimal reductionRate = null;

        if (order.getOriginStationId() != null && order.getDestStationId() != null) {
            DijkstraAlgorithm.RouteResult shortest = routeOptimizeService.findShortestPath(
                    order.getOriginStationId(), order.getDestStationId());
            if (shortest != null) {
                optimizedDistance = shortest.getTotalDistance();
                optimizedCo2 = CarbonCalculator.calculate(optimizedDistance, fc, ef, order.getWeight(), maxLoad);
                reduction = co2.subtract(optimizedCo2);
                if (co2.compareTo(BigDecimal.ZERO) > 0) {
                    reductionRate = reduction.divide(co2, 4, RoundingMode.HALF_UP)
                            .multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
                }
            }
        }

        CarbonEmission record = new CarbonEmission();
        record.setOrderId(order.getId());
        record.setVehicleId(order.getVehicleId());
        record.setDistance(distance);
        record.setWeight(order.getWeight());
        record.setEmissionFactor(ef);
        record.setFuelConsumption(fc);
        record.setCo2Emission(co2);
        record.setOptimizedDistance(optimizedDistance);
        record.setOptimizedEmission(optimizedCo2);
        record.setCarbonReduction(reduction);
        record.setReductionRate(reductionRate);
        carbonService.save(record);
        return record;
    }

    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") int current,
                          @RequestParam(defaultValue = "10") int size) {
        return Result.ok(carbonService.page(new Page<>(current, size),
                new LambdaQueryWrapper<CarbonEmission>().orderByDesc(CarbonEmission::getCreateTime)));
    }

    @GetMapping("/order/{orderId}")
    public Result<?> getByOrder(@PathVariable Long orderId) {
        return Result.ok(carbonService.getOne(new LambdaQueryWrapper<CarbonEmission>()
                .eq(CarbonEmission::getOrderId, orderId).last("LIMIT 1")));
    }

    @GetMapping("/stats")
    public Result<?> stats() {
        List<CarbonEmission> all = carbonService.list();
        Map<String, Object> stats = new HashMap<>();
        BigDecimal totalEmission = all.stream().map(CarbonEmission::getCo2Emission)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalReduction = all.stream()
                .filter(c -> c.getCarbonReduction() != null)
                .map(CarbonEmission::getCarbonReduction)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalEmission", totalEmission.setScale(2, RoundingMode.HALF_UP));
        stats.put("totalReduction", totalReduction.setScale(2, RoundingMode.HALF_UP));
        stats.put("recordCount", all.size());
        if (totalEmission.compareTo(BigDecimal.ZERO) > 0) {
            stats.put("avgReductionRate", totalReduction.divide(totalEmission.add(totalReduction), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP));
        } else {
            stats.put("avgReductionRate", BigDecimal.ZERO);
        }
        return Result.ok(stats);
    }

    @GetMapping("/monthly-stats")
    public Result<?> monthlyStats() {
        List<CarbonEmission> all = carbonService.list(new LambdaQueryWrapper<CarbonEmission>()
                .orderByAsc(CarbonEmission::getCreateTime));
        Map<String, Map<String, Object>> monthMap = new java.util.LinkedHashMap<>();
        for (CarbonEmission e : all) {
            if (e.getCreateTime() == null) continue;
            String month = e.getCreateTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
            monthMap.computeIfAbsent(month, k -> {
                Map<String, Object> m = new HashMap<>();
                m.put("month", k);
                m.put("totalEmission", BigDecimal.ZERO);
                m.put("totalReduction", BigDecimal.ZERO);
                m.put("count", 0);
                return m;
            });
            Map<String, Object> m = monthMap.get(month);
            m.put("totalEmission", ((BigDecimal) m.get("totalEmission")).add(e.getCo2Emission()));
            if (e.getCarbonReduction() != null) {
                m.put("totalReduction", ((BigDecimal) m.get("totalReduction")).add(e.getCarbonReduction()));
            }
            m.put("count", (int) m.get("count") + 1);
        }
        return Result.ok(new ArrayList<>(monthMap.values()));
    }

    @GetMapping("/report/{orderId}")
    public Result<?> report(@PathVariable Long orderId) {
        LogisticsOrder order = orderService.getById(orderId);
        CarbonEmission emission = carbonService.getOne(new LambdaQueryWrapper<CarbonEmission>()
                .eq(CarbonEmission::getOrderId, orderId).last("LIMIT 1"));
        Vehicle vehicle = order != null && order.getVehicleId() != null ? vehicleService.getById(order.getVehicleId()) : null;

        Map<String, Object> report = new HashMap<>();
        report.put("order", order);
        report.put("emission", emission);
        report.put("vehicle", vehicle);
        return Result.ok(report);
    }
}

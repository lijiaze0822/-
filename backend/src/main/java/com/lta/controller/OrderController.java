package com.lta.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lta.entity.*;
import com.lta.service.*;
import com.lta.util.SecurityUtil;
import com.lta.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单控制器 - 订单全生命周期管理（创建/分派/发车/运输/送达/签收/取消）
 */
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final LogisticsOrderService orderService;
    private final OrderStatusLogService statusLogService;
    private final DriverService driverService;
    private final VehicleService vehicleService;
    private final RouteOptimizeService routeOptimizeService;
    private final StationService stationService;
    private final CarbonEmissionService carbonService;

    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") int current,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) String status) {
        LambdaQueryWrapper<LogisticsOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(StringUtils.hasText(keyword), w ->
                w.like(LogisticsOrder::getOrderNo, keyword)
                 .or().like(LogisticsOrder::getSenderName, keyword)
                 .or().like(LogisticsOrder::getReceiverName, keyword));
        wrapper.eq(StringUtils.hasText(status), LogisticsOrder::getStatus, status);

        String role = SecurityUtil.getCurrentRole();
        Long userId = SecurityUtil.getCurrentUserId();
        if ("DRIVER".equals(role)) {
            wrapper.eq(LogisticsOrder::getDriverId, userId);
        }

        wrapper.orderByDesc(LogisticsOrder::getCreateTime);
        return Result.ok(orderService.page(new Page<>(current, size), wrapper));
    }

    @PostMapping
    public Result<?> create(@RequestBody LogisticsOrder order) {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long todayCount = orderService.count(new LambdaQueryWrapper<LogisticsOrder>()
                .likeRight(LogisticsOrder::getOrderNo, "LG" + dateStr));
        String no = "LG" + dateStr + String.format("%04d", todayCount + 1);
        order.setOrderNo(no);
        order.setStatus("CREATED");

        if (order.getOriginStationId() != null && order.getDestStationId() != null) {
            try {
                com.lta.algorithm.DijkstraAlgorithm.RouteResult result =
                        routeOptimizeService.findShortestPath(order.getOriginStationId(), order.getDestStationId());
                if (result != null) {
                    order.setPlannedDistance(result.getTotalDistance());
                    order.setPlannedRoute(result.getPath().toString());
                    order.setEstimatedTime(LocalDateTime.now().plusMinutes(result.getTotalDuration()));
                    if (order.getFreightFee() == null) {
                        java.math.BigDecimal baseFee = result.getTotalFee();
                        java.math.BigDecimal weightFee = order.getWeight() != null
                                ? order.getWeight().multiply(new java.math.BigDecimal("0.5"))
                                : java.math.BigDecimal.ZERO;
                        order.setFreightFee(baseFee.add(weightFee).setScale(2, java.math.RoundingMode.HALF_UP));
                    }
                }
            } catch (Exception e) {
                // path planning is optional
            }
        }

        orderService.save(order);
        logStatus(order.getId(), null, "CREATED", "订单创建");
        return Result.ok(order);
    }

    @PutMapping
    public Result<?> update(@RequestBody LogisticsOrder order) {
        orderService.updateById(order);
        return Result.ok();
    }

    @PostMapping("/assign/{id}")
    public Result<?> assign(@PathVariable Long id,
                            @RequestParam Long driverId,
                            @RequestParam Long vehicleId) {
        LogisticsOrder order = orderService.getById(id);
        if (order == null) return Result.fail("订单不存在");
        if (!"CREATED".equals(order.getStatus())) return Result.fail("仅待分派状态可分派");

        String oldStatus = order.getStatus();
        order.setDriverId(driverId);
        order.setVehicleId(vehicleId);
        order.setDispatcherId(SecurityUtil.getCurrentUserId());
        order.setStatus("ASSIGNED");
        orderService.updateById(order);

        logStatus(id, oldStatus, "ASSIGNED", "分派司机和车辆");
        return Result.ok();
    }

    @PostMapping("/dispatch/{id}")
    public Result<?> dispatch(@PathVariable Long id) {
        LogisticsOrder order = orderService.getById(id);
        if (order == null) return Result.fail("订单不存在");
        if (!"ASSIGNED".equals(order.getStatus())) return Result.fail("仅已分派状态可发车");

        String oldStatus = order.getStatus();
        order.setStatus("DISPATCHED");
        orderService.updateById(order);

        if (order.getDriverId() != null) {
            Driver driver = driverService.getById(order.getDriverId());
            if (driver != null) { driver.setStatus("BUSY"); driverService.updateById(driver); }
        }
        if (order.getVehicleId() != null) {
            Vehicle vehicle = vehicleService.getById(order.getVehicleId());
            if (vehicle != null) { vehicle.setStatus("RUNNING"); vehicleService.updateById(vehicle); }
        }

        logStatus(id, oldStatus, "DISPATCHED", "调度发车");
        return Result.ok();
    }

    @PostMapping("/transit/{id}")
    public Result<?> transit(@PathVariable Long id) {
        return updateStatus(id, "IN_TRANSIT", "开始运输");
    }

    @PostMapping("/deliver/{id}")
    public Result<?> deliver(@PathVariable Long id) {
        return updateStatus(id, "DELIVERED", "已送达");
    }

    @PostMapping("/sign/{id}")
    public Result<?> sign(@PathVariable Long id) {
        LogisticsOrder order = orderService.getById(id);
        if (order == null) return Result.fail("订单不存在");

        String oldStatus = order.getStatus();
        order.setStatus("SIGNED");
        order.setActualTime(LocalDateTime.now());
        orderService.updateById(order);

        if (order.getDriverId() != null) {
            Driver driver = driverService.getById(order.getDriverId());
            if (driver != null) { driver.setStatus("FREE"); driverService.updateById(driver); }
        }
        if (order.getVehicleId() != null) {
            Vehicle vehicle = vehicleService.getById(order.getVehicleId());
            if (vehicle != null) { vehicle.setStatus("IDLE"); vehicleService.updateById(vehicle); }
        }

        logStatus(id, oldStatus, "SIGNED", "签收完成");

        // 签收后自动碳排放核算
        try {
            if (carbonService.count(new LambdaQueryWrapper<CarbonEmission>()
                    .eq(CarbonEmission::getOrderId, id)) == 0) {
                com.lta.algorithm.CarbonCalculator calculator = new com.lta.algorithm.CarbonCalculator();
                Vehicle v = order.getVehicleId() != null ? vehicleService.getById(order.getVehicleId()) : null;
                java.math.BigDecimal ef = v != null ? v.getEmissionFactor() : new java.math.BigDecimal("2.61");
                java.math.BigDecimal fc = v != null ? v.getFuelConsumption() : new java.math.BigDecimal("30");
                java.math.BigDecimal maxLoad = v != null ? v.getMaxLoad() : new java.math.BigDecimal("10");
                java.math.BigDecimal dist = order.getPlannedDistance() != null ? order.getPlannedDistance() : new java.math.BigDecimal("300");

                java.math.BigDecimal co2 = com.lta.algorithm.CarbonCalculator.calculate(dist, fc, ef, order.getWeight(), maxLoad);

                CarbonEmission emission = new CarbonEmission();
                emission.setOrderId(id);
                emission.setVehicleId(order.getVehicleId());
                emission.setDistance(dist);
                emission.setWeight(order.getWeight());
                emission.setEmissionFactor(ef);
                emission.setFuelConsumption(fc);
                emission.setCo2Emission(co2);

                if (order.getOriginStationId() != null && order.getDestStationId() != null) {
                    com.lta.algorithm.DijkstraAlgorithm.RouteResult shortest =
                            routeOptimizeService.findShortestPath(order.getOriginStationId(), order.getDestStationId());
                    if (shortest != null) {
                        java.math.BigDecimal optDist = shortest.getTotalDistance();
                        java.math.BigDecimal optCo2 = com.lta.algorithm.CarbonCalculator.calculate(optDist, fc, ef, order.getWeight(), maxLoad);
                        emission.setOptimizedDistance(optDist);
                        emission.setOptimizedEmission(optCo2);
                        emission.setCarbonReduction(co2.subtract(optCo2));
                        if (co2.compareTo(java.math.BigDecimal.ZERO) > 0) {
                            emission.setReductionRate(co2.subtract(optCo2).divide(co2, 4, java.math.RoundingMode.HALF_UP)
                                    .multiply(new java.math.BigDecimal("100")).setScale(2, java.math.RoundingMode.HALF_UP));
                        }
                    }
                }
                carbonService.save(emission);
            }
        } catch (Exception e) {
            // carbon calculation failure should not block signing
        }

        return Result.ok();
    }

    @PostMapping("/cancel/{id}")
    public Result<?> cancel(@PathVariable Long id) {
        return updateStatus(id, "CANCELLED", "订单取消");
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        LogisticsOrder order = orderService.getById(id);
        List<OrderStatusLog> logs = statusLogService.list(
                new LambdaQueryWrapper<OrderStatusLog>()
                        .eq(OrderStatusLog::getOrderId, id)
                        .orderByAsc(OrderStatusLog::getCreateTime));

        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("statusLogs", logs);

        if (order != null) {
            if (order.getOriginStationId() != null) {
                result.put("originStation", stationService.getById(order.getOriginStationId()));
            }
            if (order.getDestStationId() != null) {
                result.put("destStation", stationService.getById(order.getDestStationId()));
            }
            if (order.getDriverId() != null) {
                result.put("driver", driverService.getById(order.getDriverId()));
            }
            if (order.getVehicleId() != null) {
                result.put("vehicle", vehicleService.getById(order.getVehicleId()));
            }
        }

        return Result.ok(result);
    }

    @GetMapping("/stats")
    public Result<?> stats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", orderService.count());
        stats.put("created", orderService.count(new LambdaQueryWrapper<LogisticsOrder>().eq(LogisticsOrder::getStatus, "CREATED")));
        stats.put("inTransit", orderService.count(new LambdaQueryWrapper<LogisticsOrder>().eq(LogisticsOrder::getStatus, "IN_TRANSIT")));
        stats.put("signed", orderService.count(new LambdaQueryWrapper<LogisticsOrder>().eq(LogisticsOrder::getStatus, "SIGNED")));
        return Result.ok(stats);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        LogisticsOrder order = orderService.getById(id);
        if (order != null && "IN_TRANSIT".equals(order.getStatus())) {
            return Result.fail("运输中的订单不能删除");
        }
        orderService.removeById(id);
        return Result.ok();
    }

    private Result<?> updateStatus(Long id, String newStatus, String remark) {
        LogisticsOrder order = orderService.getById(id);
        if (order == null) return Result.fail("订单不存在");
        String oldStatus = order.getStatus();
        order.setStatus(newStatus);
        orderService.updateById(order);
        logStatus(id, oldStatus, newStatus, remark);
        return Result.ok();
    }

    private void logStatus(Long orderId, String from, String to, String remark) {
        OrderStatusLog log = new OrderStatusLog();
        log.setOrderId(orderId);
        log.setFromStatus(from);
        log.setToStatus(to);
        log.setOperatorId(SecurityUtil.getCurrentUserId());
        log.setRemark(remark);
        statusLogService.save(log);
    }
}

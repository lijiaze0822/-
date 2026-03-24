package com.lta.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lta.entity.*;
import com.lta.service.*;
import com.lta.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据看板控制器 - 运营数据概览、图表统计、司机工作量与车辆利用率分析
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final LogisticsOrderService orderService;
    private final StationService stationService;
    private final VehicleService vehicleService;
    private final DriverService driverService;
    private final CarbonEmissionService carbonService;
    private final WarningRecordService warningService;

    @GetMapping("/overview")
    public Result<?> overview() {
        Map<String, Object> data = new HashMap<>();

        data.put("totalOrders", orderService.count());
        data.put("inTransitOrders", orderService.count(new LambdaQueryWrapper<LogisticsOrder>()
                .in(LogisticsOrder::getStatus, "DISPATCHED", "IN_TRANSIT")));
        data.put("completedOrders", orderService.count(new LambdaQueryWrapper<LogisticsOrder>()
                .eq(LogisticsOrder::getStatus, "SIGNED")));

        data.put("totalStations", stationService.count());
        data.put("totalVehicles", vehicleService.count());
        data.put("idleVehicles", vehicleService.count(new LambdaQueryWrapper<Vehicle>().eq(Vehicle::getStatus, "IDLE")));
        data.put("totalDrivers", driverService.count());
        data.put("freeDrivers", driverService.count(new LambdaQueryWrapper<Driver>().eq(Driver::getStatus, "FREE")));

        List<CarbonEmission> emissions = carbonService.list();
        BigDecimal totalCo2 = emissions.stream().map(CarbonEmission::getCo2Emission)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalReduction = emissions.stream()
                .filter(c -> c.getCarbonReduction() != null)
                .map(CarbonEmission::getCarbonReduction)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("totalCo2", totalCo2.setScale(2, RoundingMode.HALF_UP));
        data.put("totalReduction", totalReduction.setScale(2, RoundingMode.HALF_UP));

        long unhandledWarnings = warningService.count(new LambdaQueryWrapper<WarningRecord>()
                .eq(WarningRecord::getHandled, 0));
        data.put("unhandledWarnings", unhandledWarnings);

        List<LogisticsOrder> allOrders = orderService.list();
        BigDecimal totalFreight = allOrders.stream()
                .filter(o -> o.getFreightFee() != null)
                .map(LogisticsOrder::getFreightFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("totalFreight", totalFreight.setScale(2, RoundingMode.HALF_UP));

        data.put("todayOrders", orderService.count(new LambdaQueryWrapper<LogisticsOrder>()
                .ge(LogisticsOrder::getCreateTime, java.time.LocalDate.now().atStartOfDay())));

        return Result.ok(data);
    }

    @GetMapping("/order-status")
    public Result<?> orderStatus() {
        List<Map<String, Object>> result = new ArrayList<>();
        String[] statuses = {"CREATED", "ASSIGNED", "DISPATCHED", "IN_TRANSIT", "DELIVERED", "SIGNED", "CANCELLED"};
        String[] labels = {"待分派", "已分派", "已发车", "运输中", "已送达", "已签收", "已取消"};
        for (int i = 0; i < statuses.length; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", labels[i]);
            item.put("value", orderService.count(new LambdaQueryWrapper<LogisticsOrder>()
                    .eq(LogisticsOrder::getStatus, statuses[i])));
            result.add(item);
        }
        return Result.ok(result);
    }

    @GetMapping("/station-map")
    public Result<?> stationMap() {
        List<Station> stations = stationService.list(new LambdaQueryWrapper<Station>().eq(Station::getStatus, 1));
        return Result.ok(stations);
    }

    @GetMapping("/carbon-trend")
    public Result<?> carbonTrend() {
        List<CarbonEmission> list = carbonService.list(new LambdaQueryWrapper<CarbonEmission>()
                .orderByAsc(CarbonEmission::getCreateTime));

        List<Map<String, Object>> trend = new ArrayList<>();
        for (CarbonEmission e : list) {
            Map<String, Object> item = new HashMap<>();
            item.put("time", e.getCreateTime());
            item.put("emission", e.getCo2Emission());
            item.put("optimized", e.getOptimizedEmission());
            item.put("reduction", e.getCarbonReduction());
            trend.add(item);
        }
        return Result.ok(trend);
    }

    @GetMapping("/vehicle-status")
    public Result<?> vehicleStatus() {
        List<Map<String, Object>> result = new ArrayList<>();
        String[] statuses = {"IDLE", "RUNNING", "REPAIR"};
        String[] labels = {"空闲", "运输中", "维修中"};
        for (int i = 0; i < statuses.length; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", labels[i]);
            item.put("value", vehicleService.count(new LambdaQueryWrapper<Vehicle>().eq(Vehicle::getStatus, statuses[i])));
            result.add(item);
        }
        return Result.ok(result);
    }

    @GetMapping("/recent-orders")
    public Result<?> recentOrders() {
        List<LogisticsOrder> orders = orderService.list(new LambdaQueryWrapper<LogisticsOrder>()
                .orderByDesc(LogisticsOrder::getCreateTime)
                .last("LIMIT 5"));
        return Result.ok(orders);
    }

    @GetMapping("/driver-stats")
    public Result<?> driverStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", driverService.count());
        stats.put("free", driverService.count(new LambdaQueryWrapper<Driver>().eq(Driver::getStatus, "FREE")));
        stats.put("busy", driverService.count(new LambdaQueryWrapper<Driver>().eq(Driver::getStatus, "BUSY")));
        stats.put("off", driverService.count(new LambdaQueryWrapper<Driver>().eq(Driver::getStatus, "OFF")));
        return Result.ok(stats);
    }

    @GetMapping("/driver-workload")
    public Result<?> driverWorkload() {
        List<Driver> drivers = driverService.list();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Driver d : drivers) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", d.getName());
            item.put("completedOrders", orderService.count(new LambdaQueryWrapper<LogisticsOrder>()
                    .eq(LogisticsOrder::getDriverId, d.getId())
                    .eq(LogisticsOrder::getStatus, "SIGNED")));
            item.put("totalOrders", orderService.count(new LambdaQueryWrapper<LogisticsOrder>()
                    .eq(LogisticsOrder::getDriverId, d.getId())));
            result.add(item);
        }
        return Result.ok(result);
    }

    @GetMapping("/vehicle-utilization")
    public Result<?> vehicleUtilization() {
        List<Vehicle> vehicles = vehicleService.list();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Vehicle v : vehicles) {
            Map<String, Object> item = new HashMap<>();
            item.put("plateNumber", v.getPlateNumber());
            item.put("type", v.getType());
            long total = orderService.count(new LambdaQueryWrapper<LogisticsOrder>()
                    .eq(LogisticsOrder::getVehicleId, v.getId()));
            long completed = orderService.count(new LambdaQueryWrapper<LogisticsOrder>()
                    .eq(LogisticsOrder::getVehicleId, v.getId())
                    .eq(LogisticsOrder::getStatus, "SIGNED"));
            item.put("totalTrips", total);
            item.put("completedTrips", completed);
            item.put("status", v.getStatus());
            result.add(item);
        }
        return Result.ok(result);
    }
}

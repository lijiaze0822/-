package com.lta.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lta.entity.LogisticsOrder;
import com.lta.entity.Vehicle;
import com.lta.entity.WarningRecord;
import com.lta.service.LogisticsOrderService;
import com.lta.service.VehicleService;
import com.lta.service.WarningRecordService;
import com.lta.util.SecurityUtil;
import com.lta.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * 异常预警控制器 - 运输超时、载重超标、库存不足预警扫描与处理
 */
@RestController
@RequestMapping("/api/warning")
@RequiredArgsConstructor
public class WarningController {

    private final WarningRecordService warningService;
    private final LogisticsOrderService orderService;
    private final VehicleService vehicleService;

    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") int current,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String type,
                          @RequestParam(required = false) Integer handled) {
        LambdaQueryWrapper<WarningRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(type), WarningRecord::getType, type);
        wrapper.eq(handled != null, WarningRecord::getHandled, handled);
        wrapper.orderByDesc(WarningRecord::getCreateTime);
        return Result.ok(warningService.page(new Page<>(current, size), wrapper));
    }

    @PostMapping("/handle/{id}")
    public Result<?> handle(@PathVariable Long id, @RequestParam(required = false) String remark) {
        WarningRecord record = warningService.getById(id);
        if (record == null) return Result.fail("预警记录不存在");
        record.setHandled(1);
        record.setHandlerId(SecurityUtil.getCurrentUserId());
        record.setHandleTime(LocalDateTime.now());
        record.setHandleRemark(remark);
        warningService.updateById(record);
        return Result.ok();
    }

    @PostMapping("/scan")
    public Result<?> scan() {
        List<WarningRecord> newWarnings = new ArrayList<>();

        List<LogisticsOrder> transitOrders = orderService.list(new LambdaQueryWrapper<LogisticsOrder>()
                .in(LogisticsOrder::getStatus, "DISPATCHED", "IN_TRANSIT"));
        for (LogisticsOrder order : transitOrders) {
            if (order.getEstimatedTime() != null && LocalDateTime.now().isAfter(order.getEstimatedTime())) {
                long hours = ChronoUnit.HOURS.between(order.getEstimatedTime(), LocalDateTime.now());
                boolean exists = warningService.count(new LambdaQueryWrapper<WarningRecord>()
                        .eq(WarningRecord::getRelatedId, order.getId())
                        .eq(WarningRecord::getType, "TIMEOUT")
                        .eq(WarningRecord::getHandled, 0)) > 0;
                if (!exists) {
                    WarningRecord w = new WarningRecord();
                    w.setType("TIMEOUT");
                    w.setLevel(hours > 24 ? "DANGER" : "WARN");
                    w.setTitle("运输超时预警 - " + order.getOrderNo());
                    w.setContent("订单" + order.getOrderNo() + "已超过预计送达时间" + hours + "小时");
                    w.setRelatedId(order.getId());
                    w.setRelatedType("ORDER");
                    newWarnings.add(w);
                }
            }

            if (order.getWeight() != null && order.getVehicleId() != null) {
                Vehicle v = vehicleService.getById(order.getVehicleId());
                if (v != null && v.getMaxLoad() != null && order.getWeight().compareTo(v.getMaxLoad().multiply(new java.math.BigDecimal("1000"))) > 0) {
                    boolean exists = warningService.count(new LambdaQueryWrapper<WarningRecord>()
                            .eq(WarningRecord::getRelatedId, order.getId())
                            .eq(WarningRecord::getType, "OVERWEIGHT")
                            .eq(WarningRecord::getHandled, 0)) > 0;
                    if (!exists) {
                        WarningRecord w = new WarningRecord();
                        w.setType("OVERWEIGHT");
                        w.setLevel("DANGER");
                        w.setTitle("载重超标预警 - " + order.getOrderNo());
                        w.setContent("订单货物重量" + order.getWeight() + "kg超过车辆最大载重" + v.getMaxLoad() + "吨");
                        w.setRelatedId(order.getId());
                        w.setRelatedType("ORDER");
                        newWarnings.add(w);
                    }
                }
            }
        }

        if (!newWarnings.isEmpty()) {
            warningService.saveBatch(newWarnings);
        }
        return Result.ok(newWarnings.size());
    }
}

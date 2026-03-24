package com.lta.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lta.entity.Inventory;
import com.lta.entity.InventoryLog;
import com.lta.entity.WarningRecord;
import com.lta.service.InventoryService;
import com.lta.service.InventoryLogService;
import com.lta.service.WarningRecordService;
import com.lta.util.SecurityUtil;
import com.lta.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 库存管理控制器 - 仓库库存CRUD、出库扣减、库存预警与变动日志
 */
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final WarningRecordService warningService;
    private final InventoryLogService inventoryLogService;

    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") int current,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) Long stationId) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(StringUtils.hasText(keyword), w ->
                w.like(Inventory::getGoodsName, keyword).or().like(Inventory::getGoodsCode, keyword));
        wrapper.eq(stationId != null, Inventory::getStationId, stationId);
        wrapper.orderByDesc(Inventory::getUpdateTime);
        return Result.ok(inventoryService.page(new Page<>(current, size), wrapper));
    }

    @PostMapping
    public Result<?> add(@RequestBody Inventory inventory) {
        inventoryService.save(inventory);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody Inventory inventory) {
        inventoryService.updateById(inventory);
        checkStockWarning(inventory);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        inventoryService.removeById(id);
        return Result.ok();
    }

    @PostMapping("/deduct/{id}")
    public Result<?> deduct(@PathVariable Long id, @RequestParam int quantity) {
        Inventory inv = inventoryService.getById(id);
        if (inv == null) return Result.fail("库存记录不存在");
        if (inv.getQuantity() < quantity) return Result.fail("库存不足");
        int before = inv.getQuantity();
        inv.setQuantity(before - quantity);
        inventoryService.updateById(inv);

        InventoryLog log = new InventoryLog();
        log.setInventoryId(id);
        log.setGoodsName(inv.getGoodsName());
        log.setOperationType("OUT");
        log.setQuantity(quantity);
        log.setBeforeQuantity(before);
        log.setAfterQuantity(inv.getQuantity());
        log.setOperatorId(SecurityUtil.getCurrentUserId());
        log.setRemark("库存出库");
        inventoryLogService.save(log);

        checkStockWarning(inv);
        return Result.ok(inv);
    }

    @GetMapping("/logs/{inventoryId}")
    public Result<?> getLogs(@PathVariable Long inventoryId) {
        return Result.ok(inventoryLogService.list(new LambdaQueryWrapper<InventoryLog>()
                .eq(InventoryLog::getInventoryId, inventoryId)
                .orderByDesc(InventoryLog::getCreateTime)));
    }

    @PostMapping("/check-warning")
    public Result<?> checkAllWarnings() {
        List<Inventory> all = inventoryService.list();
        List<WarningRecord> warnings = new ArrayList<>();
        for (Inventory inv : all) {
            if (inv.getQuantity() <= inv.getWarnThreshold()) {
                boolean exists = warningService.count(new LambdaQueryWrapper<WarningRecord>()
                        .eq(WarningRecord::getRelatedId, inv.getId())
                        .eq(WarningRecord::getType, "LOW_STOCK")
                        .eq(WarningRecord::getHandled, 0)) > 0;
                if (!exists) {
                    WarningRecord w = new WarningRecord();
                    w.setType("LOW_STOCK");
                    w.setLevel(inv.getQuantity() <= inv.getWarnThreshold() / 2 ? "DANGER" : "WARN");
                    w.setTitle("库存不足预警 - " + inv.getGoodsName());
                    w.setContent(inv.getGoodsName() + "当前库存" + inv.getQuantity() + inv.getUnit() + "，低于预警阈值" + inv.getWarnThreshold());
                    w.setRelatedId(inv.getId());
                    w.setRelatedType("INVENTORY");
                    warnings.add(w);
                }
            }
        }
        if (!warnings.isEmpty()) warningService.saveBatch(warnings);
        return Result.ok(warnings.size());
    }

    private void checkStockWarning(Inventory inv) {
        if (inv.getQuantity() != null && inv.getWarnThreshold() != null
                && inv.getQuantity() <= inv.getWarnThreshold()) {
            boolean exists = warningService.count(new LambdaQueryWrapper<WarningRecord>()
                    .eq(WarningRecord::getRelatedId, inv.getId())
                    .eq(WarningRecord::getType, "LOW_STOCK")
                    .eq(WarningRecord::getHandled, 0)) > 0;
            if (!exists) {
                WarningRecord w = new WarningRecord();
                w.setType("LOW_STOCK");
                w.setLevel(inv.getQuantity() <= inv.getWarnThreshold() / 2 ? "DANGER" : "WARN");
                w.setTitle("库存不足预警 - " + inv.getGoodsName());
                w.setContent(inv.getGoodsName() + "当前库存" + inv.getQuantity() + inv.getUnit() + "，低于预警阈值" + inv.getWarnThreshold());
                w.setRelatedId(inv.getId());
                w.setRelatedType("INVENTORY");
                warningService.save(w);
            }
        }
    }
}

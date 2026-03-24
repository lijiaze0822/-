package com.lta.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lta.entity.Vehicle;
import com.lta.service.VehicleService;
import com.lta.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vehicle")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") int current,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) String status) {
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(keyword), Vehicle::getPlateNumber, keyword);
        wrapper.eq(StringUtils.hasText(status), Vehicle::getStatus, status);
        wrapper.orderByDesc(Vehicle::getCreateTime);
        return Result.ok(vehicleService.page(new Page<>(current, size), wrapper));
    }

    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) String status) {
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(status), Vehicle::getStatus, status);
        return Result.ok(vehicleService.list(wrapper));
    }

    @PostMapping
    public Result<?> add(@RequestBody Vehicle vehicle) {
        vehicleService.save(vehicle);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody Vehicle vehicle) {
        vehicleService.updateById(vehicle);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Vehicle v = vehicleService.getById(id);
        if (v != null && "RUNNING".equals(v.getStatus())) {
            return Result.fail("运输中的车辆不能删除");
        }
        vehicleService.removeById(id);
        return Result.ok();
    }
}

package com.lta.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lta.entity.Driver;
import com.lta.service.DriverService;
import com.lta.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/driver")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") int current,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) String status) {
        LambdaQueryWrapper<Driver> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(StringUtils.hasText(keyword), w ->
                w.like(Driver::getName, keyword).or().like(Driver::getPhone, keyword));
        wrapper.eq(StringUtils.hasText(status), Driver::getStatus, status);
        wrapper.orderByDesc(Driver::getCreateTime);
        return Result.ok(driverService.page(new Page<>(current, size), wrapper));
    }

    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) String status) {
        LambdaQueryWrapper<Driver> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(status), Driver::getStatus, status);
        return Result.ok(driverService.list(wrapper));
    }

    @PostMapping
    public Result<?> add(@RequestBody Driver driver) {
        driverService.save(driver);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody Driver driver) {
        driverService.updateById(driver);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Driver d = driverService.getById(id);
        if (d != null && "BUSY".equals(d.getStatus())) {
            return Result.fail("运输中的司机不能删除");
        }
        driverService.removeById(id);
        return Result.ok();
    }
}

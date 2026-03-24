package com.lta.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lta.entity.Station;
import com.lta.service.StationService;
import com.lta.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/station")
@RequiredArgsConstructor
public class StationController {

    private final StationService stationService;

    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") int current,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) String type) {
        LambdaQueryWrapper<Station> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(StringUtils.hasText(keyword), w ->
                w.like(Station::getName, keyword).or().like(Station::getCode, keyword));
        wrapper.eq(StringUtils.hasText(type), Station::getType, type);
        wrapper.orderByDesc(Station::getCreateTime);
        return Result.ok(stationService.page(new Page<>(current, size), wrapper));
    }

    @GetMapping("/list")
    public Result<?> list() {
        return Result.ok(stationService.list(new LambdaQueryWrapper<Station>()
                .eq(Station::getStatus, 1).orderByAsc(Station::getName)));
    }

    @PostMapping
    public Result<?> add(@RequestBody Station station) {
        stationService.save(station);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody Station station) {
        stationService.updateById(station);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        stationService.removeById(id);
        return Result.ok();
    }

    @GetMapping("/count")
    public Result<?> count() {
        return Result.ok(stationService.count());
    }

    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        return Result.ok(stationService.getById(id));
    }
}

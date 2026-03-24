package com.lta.controller;

import com.lta.entity.LogisticsOrder;
import com.lta.service.LogisticsOrderService;
import com.lta.service.RouteOptimizeService;
import com.lta.algorithm.DijkstraAlgorithm;
import com.lta.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/test-data")
@RequiredArgsConstructor
public class TestDataController {

    private final LogisticsOrderService orderService;
    private final RouteOptimizeService routeOptimizeService;

    private static final String[] NAMES = {"张三", "李四", "王五", "赵六", "孙七", "周八", "吴九", "郑十", "陈明", "林华"};
    private static final String[] ADDRESSES = {
        "北京市朝阳区建国路88号", "天津市滨海新区开发大道100号", "石家庄市长安区中山路200号",
        "济南市历下区泉城路55号", "郑州市金水区花园路66号", "太原市迎泽区迎泽大街77号"
    };
    private static final Long[] STATION_IDS = {1L, 2L, 3L, 4L, 5L, 6L};

    @PostMapping("/generate-orders")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> generateOrders(@RequestParam(defaultValue = "10") int count) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        int created = 0;

        for (int i = 0; i < count; i++) {
            LogisticsOrder order = new LogisticsOrder();
            String no = "LG" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                    + String.format("%04d", rnd.nextInt(10000));
            order.setOrderNo(no);

            int si = rnd.nextInt(NAMES.length);
            int ri = rnd.nextInt(NAMES.length);
            order.setSenderName(NAMES[si]);
            order.setSenderPhone("138" + String.format("%08d", rnd.nextInt(100000000)));
            order.setSenderAddress(ADDRESSES[rnd.nextInt(ADDRESSES.length)]);
            order.setReceiverName(NAMES[ri]);
            order.setReceiverPhone("139" + String.format("%08d", rnd.nextInt(100000000)));
            order.setReceiverAddress(ADDRESSES[rnd.nextInt(ADDRESSES.length)]);
            order.setWeight(new BigDecimal(rnd.nextInt(50, 5000)));
            order.setGoodsDesc("测试货物-" + (i + 1));

            int oi = rnd.nextInt(STATION_IDS.length);
            int di = rnd.nextInt(STATION_IDS.length);
            while (di == oi) di = rnd.nextInt(STATION_IDS.length);
            order.setOriginStationId(STATION_IDS[oi]);
            order.setDestStationId(STATION_IDS[di]);
            order.setStatus("CREATED");

            try {
                DijkstraAlgorithm.RouteResult result = routeOptimizeService.findShortestPath(STATION_IDS[oi], STATION_IDS[di]);
                if (result != null) {
                    order.setPlannedDistance(result.getTotalDistance());
                    order.setPlannedRoute(result.getPath().toString());
                    order.setEstimatedTime(LocalDateTime.now().plusMinutes(result.getTotalDuration()));
                    order.setFreightFee(result.getTotalFee().add(new BigDecimal(rnd.nextInt(50, 200))));
                }
            } catch (Exception e) {
                order.setPlannedDistance(new BigDecimal(rnd.nextInt(100, 600)));
                order.setFreightFee(new BigDecimal(rnd.nextInt(100, 500)));
            }

            orderService.save(order);
            created++;
        }
        return Result.ok(created);
    }
}

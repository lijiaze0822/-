package com.lta.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lta.entity.LogisticsOrder;
import com.lta.service.LogisticsOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
public class ExportController {

    private final LogisticsOrderService orderService;

    @GetMapping("/orders")
    public void exportOrders(@RequestParam(required = false) String status,
                             HttpServletResponse response) throws IOException {
        LambdaQueryWrapper<LogisticsOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(LogisticsOrder::getStatus, status);
        }
        wrapper.orderByDesc(LogisticsOrder::getCreateTime);
        List<LogisticsOrder> orders = orderService.list(wrapper);

        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition",
                "attachment;filename=" + URLEncoder.encode("订单数据.csv", StandardCharsets.UTF_8));
        response.setCharacterEncoding("UTF-8");

        PrintWriter writer = response.getWriter();
        writer.write('\ufeff');
        writer.println("订单编号,寄件人,寄件电话,寄件地址,收件人,收件电话,收件地址,重量(kg),状态,规划距离(km),运费(元),创建时间");

        for (LogisticsOrder o : orders) {
            writer.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s%n",
                    safe(o.getOrderNo()), safe(o.getSenderName()), safe(o.getSenderPhone()),
                    csvEscape(o.getSenderAddress()), safe(o.getReceiverName()), safe(o.getReceiverPhone()),
                    csvEscape(o.getReceiverAddress()), o.getWeight(),
                    statusLabel(o.getStatus()), o.getPlannedDistance(), o.getFreightFee(), o.getCreateTime());
        }
        writer.flush();
    }

    private String safe(Object val) {
        return val != null ? val.toString() : "";
    }

    private String csvEscape(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }

    private String statusLabel(String status) {
        if (status == null) return "";
        switch (status) {
            case "CREATED": return "待分派";
            case "ASSIGNED": return "已分派";
            case "DISPATCHED": return "已发车";
            case "IN_TRANSIT": return "运输中";
            case "DELIVERED": return "已送达";
            case "SIGNED": return "已签收";
            case "CANCELLED": return "已取消";
            default: return status;
        }
    }
}

package com.lta.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("route_segment")
public class RouteSegment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long startStationId;
    private Long endStationId;
    private BigDecimal distance;
    private BigDecimal tollFee;
    private Integer duration;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

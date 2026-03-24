package com.lta.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("logistics_order")
public class LogisticsOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private String senderName;
    private String senderPhone;
    private String senderAddress;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private BigDecimal weight;
    private BigDecimal volume;
    private String goodsDesc;
    private Long originStationId;
    private Long destStationId;
    private String status;
    private Long dispatcherId;
    private Long driverId;
    private Long vehicleId;
    private BigDecimal plannedDistance;
    private BigDecimal actualDistance;
    private String plannedRoute;
    private BigDecimal freightFee;
    private LocalDateTime estimatedTime;
    private LocalDateTime actualTime;
    private String remark;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

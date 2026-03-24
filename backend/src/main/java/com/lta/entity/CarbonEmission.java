package com.lta.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("carbon_emission")
public class CarbonEmission {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long vehicleId;
    private BigDecimal distance;
    private BigDecimal weight;
    private BigDecimal emissionFactor;
    private BigDecimal fuelConsumption;
    private BigDecimal co2Emission;
    private BigDecimal optimizedDistance;
    private BigDecimal optimizedEmission;
    private BigDecimal carbonReduction;
    private BigDecimal reductionRate;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

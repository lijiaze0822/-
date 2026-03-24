package com.lta.dto;

import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;

@Data
public class OrderDTO {
    @NotBlank(message = "寄件人不能为空")
    private String senderName;

    @NotBlank(message = "寄件人电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String senderPhone;

    @NotBlank(message = "寄件地址不能为空")
    private String senderAddress;

    @NotBlank(message = "收件人不能为空")
    private String receiverName;

    @NotBlank(message = "收件人电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String receiverPhone;

    @NotBlank(message = "收件地址不能为空")
    private String receiverAddress;

    @NotNull(message = "货物重量不能为空")
    @DecimalMin(value = "0.01", message = "重量必须大于0")
    private BigDecimal weight;

    private BigDecimal volume;
    private String goodsDesc;
    private Long originStationId;
    private Long destStationId;
    private BigDecimal freightFee;
    private String remark;
}

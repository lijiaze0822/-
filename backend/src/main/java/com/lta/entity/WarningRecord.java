package com.lta.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("warning_record")
public class WarningRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String type;
    private String level;
    private String title;
    private String content;
    private Long relatedId;
    private String relatedType;
    private Integer handled;
    private Long handlerId;
    private LocalDateTime handleTime;
    private String handleRemark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

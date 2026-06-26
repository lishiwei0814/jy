package com.aquaculture.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("alert_record")
public class AlertRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long pondId;
    private String pondName;
    private String indicator;       // 指标名称
    private BigDecimal actualValue; // 实际值
    private BigDecimal threshold;   // 阈值
    private Integer level;          // 预警级别
    private String message;         // 预警消息
    private String status;          // pending, confirmed, resolved
    private Long handlerId;         // 处理人ID
    private String handlerName;     // 处理人姓名
    private String remark;          // 处理备注
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
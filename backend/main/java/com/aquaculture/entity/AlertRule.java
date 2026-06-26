package com.aquaculture.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("alert_rule")
public class AlertRule {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long pondId;           // 关联塘口，0表示全局规则
    private String indicator;      // 指标: dissolvedOxygen, ph, temperature, ammoniaNitrogen, nitrite
    private String operator;       // 操作符: gt(大于), lt(小于), between(区间)
    private BigDecimal minValue;   // 最小值
    private BigDecimal maxValue;   // 最大值
    private Integer level;         // 预警级别: 1-提示 2-警告 3-严重
    private String message;        // 预警消息模板
    private Integer enabled;       // 是否启用: 0-禁用 1-启用
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

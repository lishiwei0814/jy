
// DailyLog.java
package com.aquaculture.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("daily_log")
public class DailyLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long pondId;
    private LocalDate logDate;
    private String weather;        // 天气状况
    private Integer temperature;   // 气温℃
    private String feedStatus;     // 投喂情况
    private String fishStatus;     // 鱼群活动情况
    private String waterColor;     // 水色
    private String equipmentStatus;// 设备运行情况
    private String remark;
    private String operator;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
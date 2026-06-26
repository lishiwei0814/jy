
// DeviceLog.java
package com.aquaculture.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("device_log")
public class DeviceLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long deviceId;
    private String deviceName;
    private String action;         // start, stop, restart, adjust
    private String operator;
    private String status;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
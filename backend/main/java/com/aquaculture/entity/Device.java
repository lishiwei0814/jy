// Device.java
package com.aquaculture.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("device")
public class Device {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long pondId;
    private String deviceName;
    private String deviceType;     // aerator, feeder, pump, valve
    private String brand;
    private String model;
    private String ipAddress;
    private Integer port;
    private String status;         // online, offline, running, stopped, fault
    private Integer isEnabled;     // 0-禁用 1-启用
    private LocalDateTime lastOnlineTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

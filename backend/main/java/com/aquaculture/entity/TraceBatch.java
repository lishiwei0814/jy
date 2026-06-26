// TraceBatch.java - 追溯批次
package com.aquaculture.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("trace_batch")
public class TraceBatch {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String batchCode;        // 追溯码
    private Long pondId;
    private String pondName;
    private String species;          // 品种
    private Integer initialQuantity; // 初始数量
    private Integer currentQuantity; // 当前数量
    private LocalDate stockDate;     // 投放日期
    private LocalDate harvestDate;   // 收获日期
    private String status;           // growing, harvested, sold
    private String qualityGrade;     // 品质等级
    private String certificate;      // 认证信息
    private String qrCode;           // 二维码图片路径
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

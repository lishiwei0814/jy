// ProductionRecord.java
package com.aquaculture.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("production_record")
public class ProductionRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long pondId;
    private String recordType;     // feed, medicine, seed, harvest, daily
    private String category;       // 具体分类：饲料品牌、药品名称等
    private BigDecimal quantity;
    private String unit;
    private BigDecimal cost;
    private String operator;
    private String remark;
    private LocalDate recordDate;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

package com.aquaculture.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pond")
public class Pond {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String location;
    private BigDecimal area;  // 面积（亩）
    private BigDecimal depth; // 水深（米）
    private String species;   // 养殖品种
    private Integer stockQuantity; // 投放数量
    private LocalDateTime stockDate; // 投放日期
    private Integer status;  // 0-空闲 1-养殖中
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

package com.aquaculture.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("water_quality")
public class WaterQuality {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long pondId;
    private BigDecimal dissolvedOxygen;  // 溶解氧 mg/L
    private BigDecimal ph;
    private BigDecimal temperature;      // 水温 ℃
    private BigDecimal ammoniaNitrogen;  // 氨氮 mg/L
    private BigDecimal nitrite;          // 亚硝酸盐 mg/L
    private BigDecimal turbidity;        // 浊度 NTU
    private Integer status;              // 0-正常 1-预警 2-超标
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
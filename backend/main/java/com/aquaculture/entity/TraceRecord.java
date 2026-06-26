
// TraceRecord.java - 追溯记录
package com.aquaculture.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("trace_record")
public class TraceRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String batchCode;
    private String stage;            // stock, feeding, medicine, water, harvest, transport, sale
    private String stageName;        // 阶段名称
    private String content;          // 记录内容
    private String operator;
    private String attachment;       // 附件图片
    private LocalDateTime recordTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
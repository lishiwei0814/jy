// TraceService.java
package com.aquaculture.service;

import com.aquaculture.entity.TraceBatch;
import com.aquaculture.entity.TraceRecord;
import com.aquaculture.mapper.TraceBatchMapper;
import com.aquaculture.mapper.TraceRecordMapper;
import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class TraceService {

    @Autowired
    private TraceBatchMapper traceBatchMapper;

    @Autowired
    private TraceRecordMapper traceRecordMapper;

    /**
     * 生成追溯批次
     */
    @Transactional
    public TraceBatch createBatch(TraceBatch batch) {
        // 生成追溯码: TR + 日期 + 随机8位
        String dateStr = LocalDate.now().toString().replace("-", "");
        String randomStr = IdUtil.fastSimpleUUID().substring(0, 8).toUpperCase();
        batch.setBatchCode("TR" + dateStr + randomStr);
        batch.setStatus("growing");
        traceBatchMapper.insert(batch);

        // 添加初始记录
        int qty = batch.getInitialQuantity() != null ? batch.getInitialQuantity() : 0;
        addTraceRecord(batch.getBatchCode(), "stock", "投放苗种",
                String.format("投放%s苗种%d尾，预计收获日期: %s",
                        batch.getSpecies(), qty, batch.getHarvestDate()),
                "系统");

        log.info("创建追溯批次: {}", batch.getBatchCode());
        return batch;
    }

    /**
     * 添加追溯记录
     */
    @Transactional
    public boolean addTraceRecord(String batchCode, String stage, String stageName,
                                  String content, String operator) {
        TraceRecord record = new TraceRecord();
        record.setBatchCode(batchCode);
        record.setStage(stage);
        record.setStageName(stageName);
        record.setContent(content);
        record.setOperator(operator);
        record.setRecordTime(LocalDateTime.now());
        return traceRecordMapper.insert(record) > 0;
    }

    /**
     * 批量添加追溯记录（用于投喂、用药等）
     */
    @Transactional
    public boolean addTraceRecords(String batchCode, List<TraceRecord> records) {
        for (TraceRecord record : records) {
            record.setBatchCode(batchCode);
            record.setRecordTime(LocalDateTime.now());
        }
        for (TraceRecord record : records) {
            traceRecordMapper.insert(record);
        }
        return true;
    }

    /**
     * 根据追溯码查询完整溯源信息
     */
    public Map<String, Object> getTraceInfo(String batchCode) {
        TraceBatch batch = traceBatchMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<TraceBatch>()
                        .eq("batch_code", batchCode)
        );

        if (batch == null) {
            return null;
        }

        List<TraceRecord> records = traceRecordMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<TraceRecord>()
                        .eq("batch_code", batchCode)
                        .orderByAsc("record_time")
        );

        // 生成追溯时间线
        List<Map<String, Object>> timeline = records.stream().map(r -> {
            Map<String, Object> item = new HashMap<>();
            item.put("time", r.getRecordTime());
            item.put("stage", r.getStageName());
            item.put("content", r.getContent());
            item.put("operator", r.getOperator());
            return item;
        }).toList();

        Map<String, Object> result = new HashMap<>();
        result.put("batch", batch);
        result.put("timeline", timeline);
        result.put("totalRecords", records.size());

        // 生成二维码内容（实际应生成二维码图片）
        String qrContent = "http://yourdomain.com/trace/" + batchCode;
        result.put("qrContent", qrContent);

        return result;
    }

    /**
     * 获取批次列表
     */
    public List<TraceBatch> getBatchList(String status, Long pondId) {
        return traceBatchMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<TraceBatch>()
                        .eq(status != null && !status.isEmpty(), "status", status)
                        .eq(pondId != null && pondId > 0, "pond_id", pondId)
                        .orderByDesc("create_time")
        );
    }

    /**
     * 更新批次状态
     */
    @Transactional
    public boolean updateBatchStatus(String batchCode, String status) {
        TraceBatch batch = traceBatchMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<TraceBatch>()
                        .eq("batch_code", batchCode)
        );
        if (batch == null) return false;
        batch.setStatus(status);
        if ("harvested".equals(status)) {
            batch.setHarvestDate(LocalDate.now());
        }
        return traceBatchMapper.updateById(batch) > 0;
    }

    /**
     * 收获并生成销售批次
     */
    @Transactional
    public Map<String, Object> harvestBatch(String batchCode, Integer harvestQuantity,
                                            String qualityGrade, String operator) {
        TraceBatch batch = traceBatchMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<TraceBatch>()
                        .eq("batch_code", batchCode)
        );
        if (batch == null || !"growing".equals(batch.getStatus())) {
            return null;
        }

        // 更新批次
        batch.setCurrentQuantity(harvestQuantity);
        batch.setQualityGrade(qualityGrade);
        batch.setStatus("harvested");
        batch.setHarvestDate(LocalDate.now());
        traceBatchMapper.updateById(batch);

        // 添加收获记录
        addTraceRecord(batchCode, "harvest", "收获出塘",
                String.format("收获%s成鱼%d尾，品质等级: %s",
                        batch.getSpecies(), harvestQuantity, qualityGrade),
                operator);

        // 生成销售批次号
        String saleCode = "SL" + LocalDate.now().toString().replace("-", "") +
                IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase();

        Map<String, Object> result = new HashMap<>();
        result.put("batch", batch);
        result.put("saleCode", saleCode);
        result.put("message", "收获成功，可生成销售批次: " + saleCode);

        return result;
    }
}

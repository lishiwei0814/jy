// ProductionService.java
package com.aquaculture.service;

import com.aquaculture.entity.ProductionRecord;
import com.aquaculture.entity.DailyLog;
import com.aquaculture.mapper.ProductionRecordMapper;
import com.aquaculture.mapper.DailyLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductionService {

    @Autowired
    private ProductionRecordMapper productionRecordMapper;

    @Autowired
    private DailyLogMapper dailyLogMapper;

    /**
     * 添加生产记录
     */
    public boolean addRecord(ProductionRecord record) {
        if (record.getRecordDate() == null) {
            record.setRecordDate(LocalDate.now());
        }
        return productionRecordMapper.insert(record) > 0;
    }

    /**
     * 获取生产记录列表
     */
    public List<ProductionRecord> getRecords(Long pondId, String recordType,
                                             LocalDate startDate, LocalDate endDate) {
        return productionRecordMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ProductionRecord>()
                        .eq(pondId != null && pondId > 0, "pond_id", pondId)
                        .eq(recordType != null && !recordType.isEmpty(), "record_type", recordType)
                        .ge(startDate != null, "record_date", startDate)
                        .le(endDate != null, "record_date", endDate)
                        .orderByDesc("record_date", "create_time")
        );
    }

    /**
     * 获取生产统计
     */
    public Map<String, Object> getStatistics(Long pondId, LocalDate startDate, LocalDate endDate) {
        List<ProductionRecord> records = getRecords(pondId, null, startDate, endDate);

        Map<String, Object> stats = new HashMap<>();
        BigDecimal totalFeed = BigDecimal.ZERO;
        BigDecimal totalMedicine = BigDecimal.ZERO;
        BigDecimal totalSeed = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;

        for (ProductionRecord record : records) {
            if (record.getRecordType() == null) continue;
            if (record.getCost() != null) {
                totalCost = totalCost.add(record.getCost());
            }
            switch (record.getRecordType()) {
                case "feed" -> totalFeed = totalFeed.add(record.getQuantity() != null ?
                        record.getQuantity() : BigDecimal.ZERO);
                case "medicine" -> totalMedicine = totalMedicine.add(record.getQuantity() != null ?
                        record.getQuantity() : BigDecimal.ZERO);
                case "seed" -> totalSeed = totalSeed.add(record.getQuantity() != null ?
                        record.getQuantity() : BigDecimal.ZERO);
            }
        }

        stats.put("totalFeed", totalFeed);
        stats.put("totalMedicine", totalMedicine);
        stats.put("totalSeed", totalSeed);
        stats.put("totalCost", totalCost);
        stats.put("recordCount", records.size());

        return stats;
    }

    /**
     * 添加每日日志
     */
    public boolean addDailyLog(DailyLog log) {
        if (log.getLogDate() == null) {
            log.setLogDate(LocalDate.now());
        }
        return dailyLogMapper.insert(log) > 0;
    }

    /**
     * 获取每日日志列表
     */
    public List<DailyLog> getDailyLogs(Long pondId, LocalDate startDate, LocalDate endDate) {
        return dailyLogMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<DailyLog>()
                        .eq(pondId != null && pondId > 0, "pond_id", pondId)
                        .ge(startDate != null, "log_date", startDate)
                        .le(endDate != null, "log_date", endDate)
                        .orderByDesc("log_date")
        );
    }
}
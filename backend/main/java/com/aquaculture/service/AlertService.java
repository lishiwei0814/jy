// AlertService.java
package com.aquaculture.service;

import com.aquaculture.entity.AlertRecord;
import com.aquaculture.entity.AlertRule;
import com.aquaculture.entity.WaterQuality;
import com.aquaculture.mapper.AlertRecordMapper;
import com.aquaculture.mapper.AlertRuleMapper;
import com.aquaculture.config.WebSocketHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class AlertService {

    @Autowired
    private AlertRuleMapper alertRuleMapper;

    @Autowired
    private AlertRecordMapper alertRecordMapper;

    /**
     * 检查水质数据是否触发预警
     */
    @Transactional
    public void checkWaterQuality(WaterQuality waterQuality) {
        // 获取该塘口的所有启用规则
        List<AlertRule> rules = alertRuleMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<AlertRule>()
                        .eq("enabled", 1)
                        .and(wrapper -> wrapper.eq("pond_id", 0).or().eq("pond_id", waterQuality.getPondId()))
        );

        for (AlertRule rule : rules) {
            BigDecimal value = getIndicatorValue(waterQuality, rule.getIndicator());
            if (value == null) continue;

            boolean triggered = false;
            BigDecimal threshold = null;

            switch (rule.getOperator()) {
                case "gt":
                    if (value.compareTo(rule.getMaxValue()) > 0) {
                        triggered = true;
                        threshold = rule.getMaxValue();
                    }
                    break;
                case "lt":
                    if (value.compareTo(rule.getMinValue()) < 0) {
                        triggered = true;
                        threshold = rule.getMinValue();
                    }
                    break;
                case "between":
                    if (value.compareTo(rule.getMinValue()) < 0 || value.compareTo(rule.getMaxValue()) > 0) {
                        triggered = true;
                        threshold = rule.getMaxValue();
                    }
                    break;
            }

            if (triggered) {
                createAlert(waterQuality, rule, value, threshold);
            }
        }
    }

    /**
     * 创建预警记录
     */
    private void createAlert(WaterQuality waterQuality, AlertRule rule, BigDecimal actualValue, BigDecimal threshold) {
        AlertRecord record = new AlertRecord();
        record.setPondId(waterQuality.getPondId());
        record.setIndicator(getIndicatorName(rule.getIndicator()));
        record.setActualValue(actualValue);
        record.setThreshold(threshold);
        record.setLevel(rule.getLevel());
        record.setMessage(String.format(rule.getMessage(), actualValue, threshold));
        record.setStatus("pending");

        alertRecordMapper.insert(record);

        // 通过WebSocket推送预警
        String wsMessage = String.format("{\"type\":\"alert\",\"pondId\":%d,\"level\":%d,\"message\":\"%s\"}",
                waterQuality.getPondId(), rule.getLevel(), record.getMessage());
        WebSocketHandler.sendAlert(wsMessage);

        log.info("预警触发: {}", record.getMessage());
    }

    /**
     * 获取指标值
     */
    private BigDecimal getIndicatorValue(WaterQuality data, String indicator) {
        return switch (indicator) {
            case "dissolvedOxygen" -> data.getDissolvedOxygen();
            case "ph" -> data.getPh();
            case "temperature" -> data.getTemperature();
            case "ammoniaNitrogen" -> data.getAmmoniaNitrogen();
            case "nitrite" -> data.getNitrite();
            default -> null;
        };
    }

    private String getIndicatorName(String indicator) {
        return switch (indicator) {
            case "dissolvedOxygen" -> "溶解氧";
            case "ph" -> "pH值";
            case "temperature" -> "水温";
            case "ammoniaNitrogen" -> "氨氮";
            case "nitrite" -> "亚硝酸盐";
            default -> indicator;
        };
    }

    /**
     * 获取未处理的预警数量
     */
    public int getPendingCount() {
        return alertRecordMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<AlertRecord>()
                        .eq("status", "pending")
        ).intValue();
    }

    /**
     * 获取预警列表
     */
    public List<AlertRecord> getAlertList(String status, Long pondId) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<AlertRecord> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        if (pondId != null && pondId > 0) {
            wrapper.eq("pond_id", pondId);
        }
        wrapper.orderByDesc("create_time");
        return alertRecordMapper.selectList(wrapper);
    }

    /**
     * 处理预警
     */
    @Transactional
    public boolean handleAlert(Long id, Long handlerId, String handlerName, String remark) {
        AlertRecord record = alertRecordMapper.selectById(id);
        if (record == null || !"pending".equals(record.getStatus())) {
            return false;
        }
        record.setStatus("confirmed");
        record.setHandlerId(handlerId);
        record.setHandlerName(handlerName);
        record.setRemark(remark);
        return alertRecordMapper.updateById(record) > 0;
    }

    /**
     * 解决预警
     */
    @Transactional
    public boolean resolveAlert(Long id) {
        AlertRecord record = alertRecordMapper.selectById(id);
        if (record == null) return false;
        record.setStatus("resolved");
        return alertRecordMapper.updateById(record) > 0;
    }

    /**
     * 获取预警统计
     */
    public List<java.util.Map<String, Object>> getAlertStats() {
        // 使用原生SQL或MyBatis-Plus的复杂查询
        // 这里简化处理，实际可根据需求实现
        return alertRecordMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<AlertRecord>()
                        .select("level", "count(*) as count")
                        .groupBy("level")
        ).stream().map(r -> {
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("level", r.getLevel());
            map.put("count", 1); // 实际应该聚合
            return map;
        }).toList();
    }
}
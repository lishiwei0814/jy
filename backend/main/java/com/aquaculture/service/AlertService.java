// AlertService.java
package com.aquaculture.service;

import com.aquaculture.entity.AlertRecord;
import com.aquaculture.entity.AlertRule;
import com.aquaculture.entity.WaterQuality;
import com.aquaculture.mapper.AlertRecordMapper;
import com.aquaculture.mapper.AlertRuleMapper;
import com.aquaculture.config.WebSocketHandler;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AlertService {

    @Autowired
    private AlertRuleMapper alertRuleMapper;

    @Autowired
    private AlertRecordMapper alertRecordMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<AlertRule> getRuleList(Long pondId) {
        QueryWrapper<AlertRule> wrapper = new QueryWrapper<>();
        if (pondId != null) {
            wrapper.and(w -> w.eq("pond_id", 0).or().eq("pond_id", pondId));
        }
        wrapper.orderByAsc("pond_id", "indicator", "level");
        return alertRuleMapper.selectList(wrapper);
    }

    @Transactional
    public boolean saveRule(AlertRule rule) {
        if (rule.getId() == null) {
            if (rule.getEnabled() == null) {
                rule.setEnabled(1);
            }
            return alertRuleMapper.insert(rule) > 0;
        } else {
            return alertRuleMapper.updateById(rule) > 0;
        }
    }

    @Transactional
    public boolean deleteRule(Long id) {
        return alertRuleMapper.deleteById(id) > 0;
    }

    @Transactional
    public boolean toggleRule(Long id, Integer enabled) {
        AlertRule rule = new AlertRule();
        rule.setId(id);
        rule.setEnabled(enabled);
        return alertRuleMapper.updateById(rule) > 0;
    }

    @Transactional
    public void checkWaterQuality(WaterQuality waterQuality) {
        List<AlertRule> rules = alertRuleMapper.selectList(
                new QueryWrapper<AlertRule>()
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
                        threshold = value.compareTo(rule.getMinValue()) < 0 ? rule.getMinValue() : rule.getMaxValue();
                    }
                    break;
            }

            if (triggered) {
                createAlert(waterQuality, rule, value, threshold);
            }
        }
    }

    private void createAlert(WaterQuality waterQuality, AlertRule rule, BigDecimal actualValue, BigDecimal threshold) {
        AlertRecord record = new AlertRecord();
        record.setPondId(waterQuality.getPondId());
        record.setIndicator(getIndicatorName(rule.getIndicator()));
        record.setActualValue(actualValue);
        record.setThreshold(threshold);
        record.setLevel(rule.getLevel());
        // 消息模板判空，避免 message 为 null 时 String.format 抛 NPE
        String message;
        if (rule.getMessage() != null) {
            message = String.format(rule.getMessage(), actualValue, threshold);
        } else {
            message = String.format("指标 %s 超过阈值 %s", actualValue, threshold);
        }
        record.setMessage(message);
        record.setStatus("pending");

        alertRecordMapper.insert(record);

        // 使用 ObjectMapper 序列化，避免手工拼 JSON 时消息含引号破坏格式
        Map<String, Object> wsMap = new HashMap<>();
        wsMap.put("type", "alert");
        wsMap.put("pondId", waterQuality.getPondId());
        wsMap.put("level", rule.getLevel());
        wsMap.put("message", record.getMessage());
        String wsMessage;
        try {
            wsMessage = objectMapper.writeValueAsString(wsMap);
        } catch (JsonProcessingException e) {
            log.error("预警消息序列化失败", e);
            wsMessage = "{\"type\":\"alert\",\"message\":\"预警\"}";
        }
        WebSocketHandler.sendAlert(wsMessage);

        log.info("预警触发: {}", record.getMessage());
    }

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

    public int getPendingCount() {
        return alertRecordMapper.selectCount(
                new QueryWrapper<AlertRecord>()
                        .eq("status", "pending")
        ).intValue();
    }

    public List<AlertRecord> getAlertList(String status, Long pondId) {
        QueryWrapper<AlertRecord> wrapper = new QueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        if (pondId != null && pondId > 0) {
            wrapper.eq("pond_id", pondId);
        }
        wrapper.orderByDesc("create_time");
        return alertRecordMapper.selectList(wrapper);
    }

    public Page<AlertRecord> getAlertPage(int pageNum, int pageSize, String status, Long pondId) {
        Page<AlertRecord> page = new Page<>(pageNum, pageSize);
        QueryWrapper<AlertRecord> wrapper = new QueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        if (pondId != null && pondId > 0) {
            wrapper.eq("pond_id", pondId);
        }
        wrapper.orderByDesc("create_time");
        return alertRecordMapper.selectPage(page, wrapper);
    }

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

    @Transactional
    public boolean resolveAlert(Long id) {
        AlertRecord record = alertRecordMapper.selectById(id);
        if (record == null) return false;
        record.setStatus("resolved");
        return alertRecordMapper.updateById(record) > 0;
    }

    public List<Map<String, Object>> getAlertStats() {
        QueryWrapper<AlertRecord> wrapper = new QueryWrapper<>();
        wrapper.select("level", "count(*) as count").groupBy("level");
        List<Map<String, Object>> maps = alertRecordMapper.selectMaps(wrapper);
        return maps.stream().map(m -> {
            Map<String, Object> map = new HashMap<>();
            map.put("level", m.get("level"));
            map.put("count", m.get("count"));
            return map;
        }).collect(Collectors.toList());
    }
}

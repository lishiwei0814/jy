package com.aquaculture.service;

import com.aquaculture.entity.Pond;
import com.aquaculture.entity.WaterQuality;
import com.aquaculture.mapper.WaterQualityMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WaterQualityService extends ServiceImpl<WaterQualityMapper, WaterQuality> {

    private final AlertService alertService;
    private final PondService pondService;

    public WaterQualityService(AlertService alertService, PondService pondService) {
        this.alertService = alertService;
        this.pondService = pondService;
    }

    public WaterQuality getLatestByPondId(Long pondId) {
        return getOne(new QueryWrapper<WaterQuality>()
                .eq("pond_id", pondId)
                .orderByDesc("create_time")
                .last("LIMIT 1"));
    }

    public List<WaterQuality> getHistory(Long pondId, LocalDateTime startTime) {
        return list(new QueryWrapper<WaterQuality>()
                .eq("pond_id", pondId)
                .ge("create_time", startTime)
                .orderByAsc("create_time"));
    }

    public void checkAndAlert(WaterQuality data) {
        alertService.checkWaterQuality(data);
    }

    public List<Map<String, Object>> getDashboardData() {
        return pondService.list().stream().map(this::toDashboardItem).toList();
    }

    private Map<String, Object> toDashboardItem(Pond pond) {
        Map<String, Object> item = new HashMap<>();
        item.put("pond", pond);
        item.put("waterQuality", getLatestByPondId(pond.getId()));
        return item;
    }
}

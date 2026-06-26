package com.aquaculture.controller;

import com.aquaculture.entity.WaterQuality;
import com.aquaculture.service.WaterQualityService;
import com.aquaculture.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/water")
@CrossOrigin(origins = "*")
public class WaterQualityController {

    @Autowired
    private WaterQualityService waterQualityService;

    @GetMapping("/latest/{pondId}")
    public Result<WaterQuality> getLatest(@PathVariable Long pondId) {
        return Result.success(waterQualityService.getLatestByPondId(pondId));
    }

    @GetMapping("/history/{pondId}")
    public Result<List<WaterQuality>> getHistory(
            @PathVariable Long pondId,
            @RequestParam(required = false) Integer hours) {
        if (hours == null) hours = 24;
        LocalDateTime startTime = LocalDateTime.now().minusHours(hours);
        return Result.success(waterQualityService.getHistory(pondId, startTime));
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody WaterQuality data) {
        // 模拟传感器数据接收
        waterQualityService.save(data);
        // 检查阈值并推送预警
        waterQualityService.checkAndAlert(data);
        return Result.success();
    }

    // 获取所有塘口最新水质状态
    @GetMapping("/dashboard")
    public Result<List<Map<String, Object>>> getDashboard() {
        return Result.success(waterQualityService.getDashboardData());
    }
}
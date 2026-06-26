// ProductionController.java
package com.aquaculture.controller;

import com.aquaculture.entity.ProductionRecord;
import com.aquaculture.entity.DailyLog;
import com.aquaculture.service.ProductionService;
import com.aquaculture.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/production")
@CrossOrigin(origins = "*")
public class ProductionController {

    @Autowired
    private ProductionService productionService;

    // 添加生产记录
    @PostMapping("/record")
    public Result<Void> addRecord(@RequestBody ProductionRecord record) {
        boolean success = productionService.addRecord(record);
        return success ? Result.success() : Result.error("添加失败");
    }

    // 获取生产记录列表
    @GetMapping("/records")
    public Result<List<ProductionRecord>> getRecords(
            @RequestParam(required = false) Long pondId,
            @RequestParam(required = false) String recordType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;
        return Result.success(productionService.getRecords(pondId, recordType, start, end));
    }

    // 获取生产统计
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics(
            @RequestParam(required = false) Long pondId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;
        return Result.success(productionService.getStatistics(pondId, start, end));
    }

    // 添加每日日志
    @PostMapping("/daily-log")
    public Result<Void> addDailyLog(@RequestBody DailyLog log) {
        boolean success = productionService.addDailyLog(log);
        return success ? Result.success() : Result.error("添加失败");
    }

    // 获取每日日志列表
    @GetMapping("/daily-logs")
    public Result<List<DailyLog>> getDailyLogs(
            @RequestParam(required = false) Long pondId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;
        return Result.success(productionService.getDailyLogs(pondId, start, end));
    }
}
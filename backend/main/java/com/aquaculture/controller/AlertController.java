// AlertController.java
package com.aquaculture.controller;

import com.aquaculture.entity.AlertRecord;
import com.aquaculture.entity.AlertRule;
import com.aquaculture.service.AlertService;
import com.aquaculture.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alert")
@CrossOrigin(origins = "*")
public class AlertController {

    @Autowired
    private AlertService alertService;

    // 获取预警规则列表
    @GetMapping("/rules")
    public Result<List<AlertRule>> getRules() {
        // 实际应该从数据库查询
        return Result.success(null);
    }

    // 保存预警规则
    @PostMapping("/rules")
    public Result<Void> saveRule(@RequestBody AlertRule rule) {
        // 保存规则
        return Result.success();
    }

    // 获取预警记录列表
    @GetMapping("/records")
    public Result<List<AlertRecord>> getRecords(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long pondId) {
        return Result.success(alertService.getAlertList(status, pondId));
    }

    // 获取未处理预警数量
    @GetMapping("/pending/count")
    public Result<Integer> getPendingCount() {
        return Result.success(alertService.getPendingCount());
    }

    // 处理预警
    @PutMapping("/{id}/handle")
    public Result<Void> handleAlert(@PathVariable Long id, @RequestBody Map<String, String> params) {
        Long handlerId = Long.parseLong(params.get("handlerId"));
        String handlerName = params.get("handlerName");
        String remark = params.get("remark");
        boolean success = alertService.handleAlert(id, handlerId, handlerName, remark);
        return success ? Result.success() : Result.error("处理失败");
    }

    // 解决预警
    @PutMapping("/{id}/resolve")
    public Result<Void> resolveAlert(@PathVariable Long id) {
        boolean success = alertService.resolveAlert(id);
        return success ? Result.success() : Result.error("操作失败");
    }

    // 预警统计
    @GetMapping("/stats")
    public Result<List<Map<String, Object>>> getStats() {
        return Result.success(alertService.getAlertStats());
    }
}
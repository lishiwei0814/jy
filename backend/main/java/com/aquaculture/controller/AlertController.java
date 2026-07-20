// AlertController.java
package com.aquaculture.controller;

import com.aquaculture.entity.AlertRecord;
import com.aquaculture.entity.AlertRule;
import com.aquaculture.service.AlertService;
import com.aquaculture.utils.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alert")
public class AlertController {

    @Autowired
    private AlertService alertService;

    @GetMapping("/rules")
    public Result<List<AlertRule>> getRules(@RequestParam(required = false) Long pondId) {
        return Result.success(alertService.getRuleList(pondId));
    }

    @PostMapping("/rules")
    public Result<Void> saveRule(@RequestBody AlertRule rule) {
        boolean success = alertService.saveRule(rule);
        return success ? Result.success() : Result.error("保存失败");
    }

    @DeleteMapping("/rules/{id}")
    public Result<Void> deleteRule(@PathVariable Long id) {
        boolean success = alertService.deleteRule(id);
        return success ? Result.success() : Result.error("删除失败");
    }

    @PutMapping("/rules/{id}/toggle")
    public Result<Void> toggleRule(@PathVariable Long id, @RequestParam Integer enabled) {
        boolean success = alertService.toggleRule(id, enabled);
        return success ? Result.success() : Result.error("操作失败");
    }

    @GetMapping("/records/page")
    public Result<Page<AlertRecord>> getRecordsPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long pondId) {
        return Result.success(alertService.getAlertPage(pageNum, pageSize, status, pondId));
    }

    @GetMapping("/records")
    public Result<List<AlertRecord>> getRecords(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long pondId) {
        return Result.success(alertService.getAlertList(status, pondId));
    }

    @GetMapping("/pending/count")
    public Result<Integer> getPendingCount() {
        return Result.success(alertService.getPendingCount());
    }

    @PutMapping("/{id}/handle")
    public Result<Void> handleAlert(@PathVariable Long id, @RequestBody Map<String, String> params,
                                    HttpServletRequest request) {
        // 处理人身份从JWT获取，防止伪造
        Long handlerId = (Long) request.getAttribute("userId");
        String handlerName = String.valueOf(request.getAttribute("userId")); // TODO 后端应查询用户名
        String remark = params.get("remark");
        boolean success = alertService.handleAlert(id, handlerId, handlerName, remark);
        return success ? Result.success() : Result.error("处理失败");
    }

    @PutMapping("/{id}/resolve")
    public Result<Void> resolveAlert(@PathVariable Long id) {
        boolean success = alertService.resolveAlert(id);
        return success ? Result.success() : Result.error("操作失败");
    }

    @GetMapping("/stats")
    public Result<List<Map<String, Object>>> getStats() {
        return Result.success(alertService.getAlertStats());
    }
}
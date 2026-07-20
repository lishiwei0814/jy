// TraceController.java
package com.aquaculture.controller;

import com.aquaculture.entity.TraceBatch;
import com.aquaculture.entity.TraceRecord;
import com.aquaculture.service.TraceService;
import com.aquaculture.utils.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/trace")
public class TraceController {

    @Autowired
    private TraceService traceService;

    // 创建追溯批次
    @PostMapping("/batch")
    public Result<TraceBatch> createBatch(@RequestBody TraceBatch batch) {
        TraceBatch result = traceService.createBatch(batch);
        return result != null ? Result.success(result) : Result.error("创建失败");
    }

    // 获取批次列表
    @GetMapping("/batches")
    public Result<List<TraceBatch>> getBatches(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long pondId) {
        return Result.success(traceService.getBatchList(status, pondId));
    }

    // 添加追溯记录
    @PostMapping("/record")
    public Result<Void> addRecord(@RequestBody Map<String, String> params, HttpServletRequest request) {
        // 操作人身份从JWT获取，防止伪造；TODO 后续可查询用户名
        String operator = String.valueOf(request.getAttribute("userId"));
        boolean success = traceService.addTraceRecord(
                params.get("batchCode"),
                params.get("stage"),
                params.get("stageName"),
                params.get("content"),
                operator
        );
        return success ? Result.success() : Result.error("添加失败");
    }

    // 查询溯源信息
    @GetMapping("/{batchCode}")
    public Result<Map<String, Object>> getTraceInfo(@PathVariable String batchCode) {
        Map<String, Object> info = traceService.getTraceInfo(batchCode);
        return info != null ? Result.success(info) : Result.error("追溯码不存在");
    }

    // 收获批次
    @PostMapping("/{batchCode}/harvest")
    public Result<Map<String, Object>> harvestBatch(
            @PathVariable String batchCode,
            @RequestBody Map<String, Object> params,
            HttpServletRequest request) {
        Integer quantity = (Integer) params.get("harvestQuantity");
        String qualityGrade = (String) params.get("qualityGrade");
        // 操作人身份从JWT获取，防止伪造；TODO 后续可查询用户名
        String operator = String.valueOf(request.getAttribute("userId"));

        Map<String, Object> result = traceService.harvestBatch(batchCode, quantity, qualityGrade, operator);
        return result != null ? Result.success(result) : Result.error("收获失败");
    }

    // 更新批次状态
    @PutMapping("/{batchCode}/status")
    public Result<Void> updateStatus(@PathVariable String batchCode, @RequestBody Map<String, String> params) {
        boolean success = traceService.updateBatchStatus(batchCode, params.get("status"));
        return success ? Result.success() : Result.error("更新失败");
    }
}
package com.aquaculture.controller;

import com.aquaculture.service.FinancialService;
import com.aquaculture.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/financial")
public class FinancialController {

    @Autowired
    private FinancialService financialService;

    @GetMapping("/pond-profit/{pondId}")
    public Result<Map<String, Object>> getPondProfit(
            @PathVariable Long pondId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : LocalDate.now().minusMonths(1);
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();
        return Result.success(financialService.getPondProfitAnalysis(pondId, start, end));
    }

    @GetMapping("/pond-comparison")
    public Result<List<Map<String, Object>>> getPondComparison(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : LocalDate.now().minusMonths(1);
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();
        return Result.success(financialService.getPondComparison(start, end));
    }

    @GetMapping("/monthly-trend")
    public Result<Map<String, Object>> getMonthlyTrend(
            @RequestParam(required = false) Integer year) {
        return Result.success(financialService.getMonthlyTrend(year));
    }

    @GetMapping("/roi/{pondId}")
    public Result<Map<String, Object>> getROI(@PathVariable Long pondId) {
        return Result.success(financialService.getROIAnalysis(pondId));
    }
}

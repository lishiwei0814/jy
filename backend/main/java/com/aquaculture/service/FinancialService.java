// FinancialService.java
package com.aquaculture.service;

import com.aquaculture.entity.TraceBatch;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
public class FinancialService {

    @Autowired
    private ProductionService productionService;

    @Autowired
    private TraceService traceService;

    /**
     * 计算单个塘口的投入产出分析
     */
    public Map<String, Object> getPondProfitAnalysis(Long pondId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> result = new HashMap<>();

        // 获取生产记录统计
        Map<String, Object> stats = productionService.getStatistics(pondId, startDate, endDate);

        BigDecimal totalCost = (BigDecimal) stats.getOrDefault("totalCost", BigDecimal.ZERO);
        BigDecimal totalFeed = (BigDecimal) stats.getOrDefault("totalFeed", BigDecimal.ZERO);
        BigDecimal totalMedicine = (BigDecimal) stats.getOrDefault("totalMedicine", BigDecimal.ZERO);
        BigDecimal totalSeed = (BigDecimal) stats.getOrDefault("totalSeed", BigDecimal.ZERO);

        // 估算收入（根据收获记录估算）
        BigDecimal totalRevenue = estimateRevenue(pondId, startDate, endDate);

        // 计算利润
        BigDecimal profit = totalRevenue.subtract(totalCost);

        result.put("totalCost", totalCost);
        result.put("totalFeed", totalFeed);
        result.put("totalMedicine", totalMedicine);
        result.put("totalSeed", totalSeed);
        result.put("totalRevenue", totalRevenue);
        result.put("profit", profit);
        result.put("profitMargin", totalCost.compareTo(BigDecimal.ZERO) > 0 ?
                profit.divide(totalCost, 4, RoundingMode.HALF_UP).multiply(new BigDecimal(100)) :
                BigDecimal.ZERO);

        // 成本构成
        Map<String, BigDecimal> costBreakdown = new HashMap<>();
        costBreakdown.put("饲料成本", totalFeed.multiply(new BigDecimal("4.5"))); // 估算
        costBreakdown.put("药品成本", totalMedicine.multiply(new BigDecimal("8")));
        costBreakdown.put("苗种成本", totalSeed.multiply(new BigDecimal("0.5")));
        costBreakdown.put("人工成本", new BigDecimal("5000"));
        costBreakdown.put("水电成本", new BigDecimal("2000"));
        result.put("costBreakdown", costBreakdown);

        return result;
    }

    /**
     * 估算收入
     */
    private BigDecimal estimateRevenue(Long pondId, LocalDate startDate, LocalDate endDate) {
        // 从追溯批次中获取收获数据
        List<TraceBatch> batches = traceService.getBatchList("harvested", pondId);
        BigDecimal totalRevenue = BigDecimal.ZERO;

        for (TraceBatch batch : batches) {
            // 简化的收入估算：数量 × 单价
            if (batch.getCurrentQuantity() != null) {
                BigDecimal unitPrice = getUnitPrice(batch.getSpecies());
                BigDecimal revenue = new BigDecimal(batch.getCurrentQuantity())
                        .multiply(unitPrice);
                totalRevenue = totalRevenue.add(revenue);
            }
        }
        return totalRevenue;
    }

    /**
     * 获取品种单价（实际应从价格表获取）
     */
    private BigDecimal getUnitPrice(String species) {
        Map<String, BigDecimal> priceMap = new HashMap<>();
        priceMap.put("南美白对虾", new BigDecimal("28"));
        priceMap.put("罗非鱼", new BigDecimal("12"));
        priceMap.put("草鱼", new BigDecimal("10"));
        priceMap.put("鲈鱼", new BigDecimal("25"));
        priceMap.put("鲫鱼", new BigDecimal("8"));
        return priceMap.getOrDefault(species, new BigDecimal("15"));
    }

    /**
     * 获取多塘口对比数据
     */
    public List<Map<String, Object>> getPondComparison(LocalDate startDate, LocalDate endDate) {
        // 获取所有塘口
        List<Long> pondIds = Arrays.asList(1L, 2L, 3L); // 实际应从数据库获取

        List<Map<String, Object>> result = new ArrayList<>();
        for (Long pondId : pondIds) {
            Map<String, Object> analysis = getPondProfitAnalysis(pondId, startDate, endDate);
            analysis.put("pondId", pondId);
            analysis.put("pondName", "塘口" + pondId);
            result.add(analysis);
        }
        return result;
    }

    /**
     * 获取月度趋势数据
     */
    public Map<String, Object> getMonthlyTrend(Integer year) {
        if (year == null) {
            year = LocalDate.now().getYear();
        }

        List<Map<String, Object>> monthlyData = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            LocalDate start = LocalDate.of(year, month, 1);
            LocalDate end = start.plusMonths(1).minusDays(1);

            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", month + "月");

            // 获取所有塘口的汇总数据
            BigDecimal totalCost = BigDecimal.ZERO;
            BigDecimal totalRevenue = BigDecimal.ZERO;

            // 实际应该从数据库查询该月的数据
            // 这里使用模拟数据
            monthData.put("cost", new BigDecimal(10000 + Math.random() * 5000));
            monthData.put("revenue", new BigDecimal(12000 + Math.random() * 8000));

            monthlyData.add(monthData);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("year", year);
        result.put("data", monthlyData);
        return result;
    }

    /**
     * 获取ROI分析
     */
    public Map<String, Object> getROIAnalysis(Long pondId) {
        Map<String, Object> result = new HashMap<>();

        // 总投资
        BigDecimal totalInvestment = BigDecimal.ZERO;
        // 总收益
        BigDecimal totalReturn = BigDecimal.ZERO;
        // 计算ROI
        BigDecimal roi = totalInvestment.compareTo(BigDecimal.ZERO) > 0 ?
                totalReturn.subtract(totalInvestment)
                        .divide(totalInvestment, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal(100)) :
                BigDecimal.ZERO;

        result.put("totalInvestment", totalInvestment);
        result.put("totalReturn", totalReturn);
        result.put("roi", roi);
        result.put("paybackPeriod", "12个月"); // 投资回收期

        return result;
    }
}
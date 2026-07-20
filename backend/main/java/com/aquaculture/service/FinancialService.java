// FinancialService.java
package com.aquaculture.service;

import com.aquaculture.entity.Pond;
import com.aquaculture.entity.TraceBatch;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Slf4j
@Service
public class FinancialService {

    @Autowired
    private ProductionService productionService;

    @Autowired
    private TraceService traceService;

    @Autowired
    private PondService pondService;

    public Map<String, Object> getPondProfitAnalysis(Long pondId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> result = new HashMap<>();

        Map<String, Object> stats = productionService.getStatistics(pondId, startDate, endDate);

        BigDecimal totalCost = (BigDecimal) stats.getOrDefault("totalCost", BigDecimal.ZERO);
        BigDecimal totalFeed = (BigDecimal) stats.getOrDefault("totalFeed", BigDecimal.ZERO);
        BigDecimal totalMedicine = (BigDecimal) stats.getOrDefault("totalMedicine", BigDecimal.ZERO);
        BigDecimal totalSeed = (BigDecimal) stats.getOrDefault("totalSeed", BigDecimal.ZERO);

        BigDecimal totalRevenue = estimateRevenue(pondId, startDate, endDate);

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

        Map<String, BigDecimal> costBreakdown = new HashMap<>();
        BigDecimal feedCost = totalFeed.multiply(new BigDecimal("4.5"));
        BigDecimal medicineCost = totalMedicine.multiply(new BigDecimal("8"));
        BigDecimal seedCost = totalSeed.multiply(new BigDecimal("0.5"));
        BigDecimal laborCost = new BigDecimal("5000");
        BigDecimal utilityCost = new BigDecimal("2000");
        costBreakdown.put("饲料成本", feedCost);
        costBreakdown.put("药品成本", medicineCost);
        costBreakdown.put("苗种成本", seedCost);
        costBreakdown.put("人工成本", laborCost);
        costBreakdown.put("水电成本", utilityCost);
        result.put("costBreakdown", costBreakdown);

        return result;
    }

    private BigDecimal estimateRevenue(Long pondId, LocalDate startDate, LocalDate endDate) {
        List<TraceBatch> batches = traceService.getBatchList("harvested", pondId);
        BigDecimal totalRevenue = BigDecimal.ZERO;

        for (TraceBatch batch : batches) {
            if (batch.getCurrentQuantity() != null && batch.getHarvestDate() != null) {
                if ((startDate == null || !batch.getHarvestDate().isBefore(startDate))
                        && (endDate == null || !batch.getHarvestDate().isAfter(endDate))) {
                    BigDecimal unitPrice = getUnitPrice(batch.getSpecies());
                    BigDecimal revenue = new BigDecimal(batch.getCurrentQuantity())
                            .multiply(unitPrice);
                    totalRevenue = totalRevenue.add(revenue);
                }
            }
        }
        return totalRevenue;
    }

    private BigDecimal getUnitPrice(String species) {
        Map<String, BigDecimal> priceMap = new HashMap<>();
        priceMap.put("南美白对虾", new BigDecimal("28"));
        priceMap.put("罗非鱼", new BigDecimal("12"));
        priceMap.put("草鱼", new BigDecimal("10"));
        priceMap.put("鲈鱼", new BigDecimal("25"));
        priceMap.put("鲫鱼", new BigDecimal("8"));
        return priceMap.getOrDefault(species, new BigDecimal("15"));
    }

    public List<Map<String, Object>> getPondComparison(LocalDate startDate, LocalDate endDate) {
        List<Pond> ponds = pondService.list();

        List<Map<String, Object>> result = new ArrayList<>();
        for (Pond pond : ponds) {
            Map<String, Object> analysis = getPondProfitAnalysis(pond.getId(), startDate, endDate);
            analysis.put("pondId", pond.getId());
            analysis.put("pondName", pond.getName());
            result.add(analysis);
        }
        return result;
    }

    public Map<String, Object> getMonthlyTrend(Integer year) {
        if (year == null) {
            year = LocalDate.now().getYear();
        }

        List<Map<String, Object>> monthlyData = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            YearMonth yearMonth = YearMonth.of(year, month);
            LocalDate start = yearMonth.atDay(1);
            LocalDate end = yearMonth.atEndOfMonth();

            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", month + "月");

            BigDecimal totalCost = BigDecimal.ZERO;
            BigDecimal totalRevenue = BigDecimal.ZERO;

            List<Pond> ponds = pondService.list();
            for (Pond pond : ponds) {
                Map<String, Object> stats = productionService.getStatistics(pond.getId(), start, end);
                totalCost = totalCost.add((BigDecimal) stats.getOrDefault("totalCost", BigDecimal.ZERO));
                totalRevenue = totalRevenue.add(estimateRevenue(pond.getId(), start, end));
            }

            monthData.put("cost", totalCost);
            monthData.put("revenue", totalRevenue);

            monthlyData.add(monthData);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("year", year);
        result.put("data", monthlyData);
        return result;
    }

    public Map<String, Object> getROIAnalysis(Long pondId) {
        Map<String, Object> result = new HashMap<>();

        LocalDate startDate = LocalDate.now().minusYears(1);
        LocalDate endDate = LocalDate.now();
        Map<String, Object> analysis = getPondProfitAnalysis(pondId, startDate, endDate);

        BigDecimal totalInvestment = (BigDecimal) analysis.getOrDefault("totalCost", BigDecimal.ZERO);
        BigDecimal totalReturn = (BigDecimal) analysis.getOrDefault("totalRevenue", BigDecimal.ZERO);
        BigDecimal roi = totalInvestment.compareTo(BigDecimal.ZERO) > 0 ?
                totalReturn.subtract(totalInvestment)
                        .divide(totalInvestment, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal(100)) :
                BigDecimal.ZERO;

        result.put("totalInvestment", totalInvestment);
        result.put("totalReturn", totalReturn);
        result.put("roi", roi);
        result.put("paybackPeriod", totalInvestment.compareTo(BigDecimal.ZERO) > 0
                ? totalInvestment.divide(totalReturn.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP), 1, RoundingMode.HALF_UP) + "个月"
                : "12个月");

        return result;
    }
}
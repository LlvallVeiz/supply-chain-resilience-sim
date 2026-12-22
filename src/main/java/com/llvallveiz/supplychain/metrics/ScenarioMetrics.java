package com.llvallveiz.supplychain.metrics;
import com.llvallveiz.supplychain.model.DailyRecord;
import java.util.List;
/** Monte Carlo aggregate for one scenario (means across replications). */
public record ScenarioMetrics(
        String scenario, int replications, int days,
        double fillRate, double stockoutDays, CostBreakdown costs,
        double retailerBullwhip, double dcBullwhip,
        double recoveryDays, double recoveryRate,
        double avgRetailerInventory, double avgDcInventory,
        double totalDemand, double totalShortage,
        List<DailyRecord> dailyMean) {}

package com.llvallveiz.supplychain.metrics;
import com.llvallveiz.supplychain.model.DailyRecord;
import com.llvallveiz.supplychain.model.ScenarioConfig;
import com.llvallveiz.supplychain.sim.ReplicationOutcome;
import java.util.ArrayList;
import java.util.List;
/** Aggregates replication outcomes into scenario metrics + mean daily series. */
public final class MetricsCalculator {
    private MetricsCalculator() {}
    public static ScenarioMetrics aggregate(ScenarioConfig cfg, List<ReplicationOutcome> outcomes) {
        int n = outcomes.size();
        double demand = avg(outcomes.stream().mapToDouble(ReplicationOutcome::totalDemand).boxed().toList());
        double fulfilled = avg(outcomes.stream().mapToDouble(ReplicationOutcome::totalFulfilled).boxed().toList());
        CostBreakdown costs = CostBreakdown.zero();
        for (ReplicationOutcome o : outcomes) costs = costs.plus(o.costs());
        costs = costs.dividedBy(n);
        List<DailyRecord> dailyMean = new ArrayList<>();
        for (int day = 0; day < cfg.days(); day++) {
            double dem = 0, ful = 0, sho = 0, rInv = 0, dInv = 0, rOrd = 0, dOrd = 0;
            for (ReplicationOutcome o : outcomes) {
                DailyRecord r = o.daily().get(day);
                dem += r.demand(); ful += r.fulfilled(); sho += r.shortage();
                rInv += r.retailerInventory(); dInv += r.dcInventory();
                rOrd += r.retailerOrders(); dOrd += r.dcOrders();
            }
            dailyMean.add(new DailyRecord(day, dem / n, ful / n, sho / n,
                    rInv / n, dInv / n, rOrd / n, dOrd / n));
        }
        return new ScenarioMetrics(cfg.name(), n, cfg.days(),
                demand <= 0 ? 1.0 : fulfilled / demand,
                avg(outcomes.stream().mapToDouble(o -> o.stockoutDays()).boxed().toList()),
                costs,
                avg(outcomes.stream().mapToDouble(ReplicationOutcome::retailerBullwhip).boxed().toList()),
                avg(outcomes.stream().mapToDouble(ReplicationOutcome::dcBullwhip).boxed().toList()),
                avg(outcomes.stream().mapToDouble(o -> o.recoveryDays()).boxed().toList()),
                outcomes.stream().filter(ReplicationOutcome::recovered).count() / (double) n,
                dailyMean.stream().mapToDouble(DailyRecord::retailerInventory).average().orElse(0),
                dailyMean.stream().mapToDouble(DailyRecord::dcInventory).average().orElse(0),
                demand,
                avg(outcomes.stream().mapToDouble(ReplicationOutcome::totalShortage).boxed().toList()),
                dailyMean);
    }
    private static double avg(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }
}

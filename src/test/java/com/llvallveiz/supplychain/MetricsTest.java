package com.llvallveiz.supplychain;
import com.llvallveiz.supplychain.metrics.BullwhipCalculator;
import com.llvallveiz.supplychain.metrics.CostBreakdown;
import com.llvallveiz.supplychain.metrics.RecoveryAnalyzer;
import com.llvallveiz.supplychain.model.DailyRecord;
import java.util.ArrayList;
import java.util.List;
public final class MetricsTest {
    public static void run() {
        // Variance of {2,4,4,4,5,5,7,9} is exactly 4 (population).
        Assert.close(4.0, BullwhipCalculator.populationVariance(
                List.of(2., 4., 4., 4., 5., 5., 7., 9.)), 1e-12, "population variance");
        Assert.close(1.0, BullwhipCalculator.ratio(
                List.of(10., 20., 10., 20.), List.of(10., 20., 10., 20.)), 1e-12, "bullwhip identity");
        Assert.close(16.0, BullwhipCalculator.ratio(
                List.of(0., 40., 0., 40.), List.of(10., 20., 10., 20.)), 1e-9, "bullwhip amplification");
        Assert.close(0.0, BullwhipCalculator.ratio(
                List.of(1., 2.), List.of(10., 10.)), 0, "bullwhip zero demand variance guard");
        CostBreakdown c = new CostBreakdown(1, 2, 3, 4);
        Assert.close(10, c.total(), 0, "cost total");
        Assert.close(5, c.dividedBy(2).total(), 0, "cost divided");
        Assert.close(20, c.plus(c).total(), 0, "cost plus");
        // Recovery: disruption days 10..19, fill collapses then returns day 25.
        List<DailyRecord> daily = new ArrayList<>();
        for (int d = 0; d < 40; d++) {
            double fulfilled = (d >= 10 && d < 25) ? 50 : 100;
            daily.add(new DailyRecord(d, 100, fulfilled, 100 - fulfilled, 0, 0, 0, 0));
        }
        RecoveryAnalyzer.Recovery r = RecoveryAnalyzer.analyze(daily, 10, 20);
        Assert.isTrue(r.recovered(), "recovery detected");
        // Trailing 7-day fill >= 95% first holds on day 31 (days 25..31 all full):
        // day 30 window 24..30 has one half day -> 650/700 = 92.9% < 95%.
        Assert.isTrue(r.daysToRecover() == 31 - 10 + 1, "recovery days = " + r.daysToRecover());
        RecoveryAnalyzer.Recovery none = RecoveryAnalyzer.analyze(daily, -1, -1);
        Assert.isTrue(none.daysToRecover() == 0 && none.recovered(), "no disruption recovery");
        List<DailyRecord> never = new ArrayList<>();
        for (int d = 0; d < 30; d++) never.add(new DailyRecord(d, 100, 10, 90, 0, 0, 0, 0));
        RecoveryAnalyzer.Recovery nr = RecoveryAnalyzer.analyze(never, 5, 10);
        Assert.isTrue(!nr.recovered(), "never recovers flagged");
    }
}

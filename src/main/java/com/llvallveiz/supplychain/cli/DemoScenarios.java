package com.llvallveiz.supplychain.cli;
import com.llvallveiz.supplychain.model.DisruptionEvent;
import com.llvallveiz.supplychain.model.DisruptionType;
import com.llvallveiz.supplychain.model.MitigationConfig;
import com.llvallveiz.supplychain.model.ScenarioConfig;
import java.util.List;
/**
 * Built-in baseline vs disruption vs mitigated trio (mirrors examples/*.properties).
 * All three share seed 42 so they face common random numbers.
 */
public final class DemoScenarios {
    private DemoScenarios() {}
    private static ScenarioConfig base(String name) {
        return new ScenarioConfig().name(name).days(180).replications(50).seed(42)
                .retailerCount(4).dcCount(2).supplierCount(2);
    }
    private static ScenarioConfig disrupted(String name) {
        return base(name)
                .addDisruption(new DisruptionEvent(DisruptionType.SUPPLIER_OUTAGE, 60, 21, 0.9, 0))
                .addDisruption(new DisruptionEvent(DisruptionType.DEMAND_SURGE, 65, 14, 0.5))
                .addDisruption(new DisruptionEvent(DisruptionType.LEAD_TIME_SPIKE, 60, 21, 4));
    }
    public static List<ScenarioConfig> all() {
        ScenarioConfig mitigated = disrupted("mitigated")
                .mitigation(new MitigationConfig(true, 0.5, 1.8, true, 2));
        return List.of(base("baseline"), disrupted("disruption"), mitigated);
    }
}

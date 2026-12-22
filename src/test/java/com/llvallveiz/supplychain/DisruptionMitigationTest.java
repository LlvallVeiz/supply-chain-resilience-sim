package com.llvallveiz.supplychain;
import com.llvallveiz.supplychain.cli.DemoScenarios;
import com.llvallveiz.supplychain.metrics.ScenarioMetrics;
import com.llvallveiz.supplychain.sim.MonteCarloRunner;
import java.util.List;
/** The demo trio must behave the way the story says (common random numbers). */
public final class DisruptionMitigationTest {
    public static void run() {
        List<ScenarioMetrics> m = DemoScenarios.all().stream()
                .map(c -> MonteCarloRunner.run(c.replications(20))).toList();
        ScenarioMetrics baseline = m.get(0), disruption = m.get(1), mitigated = m.get(2);
        Assert.isTrue(baseline.fillRate() > 0.97, "baseline fill > 97%: " + baseline.fillRate());
        Assert.isTrue(disruption.fillRate() < baseline.fillRate() - 0.03,
                "disruption hurts fill: " + disruption.fillRate());
        Assert.isTrue(mitigated.fillRate() > disruption.fillRate() + 0.02,
                "mitigation recovers fill: " + mitigated.fillRate());
        Assert.isTrue(disruption.stockoutDays() > baseline.stockoutDays(),
                "disruption adds stockout days");
        Assert.isTrue(mitigated.costs().expedite() > 0, "mitigated pays expedite cost");
        Assert.close(0, baseline.costs().expedite(), 1e-9, "baseline pays no expedite");
        Assert.isTrue(disruption.costs().shortage() > baseline.costs().shortage(),
                "disruption shortage cost higher");
        Assert.isTrue(mitigated.recoveryDays() <= disruption.recoveryDays(),
                "mitigated recovers no slower");
        Assert.isTrue(baseline.recoveryDays() == 0, "no disruption -> recovery 0");
    }
}

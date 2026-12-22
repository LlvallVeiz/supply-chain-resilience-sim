package com.llvallveiz.supplychain;
import com.llvallveiz.supplychain.io.ConfigValidator;
import com.llvallveiz.supplychain.io.ScenarioLoader;
import com.llvallveiz.supplychain.model.DisruptionType;
import com.llvallveiz.supplychain.model.ScenarioConfig;
import java.util.Properties;
public final class ScenarioLoaderTest {
    public static void run() {
        Properties p = new Properties();
        p.setProperty("name", "custom");
        p.setProperty("days", "90");
        p.setProperty("replications", "10");
        p.setProperty("seed", "123");
        p.setProperty("policy", "REORDER_POINT");
        p.setProperty("dualSourcing", "true");
        p.setProperty("secondaryShare", "0.4");
        p.setProperty("disruption.1", "SUPPLIER_OUTAGE:30:10:0.8:0");
        p.setProperty("disruption.2", "DEMAND_SURGE:35:7:0.5");
        ScenarioConfig c = ScenarioLoader.parse(p);
        Assert.equal("custom", c.name(), "loader name");
        Assert.isTrue(c.days() == 90 && c.seed() == 123, "loader days/seed");
        Assert.isTrue(c.policyType() == ScenarioConfig.PolicyType.REORDER_POINT, "loader policy");
        Assert.isTrue(c.mitigation().dualSourcing(), "loader dual sourcing");
        Assert.close(0.4, c.mitigation().secondaryShare(), 0, "loader share");
        Assert.isTrue(c.disruptions().size() == 2, "loader disruptions");
        Assert.isTrue(c.disruptions().stream().anyMatch(
                e -> e.type() == DisruptionType.SUPPLIER_OUTAGE && e.severity() == 0.8),
                "loader outage parsed");
        Assert.isTrue(ConfigValidator.validate(c).isEmpty(), "loaded config valid");
        // Unknown keys are rejected.
        Properties bad = new Properties();
        bad.setProperty("nonsenseKey", "1");
        boolean threw = false;
        try { ScenarioLoader.parse(bad); } catch (IllegalArgumentException e) { threw = true; }
        Assert.isTrue(threw, "unknown key rejected");
        // Validator catches dual sourcing with one supplier.
        ScenarioConfig invalid = new ScenarioConfig().supplierCount(1)
                .mitigation(new com.llvallveiz.supplychain.model.MitigationConfig(
                        true, 0.5, 1.0, false, 0));
        Assert.isTrue(!ConfigValidator.validate(invalid).isEmpty(), "validator dual/single");
        // Validator catches disruption beyond horizon.
        ScenarioConfig beyond = new ScenarioConfig().days(30).addDisruption(
                new com.llvallveiz.supplychain.model.DisruptionEvent(
                        DisruptionType.DEMAND_SURGE, 25, 10, 0.5));
        Assert.isTrue(!ConfigValidator.validate(beyond).isEmpty(), "validator horizon");
    }
}

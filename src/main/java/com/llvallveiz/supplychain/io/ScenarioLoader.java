package com.llvallveiz.supplychain.io;
import com.llvallveiz.supplychain.model.DemandProfile;
import com.llvallveiz.supplychain.model.DisruptionEvent;
import com.llvallveiz.supplychain.model.DisruptionType;
import com.llvallveiz.supplychain.model.LeadTimeProfile;
import com.llvallveiz.supplychain.model.MitigationConfig;
import com.llvallveiz.supplychain.model.ScenarioConfig;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
/**
 * Loads a scenario from a {@code .properties} file. Disruptions use keys
 * {@code disruption.1}, {@code disruption.2}, ... with values
 * {@code TYPE:startDay:durationDays:severity[:targetSupplier]}.
 * Unknown keys are rejected so typos cannot silently change a run.
 */
public final class ScenarioLoader {
    private ScenarioLoader() {}
    public static ScenarioConfig load(Path path) throws IOException {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(path)) { p.load(in); }
        return parse(p);
    }
    public static ScenarioConfig parse(Properties p) {
        ScenarioConfig c = new ScenarioConfig();
        boolean dual = false, expedited = false;
        double share = 0.0, extraSs = 1.0;
        int expediteReduction = 0;
        double demandMean = 40, demandSd = 10, rLeadMean = 2, rLeadSd = 0.5;
        double dcLeadMean = 5, dcLeadSd = 1.5;
        for (String key : p.stringPropertyNames()) {
            String v = p.getProperty(key).trim();
            switch (key) {
                case "name" -> c.name(v);
                case "days" -> c.days(Integer.parseInt(v));
                case "replications" -> c.replications(Integer.parseInt(v));
                case "seed" -> c.seed(Long.parseLong(v));
                case "retailerCount" -> c.retailerCount(Integer.parseInt(v));
                case "dcCount" -> c.dcCount(Integer.parseInt(v));
                case "supplierCount" -> c.supplierCount(Integer.parseInt(v));
                case "demandMean" -> demandMean = Double.parseDouble(v);
                case "demandSd" -> demandSd = Double.parseDouble(v);
                case "retailerLeadMean" -> rLeadMean = Double.parseDouble(v);
                case "retailerLeadSd" -> rLeadSd = Double.parseDouble(v);
                case "dcLeadMean" -> dcLeadMean = Double.parseDouble(v);
                case "dcLeadSd" -> dcLeadSd = Double.parseDouble(v);
                case "serviceLevel" -> c.serviceLevel(Double.parseDouble(v));
                case "policy" -> c.policyType(ScenarioConfig.PolicyType.valueOf(v));
                case "retailerLotSize" -> c.retailerLotSize(Double.parseDouble(v));
                case "dcLotSize" -> c.dcLotSize(Double.parseDouble(v));
                case "holdingCostPerUnitDay" -> c.holdingCostPerUnitDay(Double.parseDouble(v));
                case "orderingCostPerOrder" -> c.orderingCostPerOrder(Double.parseDouble(v));
                case "shortageCostPerUnit" -> c.shortageCostPerUnit(Double.parseDouble(v));
                case "expediteCostPerUnit" -> c.expediteCostPerUnit(Double.parseDouble(v));
                case "initialRetailerInventory" -> c.initialRetailerInventory(Double.parseDouble(v));
                case "initialDcInventory" -> c.initialDcInventory(Double.parseDouble(v));
                case "dualSourcing" -> dual = Boolean.parseBoolean(v);
                case "secondaryShare" -> share = Double.parseDouble(v);
                case "extraSafetyStockFactor" -> extraSs = Double.parseDouble(v);
                case "expeditedShipping" -> expedited = Boolean.parseBoolean(v);
                case "expediteLeadReductionDays" -> expediteReduction = Integer.parseInt(v);
                default -> {
                    if (key.startsWith("disruption.")) c.addDisruption(parseDisruption(v));
                    else throw new IllegalArgumentException("unknown scenario key: " + key);
                }
            }
        }
        c.retailerDemand(new DemandProfile(demandMean, demandSd));
        c.retailerLead(new LeadTimeProfile(rLeadMean, rLeadSd));
        c.dcLead(new LeadTimeProfile(dcLeadMean, dcLeadSd));
        c.mitigation(new MitigationConfig(dual, share, extraSs, expedited, expediteReduction));
        ConfigValidator.requireValid(c);
        return c;
    }
    static DisruptionEvent parseDisruption(String v) {
        String[] parts = v.split(":");
        if (parts.length < 4 || parts.length > 5)
            throw new IllegalArgumentException("disruption must be TYPE:start:duration:severity[:supplier], got: " + v);
        return new DisruptionEvent(DisruptionType.valueOf(parts[0].trim()),
                Integer.parseInt(parts[1].trim()), Integer.parseInt(parts[2].trim()),
                Double.parseDouble(parts[3].trim()),
                parts.length == 5 ? Integer.parseInt(parts[4].trim()) : 0);
    }
}

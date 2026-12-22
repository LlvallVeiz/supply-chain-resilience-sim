package com.llvallveiz.supplychain.model;
import java.util.ArrayList;
import java.util.List;
/**
 * Full scenario definition. Mutable with fluent setters so both the
 * properties loader and programmatic demo scenarios can build one.
 * Negative initial inventory means "auto" (start at the order-up-to level).
 */
public final class ScenarioConfig {
    public enum PolicyType { REORDER_POINT, ORDER_UP_TO }
    private String name = "scenario";
    private int days = 180, replications = 30;
    private long seed = 42L;
    private int retailerCount = 4, dcCount = 2, supplierCount = 2;
    private DemandProfile retailerDemand = new DemandProfile(40, 10);
    private LeadTimeProfile retailerLead = new LeadTimeProfile(2, 0.5);
    private LeadTimeProfile dcLead = new LeadTimeProfile(5, 1.5);
    private double serviceLevel = 0.95;
    private PolicyType policyType = PolicyType.ORDER_UP_TO;
    private double retailerLotSize = 160, dcLotSize = 400;
    private double holdingCostPerUnitDay = 0.02, orderingCostPerOrder = 20;
    private double shortageCostPerUnit = 8, expediteCostPerUnit = 0.35;
    private double initialRetailerInventory = -1, initialDcInventory = -1;
    private MitigationConfig mitigation = MitigationConfig.none();
    private final List<DisruptionEvent> disruptions = new ArrayList<>();

    public String name() { return name; }
    public int days() { return days; }
    public int replications() { return replications; }
    public long seed() { return seed; }
    public int retailerCount() { return retailerCount; }
    public int dcCount() { return dcCount; }
    public int supplierCount() { return supplierCount; }
    public DemandProfile retailerDemand() { return retailerDemand; }
    public LeadTimeProfile retailerLead() { return retailerLead; }
    public LeadTimeProfile dcLead() { return dcLead; }
    public double serviceLevel() { return serviceLevel; }
    public PolicyType policyType() { return policyType; }
    public double retailerLotSize() { return retailerLotSize; }
    public double dcLotSize() { return dcLotSize; }
    public double holdingCostPerUnitDay() { return holdingCostPerUnitDay; }
    public double orderingCostPerOrder() { return orderingCostPerOrder; }
    public double shortageCostPerUnit() { return shortageCostPerUnit; }
    public double expediteCostPerUnit() { return expediteCostPerUnit; }
    public double initialRetailerInventory() { return initialRetailerInventory; }
    public double initialDcInventory() { return initialDcInventory; }
    public MitigationConfig mitigation() { return mitigation; }
    public List<DisruptionEvent> disruptions() { return List.copyOf(disruptions); }

    public ScenarioConfig name(String v) { name = v; return this; }
    public ScenarioConfig days(int v) { days = v; return this; }
    public ScenarioConfig replications(int v) { replications = v; return this; }
    public ScenarioConfig seed(long v) { seed = v; return this; }
    public ScenarioConfig retailerCount(int v) { retailerCount = v; return this; }
    public ScenarioConfig dcCount(int v) { dcCount = v; return this; }
    public ScenarioConfig supplierCount(int v) { supplierCount = v; return this; }
    public ScenarioConfig retailerDemand(DemandProfile v) { retailerDemand = v; return this; }
    public ScenarioConfig retailerLead(LeadTimeProfile v) { retailerLead = v; return this; }
    public ScenarioConfig dcLead(LeadTimeProfile v) { dcLead = v; return this; }
    public ScenarioConfig serviceLevel(double v) { serviceLevel = v; return this; }
    public ScenarioConfig policyType(PolicyType v) { policyType = v; return this; }
    public ScenarioConfig retailerLotSize(double v) { retailerLotSize = v; return this; }
    public ScenarioConfig dcLotSize(double v) { dcLotSize = v; return this; }
    public ScenarioConfig holdingCostPerUnitDay(double v) { holdingCostPerUnitDay = v; return this; }
    public ScenarioConfig orderingCostPerOrder(double v) { orderingCostPerOrder = v; return this; }
    public ScenarioConfig shortageCostPerUnit(double v) { shortageCostPerUnit = v; return this; }
    public ScenarioConfig expediteCostPerUnit(double v) { expediteCostPerUnit = v; return this; }
    public ScenarioConfig initialRetailerInventory(double v) { initialRetailerInventory = v; return this; }
    public ScenarioConfig initialDcInventory(double v) { initialDcInventory = v; return this; }
    public ScenarioConfig mitigation(MitigationConfig v) { mitigation = v; return this; }
    public ScenarioConfig addDisruption(DisruptionEvent e) { disruptions.add(e); return this; }
    /** Retailers served by DC {@code dc} under round-robin assignment. */
    public int retailersServedBy(int dc) {
        int n = 0;
        for (int r = 0; r < retailerCount; r++) if (r % dcCount == dc) n++;
        return n;
    }
}

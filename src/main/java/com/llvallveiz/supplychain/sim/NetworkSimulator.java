package com.llvallveiz.supplychain.sim;
import com.llvallveiz.supplychain.metrics.BullwhipCalculator;
import com.llvallveiz.supplychain.metrics.CostBreakdown;
import com.llvallveiz.supplychain.metrics.RecoveryAnalyzer;
import com.llvallveiz.supplychain.model.DailyRecord;
import com.llvallveiz.supplychain.model.MitigationConfig;
import com.llvallveiz.supplychain.model.ScenarioConfig;
import com.llvallveiz.supplychain.policy.InventoryPolicy;
import com.llvallveiz.supplychain.policy.PolicyFactory;
import com.llvallveiz.supplychain.policy.SafetyStockCalculator;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
/**
 * Daily discrete-time simulation of suppliers -&gt; DCs -&gt; retailers.
 * Retailers face stochastic demand (lost sales on shortage) and order from
 * their assigned DC; DCs order from suppliers (optionally dual-sourced).
 * Unfilled retailer orders wait as DC backlog and ship when stock arrives.
 * Deterministic for a given scenario seed.
 */
public final class NetworkSimulator {
    private record Shipment(int arrivalDay, double qty, int destIndex, boolean toRetailer) {}
    private final ScenarioConfig cfg;
    private final DisruptionEngine disruptions;
    public NetworkSimulator(ScenarioConfig cfg) {
        this.cfg = cfg;
        this.disruptions = new DisruptionEngine(cfg.disruptions());
    }
    // Echelon policy parameters (safety stock scaled by the mitigation lever).
    private double retailerSafetyStock() {
        return cfg.mitigation().extraSafetyStockFactor() * SafetyStockCalculator.safetyStock(
                cfg.serviceLevel(), cfg.retailerDemand().meanPerDay(),
                cfg.retailerDemand().standardDeviation(),
                cfg.retailerLead().meanDays(), cfg.retailerLead().standardDeviationDays());
    }
    private double retailerRop() {
        return cfg.retailerDemand().meanPerDay() * cfg.retailerLead().meanDays() + retailerSafetyStock();
    }
    private double retailerOrderUpTo() {
        return cfg.retailerDemand().meanPerDay() * (cfg.retailerLead().meanDays() + 1) + retailerSafetyStock();
    }
    private double dcMeanDemand(int dc) {
        return cfg.retailersServedBy(dc) * cfg.retailerDemand().meanPerDay();
    }
    private double dcDemandSd(int dc) {
        return Math.sqrt(cfg.retailersServedBy(dc)) * cfg.retailerDemand().standardDeviation();
    }
    private double dcSafetyStock(int dc) {
        return cfg.mitigation().extraSafetyStockFactor() * SafetyStockCalculator.safetyStock(
                cfg.serviceLevel(), dcMeanDemand(dc), dcDemandSd(dc),
                cfg.dcLead().meanDays(), cfg.dcLead().standardDeviationDays());
    }
    private double dcRop(int dc) { return dcMeanDemand(dc) * cfg.dcLead().meanDays() + dcSafetyStock(dc); }
    private double dcOrderUpTo(int dc) {
        return dcMeanDemand(dc) * (cfg.dcLead().meanDays() + 1) + dcSafetyStock(dc);
    }
    public ReplicationOutcome runReplication(long replicationSeed) {
        Random rng = new Random(replicationSeed);
        DemandGenerator demandGen = new DemandGenerator(cfg.retailerDemand());
        LeadTimeSampler retailerLead = new LeadTimeSampler(cfg.retailerLead());
        LeadTimeSampler dcLead = new LeadTimeSampler(cfg.dcLead());
        InventoryPolicy retailerPolicy = PolicyFactory.create(cfg.policyType(), cfg.retailerLotSize());
        InventoryPolicy dcPolicy = PolicyFactory.create(cfg.policyType(), cfg.dcLotSize());
        MitigationConfig mit = cfg.mitigation();

        InventoryState[] retailers = new InventoryState[cfg.retailerCount()];
        InventoryState[] dcs = new InventoryState[cfg.dcCount()];
        double initialInventory = 0;
        for (int r = 0; r < retailers.length; r++) {
            double init = cfg.initialRetailerInventory() >= 0
                    ? cfg.initialRetailerInventory() : retailerOrderUpTo();
            retailers[r] = new InventoryState(init); initialInventory += init;
        }
        for (int d = 0; d < dcs.length; d++) {
            double init = cfg.initialDcInventory() >= 0 ? cfg.initialDcInventory() : dcOrderUpTo(d);
            dcs[d] = new InventoryState(init); initialInventory += init;
        }
        double[] pendingOwed = new double[cfg.retailerCount()]; // DC backlog per retailer
        List<Shipment> shipments = new ArrayList<>();
        List<DailyRecord> daily = new ArrayList<>();
        double totalDemand = 0, totalFulfilled = 0, totalShortage = 0, supplierShipped = 0;
        double holding = 0, ordering = 0, shortageCost = 0, expediteCost = 0;
        int stockoutDays = 0, orderCount = 0;

        for (int day = 0; day < cfg.days(); day++) {
            // 1) Arrivals.
            for (Shipment s : shipments) {
                if (s.arrivalDay() == day) {
                    if (s.toRetailer()) retailers[s.destIndex()].receive(s.qty());
                    else dcs[s.destIndex()].receive(s.qty());
                }
            }
            // 2) DCs ship backlog owed to retailers.
            shipPending(day, rng, retailerLead, retailers, dcs, pendingOwed, shipments);
            // 3) Retailer demand (lost sales).
            double dayDemand = 0, dayFulfilled = 0, dayShortage = 0;
            double surge = disruptions.demandMultiplier(day);
            for (int r = 0; r < retailers.length; r++) {
                double demand = demandGen.next(rng, surge);
                double fulfilled = retailers[r].take(demand);
                dayDemand += demand; dayFulfilled += fulfilled;
                dayShortage += demand - fulfilled;
            }
            if (dayShortage > 1e-9) stockoutDays++;
            totalDemand += dayDemand; totalFulfilled += dayFulfilled; totalShortage += dayShortage;
            shortageCost += dayShortage * cfg.shortageCostPerUnit();
            // 4) Retailers review and order from their DC.
            double dayRetailerOrders = 0;
            for (int r = 0; r < retailers.length; r++) {
                double ip = retailers[r].position(-pendingOwed[r]);
                double qty = retailerPolicy.orderQuantity(ip, retailerRop(), retailerOrderUpTo());
                if (qty > 1e-9) {
                    pendingOwed[r] += qty; dayRetailerOrders += qty;
                    ordering += cfg.orderingCostPerOrder(); orderCount++;
                }
            }
            shipPending(day, rng, retailerLead, retailers, dcs, pendingOwed, shipments);
            // 5) DCs review and order from suppliers.
            double dayDcOrders = 0;
            for (int d = 0; d < dcs.length; d++) {
                double backlog = 0;
                for (int r = 0; r < retailers.length; r++)
                    if (r % cfg.dcCount() == d) backlog += pendingOwed[r];
                double ip = dcs[d].position(backlog);
                double qty = dcPolicy.orderQuantity(ip, dcRop(d), dcOrderUpTo(d));
                if (qty <= 1e-9) continue;
                dayDcOrders += qty; ordering += cfg.orderingCostPerOrder(); orderCount++;
                if (mit.expeditedShipping()) expediteCost += qty * cfg.expediteCostPerUnit();
                double secondaryQty = mit.dualSourcing() && cfg.supplierCount() > 1
                        ? qty * mit.secondaryShare() : 0.0;
                supplierShipped += placeSupplierOrder(day, rng, dcLead, d, 0, qty - secondaryQty,
                        dcs, shipments);
                if (secondaryQty > 0)
                    supplierShipped += placeSupplierOrder(day, rng, dcLead, d, 1, secondaryQty,
                            dcs, shipments);
            }
            // 6) Holding cost + daily record.
            double retailerInv = 0, dcInv = 0;
            for (InventoryState s : retailers) retailerInv += s.onHand();
            for (InventoryState s : dcs) dcInv += s.onHand();
            holding += (retailerInv + dcInv) * cfg.holdingCostPerUnitDay();
            daily.add(new DailyRecord(day, dayDemand, dayFulfilled, dayShortage,
                    retailerInv, dcInv, dayRetailerOrders, dayDcOrders));
        }
        double endingOnHand = 0;
        for (InventoryState s : retailers) endingOnHand += s.onHand();
        for (InventoryState s : dcs) endingOnHand += s.onHand();
        double endingInTransit = shipments.stream()
                .filter(s -> s.arrivalDay() >= cfg.days()).mapToDouble(Shipment::qty).sum();
        List<Double> demandSeries = daily.stream().map(DailyRecord::demand).toList();
        double retailerBullwhip = BullwhipCalculator.ratio(
                daily.stream().map(DailyRecord::retailerOrders).toList(), demandSeries);
        double dcBullwhip = BullwhipCalculator.ratio(
                daily.stream().map(DailyRecord::dcOrders).toList(), demandSeries);
        RecoveryAnalyzer.Recovery recovery = RecoveryAnalyzer.analyze(
                daily, disruptions.firstStartDay(), disruptions.lastEndDay());
        return new ReplicationOutcome(daily, totalDemand, totalFulfilled, totalShortage,
                stockoutDays, orderCount,
                new CostBreakdown(holding, ordering, shortageCost, expediteCost),
                initialInventory, supplierShipped, endingOnHand, endingInTransit,
                retailerBullwhip, dcBullwhip, recovery.daysToRecover(), recovery.recovered());
    }
    private void shipPending(int day, Random rng, LeadTimeSampler lead, InventoryState[] retailers,
                             InventoryState[] dcs, double[] pendingOwed, List<Shipment> shipments) {
        for (int r = 0; r < retailers.length; r++) {
            if (pendingOwed[r] <= 1e-9) continue;
            int dc = r % cfg.dcCount();
            double shipped = dcs[dc].take(pendingOwed[r]);
            if (shipped <= 1e-9) continue;
            pendingOwed[r] -= shipped;
            retailers[r].addPipeline(shipped);
            shipments.add(new Shipment(day + lead.next(rng, 0, 0), shipped, r, true));
        }
    }
    /** Places one supplier portion; returns units committed (for conservation). */
    private double placeSupplierOrder(int day, Random rng, LeadTimeSampler lead, int dc,
                                      int supplier, double qty, InventoryState[] dcs,
                                      List<Shipment> shipments) {
        if (qty <= 1e-9) return 0.0;
        MitigationConfig mit = cfg.mitigation();
        int reduction = mit.expeditedShipping() ? mit.expediteLeadReductionDays() : 0;
        double spike = disruptions.leadTimeSpikeDays(day);
        double outage = disruptions.outageSeverity(day, supplier);
        double lost = qty * outage;
        double normal = qty - lost;
        if (normal > 1e-9) {
            dcs[dc].addPipeline(normal);
            shipments.add(new Shipment(day + lead.next(rng, spike, reduction), normal, dc, false));
        }
        if (lost > 1e-9) {
            dcs[dc].addPipeline(lost);
            if (mit.dualSourcing() && supplier == 0 && cfg.supplierCount() > 1) {
                // Reroute the lost primary portion to the secondary supplier.
                double secondaryOutage = disruptions.outageSeverity(day, 1);
                int arrival = secondaryOutage > 0
                        ? disruptions.outageEndDay(day, 1) + lead.next(rng, spike, reduction)
                        : day + lead.next(rng, spike, reduction);
                shipments.add(new Shipment(arrival, lost, dc, false));
            } else {
                // Single-sourced: the lost portion only ships after the outage.
                int arrival = disruptions.outageEndDay(day, supplier)
                        + lead.next(rng, spike, reduction);
                shipments.add(new Shipment(arrival, lost, dc, false));
            }
        }
        return qty;
    }
}

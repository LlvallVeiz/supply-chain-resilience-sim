package com.llvallveiz.supplychain;
import com.llvallveiz.supplychain.policy.SafetyStockCalculator;
/** Hand-computed policy mathematics. */
public final class SafetyStockTest {
    public static void run() {
        // z-scores from standard Normal tables.
        Assert.close(1.644854, SafetyStockCalculator.zScore(0.95), 1e-5, "z(0.95)");
        Assert.close(1.959964, SafetyStockCalculator.zScore(0.975), 1e-5, "z(0.975)");
        Assert.close(2.326348, SafetyStockCalculator.zScore(0.99), 1e-5, "z(0.99)");
        Assert.close(0.0, SafetyStockCalculator.zScore(0.5), 1e-6, "z(0.5)");
        Assert.close(-1.644854, SafetyStockCalculator.zScore(0.05), 1e-5, "z(0.05) symmetry");
        // Hand check: dbar=40, sd_d=10, L=5, sd_L=1.5
        // sigma_LTD = sqrt(5*100 + 1600*2.25) = sqrt(4100) = 64.031242...
        Assert.close(Math.sqrt(4100),
                SafetyStockCalculator.demandDuringLeadTimeSd(40, 10, 5, 1.5), 1e-9, "sigma_LTD");
        double ss = 1.6448536269514722 * Math.sqrt(4100);
        Assert.close(ss, SafetyStockCalculator.safetyStock(0.95, 40, 10, 5, 1.5), 1e-4, "safety stock");
        Assert.close(200 + ss, SafetyStockCalculator.reorderPoint(0.95, 40, 10, 5, 1.5), 1e-4, "ROP");
        Assert.close(240 + ss,
                SafetyStockCalculator.orderUpToLevel(0.95, 40, 10, 5, 1.5, 1), 1e-4, "order-up-to R=1");
        // Zero variability -> zero safety stock at any service level.
        Assert.close(0, SafetyStockCalculator.safetyStock(0.99, 40, 0, 5, 0), 1e-12, "zero-variance SS");
        // Demand variability only: sqrt(L)*sd_d*z.
        Assert.close(1.644854 * Math.sqrt(5) * 10,
                SafetyStockCalculator.safetyStock(0.95, 40, 10, 5, 0), 1e-3, "demand-only SS");
        // Lead-time variability only: dbar*sd_L*z.
        Assert.close(1.644854 * 40 * 1.5,
                SafetyStockCalculator.safetyStock(0.95, 40, 0, 5, 1.5), 1e-3, "lead-time-only SS");
        // Higher service level -> strictly more safety stock.
        Assert.isTrue(SafetyStockCalculator.safetyStock(0.99, 40, 10, 5, 1.5)
                > SafetyStockCalculator.safetyStock(0.90, 40, 10, 5, 1.5), "SS increases with service");
        boolean threw = false;
        try { SafetyStockCalculator.zScore(1.0); } catch (IllegalArgumentException e) { threw = true; }
        Assert.isTrue(threw, "zScore rejects p=1");
    }
}

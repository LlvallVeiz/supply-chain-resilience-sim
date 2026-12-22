package com.llvallveiz.supplychain.policy;
/**
 * Textbook safety-stock mathematics for combined demand and lead-time
 * variability (see docs/RESEARCH.md):
 * <pre>
 *   sigma_LTD = sqrt(L * sigma_d^2 + dbar^2 * sigma_L^2)
 *   safety stock = z(service level) * sigma_LTD
 *   reorder point = dbar * L + safety stock
 *   order-up-to S = dbar * (L + review period) + safety stock
 * </pre>
 */
public final class SafetyStockCalculator {
    private SafetyStockCalculator() {}
    public static double demandDuringLeadTimeSd(double meanDailyDemand, double demandSd,
                                                double meanLeadDays, double leadSdDays) {
        return Math.sqrt(meanLeadDays * demandSd * demandSd
                + meanDailyDemand * meanDailyDemand * leadSdDays * leadSdDays);
    }
    public static double safetyStock(double serviceLevel, double meanDailyDemand, double demandSd,
                                     double meanLeadDays, double leadSdDays) {
        return zScore(serviceLevel)
                * demandDuringLeadTimeSd(meanDailyDemand, demandSd, meanLeadDays, leadSdDays);
    }
    public static double reorderPoint(double serviceLevel, double meanDailyDemand, double demandSd,
                                      double meanLeadDays, double leadSdDays) {
        return meanDailyDemand * meanLeadDays
                + safetyStock(serviceLevel, meanDailyDemand, demandSd, meanLeadDays, leadSdDays);
    }
    public static double orderUpToLevel(double serviceLevel, double meanDailyDemand, double demandSd,
                                        double meanLeadDays, double leadSdDays, double reviewPeriodDays) {
        return meanDailyDemand * (meanLeadDays + reviewPeriodDays)
                + safetyStock(serviceLevel, meanDailyDemand, demandSd, meanLeadDays, leadSdDays);
    }
    /**
     * Inverse standard-Normal CDF (Acklam's rational approximation,
     * |error| &lt; 1.15e-9 in the central region). No external dependency.
     */
    public static double zScore(double p) {
        if (p <= 0.0 || p >= 1.0) throw new IllegalArgumentException("service level must be in (0,1)");
        final double[] a = {-3.969683028665376e+01, 2.209460984245205e+02, -2.759285984469534e+02,
                1.383577518672690e+02, -3.066479806614716e+01, 2.506628277459239e+00};
        final double[] b = {-5.447609879822406e+01, 1.615858368580409e+02, -1.556989798598866e+02,
                6.680131188771972e+01, -1.328068155288572e+01};
        final double[] c = {-7.784894002430293e-03, -3.223964580411365e-01, -2.400758277161838e+00,
                -2.549732539343734e+00, 4.374664141464968e+00, 2.938163982698783e+00};
        final double[] d = {7.784695709041462e-03, 3.224671290700398e-01,
                2.445134137142996e+00, 3.754408661907416e+00};
        final double plow = 0.02425, phigh = 1 - plow;
        double q, r, x;
        if (p < plow) {
            q = Math.sqrt(-2 * Math.log(p));
            x = (((((c[0]*q+c[1])*q+c[2])*q+c[3])*q+c[4])*q+c[5])
                 / ((((d[0]*q+d[1])*q+d[2])*q+d[3])*q+1);
        } else if (p <= phigh) {
            q = p - 0.5; r = q * q;
            x = (((((a[0]*r+a[1])*r+a[2])*r+a[3])*r+a[4])*r+a[5]) * q
                 / (((((b[0]*r+b[1])*r+b[2])*r+b[3])*r+b[4])*r+1);
        } else {
            q = Math.sqrt(-2 * Math.log(1 - p));
            x = -(((((c[0]*q+c[1])*q+c[2])*q+c[3])*q+c[4])*q+c[5])
                   / ((((d[0]*q+d[1])*q+d[2])*q+d[3])*q+1);
        }
        // Two Newton refinements against an erf-based CDF (Abramowitz &
        // Stegun 7.1.26) bring the Acklam estimate to ~1e-7 accuracy.
        for (int i = 0; i < 2; i++) {
            double pdf = Math.exp(-x * x / 2) / Math.sqrt(2 * Math.PI);
            x -= (normalCdf(x) - p) / pdf;
        }
        return x;
    }
    static double normalCdf(double x) {
        double sign = x < 0 ? -1 : 1;
        double t = 1.0 / (1.0 + 0.3275911 * Math.abs(x) / Math.sqrt(2));
        double y = 1.0 - (((((1.061405429 * t - 1.453152027) * t) + 1.421413741) * t
                - 0.284496736) * t + 0.254829592) * t * Math.exp(-x * x / 2);
        return 0.5 * (1.0 + sign * y);
    }
}

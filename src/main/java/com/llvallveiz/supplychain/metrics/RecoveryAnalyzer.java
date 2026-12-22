package com.llvallveiz.supplychain.metrics;
import com.llvallveiz.supplychain.model.DailyRecord;
import java.util.List;
/**
 * Time-to-recover: days from disruption start until the trailing 7-day fill
 * rate is back at or above 95% (searched from the disruption end onward).
 */
public final class RecoveryAnalyzer {
    public static final double RECOVERY_FILL_THRESHOLD = 0.95;
    public static final int WINDOW_DAYS = 7;
    private RecoveryAnalyzer() {}
    public record Recovery(int daysToRecover, boolean recovered) {}
    public static Recovery analyze(List<DailyRecord> daily, int disruptionStart, int disruptionEnd) {
        if (disruptionStart < 0) return new Recovery(0, true);
        for (int day = Math.max(disruptionEnd, WINDOW_DAYS - 1); day < daily.size(); day++) {
            double demand = 0, fulfilled = 0;
            for (int d = day - WINDOW_DAYS + 1; d <= day; d++) {
                demand += daily.get(d).demand();
                fulfilled += daily.get(d).fulfilled();
            }
            if (demand > 0 && fulfilled / demand >= RECOVERY_FILL_THRESHOLD)
                return new Recovery(day - disruptionStart + 1, true);
        }
        return new Recovery(daily.size() - disruptionStart, false);
    }
}

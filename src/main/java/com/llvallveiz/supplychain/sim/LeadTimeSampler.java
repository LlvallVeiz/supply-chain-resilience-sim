package com.llvallveiz.supplychain.sim;
import com.llvallveiz.supplychain.model.LeadTimeProfile;
import java.util.Random;
/** Seeded lead-time sampling in whole days, minimum one day. */
public final class LeadTimeSampler {
    private final LeadTimeProfile profile;
    public LeadTimeSampler(LeadTimeProfile profile) { this.profile = profile; }
    public int next(Random rng, double extraDays, int reductionDays) {
        double raw = profile.standardDeviationDays() == 0
                ? profile.meanDays()
                : profile.meanDays() + profile.standardDeviationDays() * rng.nextGaussian();
        return Math.max(1, (int) Math.round(raw + extraDays - reductionDays));
    }
}

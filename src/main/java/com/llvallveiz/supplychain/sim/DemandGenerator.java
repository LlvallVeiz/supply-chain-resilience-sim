package com.llvallveiz.supplychain.sim;
import com.llvallveiz.supplychain.model.DemandProfile;
import java.util.Random;
/** Seeded daily demand sampling: Normal(mean, sd) truncated at zero. */
public final class DemandGenerator {
    private final DemandProfile profile;
    public DemandGenerator(DemandProfile profile) { this.profile = profile; }
    public double next(Random rng, double surgeMultiplier) {
        double base = profile.standardDeviation() == 0
                ? profile.meanPerDay()
                : profile.meanPerDay() + profile.standardDeviation() * rng.nextGaussian();
        return Math.max(0.0, base) * surgeMultiplier;
    }
}

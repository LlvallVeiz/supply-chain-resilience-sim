package com.llvallveiz.supplychain;
/** Plain-main test harness: runs every suite, exits non-zero on failure. */
public final class TestMain {
    public static void main(String[] args) throws Exception {
        SafetyStockTest.run();          System.out.println("SafetyStockTest OK");
        PolicyTest.run();               System.out.println("PolicyTest OK");
        DeterministicRunTest.run();     System.out.println("DeterministicRunTest OK");
        ConservationTest.run();         System.out.println("ConservationTest OK");
        DisruptionMitigationTest.run(); System.out.println("DisruptionMitigationTest OK");
        MetricsTest.run();              System.out.println("MetricsTest OK");
        ScenarioLoaderTest.run();       System.out.println("ScenarioLoaderTest OK");
        ExportTest.run();               System.out.println("ExportTest OK");
        System.out.println("ALL TESTS PASSED (" + Assert.checks + " checks)");
    }
}

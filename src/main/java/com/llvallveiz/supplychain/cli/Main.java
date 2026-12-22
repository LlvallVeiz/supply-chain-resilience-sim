package com.llvallveiz.supplychain.cli;
import com.llvallveiz.supplychain.io.ConfigValidator;
import com.llvallveiz.supplychain.io.CsvExporter;
import com.llvallveiz.supplychain.io.MarkdownReportWriter;
import com.llvallveiz.supplychain.io.ScenarioLoader;
import com.llvallveiz.supplychain.metrics.ScenarioMetrics;
import com.llvallveiz.supplychain.model.ScenarioConfig;
import com.llvallveiz.supplychain.policy.SafetyStockCalculator;
import com.llvallveiz.supplychain.sim.MonteCarloRunner;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
/**
 * CLI entry point.
 * <pre>
 *   demo [outDir]                          baseline vs disruption vs mitigated
 *   run &lt;config.properties&gt; [outDir]       one scenario
 *   compare &lt;outDir&gt; &lt;cfg1&gt; &lt;cfg2&gt; [...]  several scenarios side by side
 *   validate &lt;config.properties&gt;           check a config without running
 *   hand-check                             print hand-verifiable policy maths
 * </pre>
 */
public final class Main {
    private Main() {}
    public static void main(String[] argv) throws Exception {
        CliOptions opt = CliOptions.parse(argv);
        switch (opt.command()) {
            case "demo" -> runAndExport(DemoScenarios.all(), opt.argAsPath(0, "examples/outputs"));
            case "run" -> {
                opt.requireArgs(1, "run <config.properties> [outDir]");
                ScenarioConfig cfg = ScenarioLoader.load(Path.of(opt.args().get(0)));
                runAndExport(List.of(cfg), opt.argAsPath(1, "examples/outputs"));
            }
            case "compare" -> {
                opt.requireArgs(2, "compare <outDir> <cfg1> <cfg2> [...]");
                List<ScenarioConfig> configs = new ArrayList<>();
                for (int i = 1; i < opt.args().size(); i++)
                    configs.add(ScenarioLoader.load(Path.of(opt.args().get(i))));
                runAndExport(configs, Path.of(opt.args().get(0)));
            }
            case "validate" -> {
                opt.requireArgs(1, "validate <config.properties>");
                ScenarioConfig cfg = ScenarioLoader.load(Path.of(opt.args().get(0)));
                List<String> errors = ConfigValidator.validate(cfg);
                if (errors.isEmpty()) System.out.println("OK: " + cfg.name() + " is a valid scenario");
                else { errors.forEach(e -> System.out.println("ERROR: " + e)); System.exit(1); }
            }
            case "hand-check" -> handCheck();
            default -> printHelp();
        }
    }
    private static void runAndExport(List<ScenarioConfig> configs, Path outDir) throws Exception {
        List<ScenarioMetrics> all = new ArrayList<>();
        for (ScenarioConfig cfg : configs) {
            ConfigValidator.requireValid(cfg);
            ScenarioMetrics m = MonteCarloRunner.run(cfg);
            all.add(m);
            System.out.printf(Locale.ROOT,
                    "%-12s fill=%.2f%% stockoutDays=%.1f totalCost=%.2f bullwhipDC=%.2f recoveryDays=%.1f%n",
                    m.scenario(), m.fillRate() * 100, m.stockoutDays(), m.costs().total(),
                    m.dcBullwhip(), m.recoveryDays());
        }
        System.out.println("wrote " + CsvExporter.writeSummary(outDir, all));
        for (ScenarioMetrics m : all) System.out.println("wrote " + CsvExporter.writeDaily(outDir, m));
        System.out.println("wrote " + MarkdownReportWriter.write(outDir, all));
    }
    /** Numbers a reader can verify with a pocket calculator (see docs/DESIGN.md). */
    private static void handCheck() {
        double service = 0.95, dbar = 40, sdD = 10, lead = 5, sdL = 1.5;
        System.out.printf(Locale.ROOT, "z(0.95)              = %.6f%n", SafetyStockCalculator.zScore(service));
        System.out.printf(Locale.ROOT, "sigma demand-in-LT   = %.4f units%n",
                SafetyStockCalculator.demandDuringLeadTimeSd(dbar, sdD, lead, sdL));
        System.out.printf(Locale.ROOT, "safety stock         = %.4f units%n",
                SafetyStockCalculator.safetyStock(service, dbar, sdD, lead, sdL));
        System.out.printf(Locale.ROOT, "reorder point        = %.4f units%n",
                SafetyStockCalculator.reorderPoint(service, dbar, sdD, lead, sdL));
        System.out.printf(Locale.ROOT, "order-up-to (R=1)    = %.4f units%n",
                SafetyStockCalculator.orderUpToLevel(service, dbar, sdD, lead, sdL, 1));
    }
    private static void printHelp() {
        System.out.println("""
                supply-chain-resilience-sim
                  demo [outDir]
                  run <config.properties> [outDir]
                  compare <outDir> <cfg1> <cfg2> [...]
                  validate <config.properties>
                  hand-check""");
    }
}

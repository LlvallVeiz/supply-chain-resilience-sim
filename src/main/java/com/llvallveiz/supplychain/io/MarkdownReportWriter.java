package com.llvallveiz.supplychain.io;
import com.llvallveiz.supplychain.metrics.ScenarioMetrics;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
/** Human-readable scenario-comparison report (Markdown table + takeaways). */
public final class MarkdownReportWriter {
    private MarkdownReportWriter() {}
    public static Path write(Path outDir, List<ScenarioMetrics> all) throws IOException {
        Files.createDirectories(outDir);
        StringBuilder sb = new StringBuilder();
        sb.append("# Supply Chain Resilience — Scenario Comparison\n\n");
        if (!all.isEmpty())
            sb.append(String.format(Locale.ROOT,
                    "Monte Carlo means over %d replications x %d days (seeded, reproducible).%n%n",
                    all.get(0).replications(), all.get(0).days()));
        sb.append("| Scenario | Fill rate | Stockout days | Total cost | Holding | Ordering | Shortage | Expedite | Bullwhip (retailer/DC) | Recovery days |\n");
        sb.append("|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|\n");
        for (ScenarioMetrics m : all) {
            sb.append(String.format(Locale.ROOT,
                    "| %s | %.2f%% | %.1f | %.2f | %.2f | %.2f | %.2f | %.2f | %.2f / %.2f | %.1f |\n",
                    m.scenario(), m.fillRate() * 100, m.stockoutDays(), m.costs().total(),
                    m.costs().holding(), m.costs().ordering(), m.costs().shortage(),
                    m.costs().expedite(), m.retailerBullwhip(), m.dcBullwhip(), m.recoveryDays()));
        }
        sb.append("\n## How to read this\n\n")
          .append("- **Fill rate** is fulfilled / demanded units at retailers (lost-sales model).\n")
          .append("- **Bullwhip ratio** above 1 means upstream order variance exceeds demand variance.\n")
          .append("- **Recovery days** counts from disruption start until the trailing 7-day fill rate returns to >= 95%.\n")
          .append("- Costs are in scenario currency units; compare scenarios, not absolute values.\n");
        Path file = outDir.resolve("report.md");
        Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
        return file;
    }
}

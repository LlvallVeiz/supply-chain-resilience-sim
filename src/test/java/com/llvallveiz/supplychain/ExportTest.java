package com.llvallveiz.supplychain;
import com.llvallveiz.supplychain.cli.DemoScenarios;
import com.llvallveiz.supplychain.io.CsvExporter;
import com.llvallveiz.supplychain.io.MarkdownReportWriter;
import com.llvallveiz.supplychain.metrics.ScenarioMetrics;
import com.llvallveiz.supplychain.sim.MonteCarloRunner;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
public final class ExportTest {
    public static void run() throws Exception {
        Path dir = Files.createTempDirectory("sc-export-test");
        List<ScenarioMetrics> all = DemoScenarios.all().stream()
                .map(c -> MonteCarloRunner.run(c.days(60).replications(3))).toList();
        Path summary = CsvExporter.writeSummary(dir, all);
        List<String> lines = Files.readAllLines(summary);
        Assert.isTrue(lines.size() == 4, "summary header + 3 rows");
        Assert.isTrue(lines.get(0).startsWith("scenario,replications"), "summary header");
        Assert.isTrue(lines.get(1).startsWith("baseline,"), "summary baseline row");
        Path daily = CsvExporter.writeDaily(dir, all.get(0));
        Assert.isTrue(Files.readAllLines(daily).size() == 61, "daily header + 60 rows");
        Path report = MarkdownReportWriter.write(dir, all);
        String md = Files.readString(report);
        Assert.isTrue(md.contains("| baseline |") && md.contains("Fill rate"), "report table");
    }
}

package com.llvallveiz.supplychain.io;
import com.llvallveiz.supplychain.metrics.ScenarioMetrics;
import com.llvallveiz.supplychain.model.DailyRecord;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
/** Writes summary + per-scenario mean daily series as CSV. */
public final class CsvExporter {
    private CsvExporter() {}
    public static Path writeSummary(Path outDir, List<ScenarioMetrics> all) throws IOException {
        Files.createDirectories(outDir);
        StringBuilder sb = new StringBuilder();
        sb.append("scenario,replications,days,fill_rate,stockout_days,holding_cost,ordering_cost,")
          .append("shortage_cost,expedite_cost,total_cost,retailer_bullwhip,dc_bullwhip,")
          .append("recovery_days,recovery_rate,avg_retailer_inventory,avg_dc_inventory,")
          .append("total_demand,total_shortage\n");
        for (ScenarioMetrics m : all) {
            sb.append(String.format(Locale.ROOT,
                    "%s,%d,%d,%.6f,%.3f,%.2f,%.2f,%.2f,%.2f,%.2f,%.4f,%.4f,%.2f,%.3f,%.2f,%.2f,%.2f,%.2f%n",
                    m.scenario(), m.replications(), m.days(), m.fillRate(), m.stockoutDays(),
                    m.costs().holding(), m.costs().ordering(), m.costs().shortage(),
                    m.costs().expedite(), m.costs().total(), m.retailerBullwhip(), m.dcBullwhip(),
                    m.recoveryDays(), m.recoveryRate(), m.avgRetailerInventory(),
                    m.avgDcInventory(), m.totalDemand(), m.totalShortage()));
        }
        Path file = outDir.resolve("summary.csv");
        Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
        return file;
    }
    public static Path writeDaily(Path outDir, ScenarioMetrics m) throws IOException {
        Files.createDirectories(outDir);
        StringBuilder sb = new StringBuilder(
                "day,demand,fulfilled,shortage,retailer_inventory,dc_inventory,retailer_orders,dc_orders,fill_rate\n");
        for (DailyRecord r : m.dailyMean()) {
            sb.append(String.format(Locale.ROOT, "%d,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.6f%n",
                    r.day(), r.demand(), r.fulfilled(), r.shortage(), r.retailerInventory(),
                    r.dcInventory(), r.retailerOrders(), r.dcOrders(), r.dailyFillRate()));
        }
        Path file = outDir.resolve("daily_" + m.scenario() + ".csv");
        Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
        return file;
    }
}

package com.llvallveiz.supplychain.cli;
import java.nio.file.Path;
import java.util.List;
/** Parsed command line: a command plus its positional arguments. */
public record CliOptions(String command, List<String> args) {
    public static CliOptions parse(String[] argv) {
        if (argv.length == 0) return new CliOptions("help", List.of());
        return new CliOptions(argv[0], List.of(argv).subList(1, argv.length));
    }
    public Path argAsPath(int i, String fallback) {
        return Path.of(args.size() > i ? args.get(i) : fallback);
    }
    public void requireArgs(int n, String usage) {
        if (args.size() < n) throw new IllegalArgumentException("usage: " + usage);
    }
}

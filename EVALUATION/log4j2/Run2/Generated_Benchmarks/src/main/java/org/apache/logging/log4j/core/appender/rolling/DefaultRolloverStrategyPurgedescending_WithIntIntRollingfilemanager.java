package org.apache.logging.log4j.core.appender.rolling;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class DefaultRolloverStrategyPurgedescending_WithIntIntRollingfilemanager {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"8", "32"})
        public int archiveCount;

        @Param({"4", "16"})
        public int maxIndex;

        public java.nio.file.Path tempDir;
        public java.lang.String activeFileName;
        public java.lang.String filePattern;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;
        public org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy policy;
        public org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager;
        public BenchmarkStrategy strategy;
        public int lowIndex;
        public int highIndex;
        public byte[] activePayload;

        @Setup(Level.Trial)
        public void setup() throws java.lang.Exception {
            tempDir = java.nio.file.Files.createTempDirectory("jmh-default-rollover-strategy");
            activeFileName = tempDir.resolve("active.log").toString();
            filePattern = tempDir.resolve("archive-%i.log").toString();
            configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withConfiguration(configuration)
                    .withPattern("%m%n")
                    .build();
            policy = org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy.createPolicy("1");
            strategy = new BenchmarkStrategy(maxIndex, 1, false, configuration);
            manager = org.apache.logging.log4j.core.appender.rolling.RollingFileManager.getFileManager(
                    activeFileName,
                    filePattern,
                    true,
                    false,
                    policy,
                    strategy,
                    null,
                    layout,
                    8192,
                    true,
                    false,
                    null,
                    null,
                    null,
                    configuration);
            lowIndex = 1;
            highIndex = maxIndex;
            activePayload = ("active-" + archiveCount + "-" + maxIndex).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        }

        @Setup(Level.Iteration)
        public void prepareFiles() throws java.lang.Exception {
            strategy = new BenchmarkStrategy(maxIndex, 1, false, configuration);
            manager = org.apache.logging.log4j.core.appender.rolling.RollingFileManager.getFileManager(
                    activeFileName,
                    filePattern,
                    true,
                    false,
                    policy,
                    strategy,
                    null,
                    layout,
                    8192,
                    true,
                    false,
                    null,
                    null,
                    null,
                    configuration);

            java.nio.file.Files.createDirectories(tempDir);
            java.nio.file.Path activePath = java.nio.file.Paths.get(activeFileName);
            java.nio.file.Files.deleteIfExists(activePath);
            java.nio.file.Files.write(activePath, activePayload);

            try (java.nio.file.DirectoryStream<java.nio.file.Path> stream =
                    java.nio.file.Files.newDirectoryStream(tempDir, "archive-*.log")) {
                for (java.nio.file.Path path : stream) {
                    java.nio.file.Files.deleteIfExists(path);
                }
            }

            for (int i = 1; i <= archiveCount; i++) {
                java.nio.file.Path archived = tempDir.resolve("archive-" + i + ".log");
                byte[] payload = ("payload-" + i + "-" + archiveCount + "-" + maxIndex)
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8);
                java.nio.file.Files.write(archived, payload);
            }
        }
    }

    static final class BenchmarkStrategy extends org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy {
        BenchmarkStrategy(
                int maxIndex,
                int minIndex,
                boolean useMax,
                org.apache.logging.log4j.core.config.Configuration configuration) {
            super(
                    minIndex,
                    maxIndex,
                    useMax,
                    -1,
                    configuration.getStrSubstitutor(),
                    (org.apache.logging.log4j.core.appender.rolling.action.Action[]) null,
                    false,
                    (java.lang.String) null);
        }

        int benchmarkPurgeDescending(
                int lowIndex,
                int highIndex,
                org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager) throws java.lang.Exception {
            java.util.SortedMap<java.lang.Integer, java.nio.file.Path> eligibleFiles = getEligibleFiles(manager, false);
            int maxFiles = highIndex - lowIndex + 1;
            while (eligibleFiles.size() >= maxFiles) {
                java.lang.Integer key = eligibleFiles.firstKey();
                java.nio.file.Files.delete(eligibleFiles.get(key));
                eligibleFiles.remove(key);
            }
            java.lang.StringBuilder buf = new java.lang.StringBuilder();
            for (java.util.Map.Entry<java.lang.Integer, java.nio.file.Path> entry : eligibleFiles.entrySet()) {
                buf.setLength(0);
                manager.getPatternProcessor().formatFileName(getStrSubstitutor(), buf, entry.getKey() + 1);
                java.lang.String currentName = entry.getValue().toFile().getName();
                java.lang.String renameTo = buf.toString();
                int suffixLength = suffixLength(renameTo);
                if (suffixLength > 0 && suffixLength(currentName) == 0) {
                    renameTo = renameTo.substring(0, renameTo.length() - suffixLength);
                }
                org.apache.logging.log4j.core.appender.rolling.action.Action action =
                        new org.apache.logging.log4j.core.appender.rolling.action.FileRenameAction(
                                entry.getValue().toFile(),
                                new java.io.File(renameTo),
                                true);
                if (!action.execute()) {
                    return -1;
                }
            }
            return lowIndex;
        }
    }

    @Benchmark
    public void purgeDescending(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.Exception {
        int result = state.strategy.benchmarkPurgeDescending(state.lowIndex, state.highIndex, state.manager);
        java.util.SortedMap<java.lang.Integer, java.nio.file.Path> remainingFiles =
                state.strategy.getEligibleFiles(state.manager, false);
        blackhole.consume(state.strategy);
        blackhole.consume(state.manager);
        blackhole.consume(state.lowIndex);
        blackhole.consume(state.highIndex);
        blackhole.consume(result);
        blackhole.consume(remainingFiles);
        for (java.util.Map.Entry<java.lang.Integer, java.nio.file.Path> entry : remainingFiles.entrySet()) {
            blackhole.consume(entry.getKey());
            blackhole.consume(entry.getValue());
        }
    }
}
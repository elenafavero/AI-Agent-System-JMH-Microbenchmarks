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
public class DefaultRolloverStrategyRollover_WithRollingfilemanager {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"8", "32"})
        public int maxIndex;

        @Param({"256", "1024"})
        public int messageSize;

        public java.nio.file.Path tempDir;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;
        public org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy policy;
        public byte[] payload;
        public org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy strategy;
        public org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager;
        public java.lang.String activeFileName;
        public java.lang.String filePattern;
        public int batchCursor;
        public int batchSize;
        public org.apache.logging.log4j.core.appender.rolling.RolloverDescription[] descriptions;
        public boolean[] syncResults;
        public boolean[] asyncResults;

        @Setup(Level.Trial)
        public void setup() throws java.lang.Exception {
            this.tempDir = java.nio.file.Files.createTempDirectory("jmh-default-rollover");
            this.configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            this.layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withConfiguration(this.configuration)
                    .withPattern("%m%n")
                    .build();
            this.policy = org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy.createPolicy("1");
            this.payload = new byte[this.messageSize];
            java.util.Arrays.fill(this.payload, (byte) 'A');

            this.activeFileName = this.tempDir.resolve("active.log").toString();
            this.filePattern = this.tempDir.resolve("archive-%i.log").toString();

            this.strategy = org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy.newBuilder()
                    .withConfig(this.configuration)
                    .withMin("1")
                    .withMax(java.lang.Integer.toString(this.maxIndex))
                    .withFileIndex("max")
                    .build();

            this.manager = org.apache.logging.log4j.core.appender.rolling.RollingFileManager.getFileManager(
                    this.activeFileName,
                    this.filePattern,
                    true,
                    false,
                    this.policy,
                    this.strategy,
                    null,
                    this.layout,
                    8192,
                    true,
                    false,
                    null,
                    null,
                    null,
                    this.configuration);

            this.manager.setRenameEmptyFiles(true);
            this.batchSize = 8;
            this.descriptions = new org.apache.logging.log4j.core.appender.rolling.RolloverDescription[this.batchSize];
            this.syncResults = new boolean[this.batchSize];
            this.asyncResults = new boolean[this.batchSize];
            this.batchCursor = this.batchSize;
        }

        @Setup(Level.Iteration)
        public void prepareIteration() throws java.lang.Exception {
            this.batchCursor = this.batchSize;
            prepareBatch();
        }

        public void prepareBatch() throws java.lang.Exception {
            for (int i = 1; i <= this.maxIndex + 1; i++) {
                java.nio.file.Files.deleteIfExists(this.tempDir.resolve("archive-" + i + ".log"));
            }
            java.nio.file.Files.deleteIfExists(this.tempDir.resolve("active.log"));

            for (int i = 1; i <= this.maxIndex; i++) {
                this.payload[0] = (byte) ('A' + ((i + this.batchCursor) & 15));
                java.nio.file.Files.write(
                        this.tempDir.resolve("archive-" + i + ".log"),
                        this.payload,
                        java.nio.file.StandardOpenOption.CREATE,
                        java.nio.file.StandardOpenOption.TRUNCATE_EXISTING,
                        java.nio.file.StandardOpenOption.WRITE);
            }

            this.payload[0] = (byte) ('K' + (this.batchCursor & 15));
            java.nio.file.Files.write(
                    this.tempDir.resolve("active.log"),
                    this.payload,
                    java.nio.file.StandardOpenOption.CREATE,
                    java.nio.file.StandardOpenOption.TRUNCATE_EXISTING,
                    java.nio.file.StandardOpenOption.WRITE);

            java.util.Arrays.fill(this.descriptions, null);
            java.util.Arrays.fill(this.syncResults, false);
            java.util.Arrays.fill(this.asyncResults, false);
            this.batchCursor = 0;
        }
    }

    @Benchmark
    public void rollover(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.Exception {
        if (state.batchCursor >= state.batchSize) {
            state.prepareBatch();
        }

        final org.apache.logging.log4j.core.appender.rolling.RolloverDescription description =
                state.strategy.rollover(state.manager);
        state.descriptions[state.batchCursor] = description;

        blackhole.consume(description);
        blackhole.consume(state.manager);
        blackhole.consume(state.strategy);

        if (description != null) {
            blackhole.consume(description.getActiveFileName());
            blackhole.consume(description.getAppend());

            final org.apache.logging.log4j.core.appender.rolling.action.Action synchronousAction =
                    description.getSynchronous();
            final org.apache.logging.log4j.core.appender.rolling.action.Action asynchronousAction =
                    description.getAsynchronous();

            blackhole.consume(synchronousAction);
            blackhole.consume(asynchronousAction);
            blackhole.consume(java.nio.file.Files.exists(state.tempDir.resolve("active.log")));
            blackhole.consume(java.nio.file.Files.exists(state.tempDir.resolve("archive-1.log")));
            blackhole.consume(java.nio.file.Files.exists(state.tempDir.resolve("archive-" + state.maxIndex + ".log")));
            blackhole.consume(java.nio.file.Files.exists(state.tempDir.resolve("archive-" + (state.maxIndex + 1) + ".log")));
        }

        state.batchCursor++;
    }
}
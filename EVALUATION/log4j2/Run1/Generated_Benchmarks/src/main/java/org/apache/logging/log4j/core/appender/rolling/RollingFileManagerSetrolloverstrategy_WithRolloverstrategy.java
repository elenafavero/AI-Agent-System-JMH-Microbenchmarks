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
public class RollingFileManagerSetrolloverstrategy_WithRolloverstrategy {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"8", "64"})
        public int selector;

        @Param({"true", "false"})
        public boolean append;

        @Param({"true", "false"})
        public boolean bufferedIo;

        @Param({"4096", "8192"})
        public int bufferSize;

        public java.nio.file.Path tempDir;
        public String fileName;
        public String pattern;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;
        public org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy triggeringPolicy;
        public org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager;
        public org.apache.logging.log4j.core.appender.rolling.RolloverStrategy[] strategies;
        public int nextIndex;

        @Setup(Level.Trial)
        public void setup() throws java.lang.Exception {
            tempDir = java.nio.file.Files.createTempDirectory("jmh-rfm-srs");
            fileName = tempDir.resolve("active-" + selector + "-" + append + "-" + bufferedIo + "-" + bufferSize + ".log").toString();
            pattern = tempDir.resolve("archived-" + selector + "-" + append + "-" + bufferedIo + "-" + bufferSize + "-%i.log").toString();

            configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withConfiguration(configuration)
                    .withPattern("%d %p %c{1.} %m%n")
                    .build();

            triggeringPolicy = org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy.createPolicy("10 MB");

            manager = org.apache.logging.log4j.core.appender.rolling.RollingFileManager.getFileManager(
                    fileName,
                    pattern,
                    append,
                    bufferedIo,
                    triggeringPolicy,
                    org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy.newBuilder()
                            .withConfig(configuration)
                            .build(),
                    null,
                    layout,
                    bufferSize,
                    true,
                    false,
                    null,
                    null,
                    null,
                    configuration);

            strategies = new org.apache.logging.log4j.core.appender.rolling.RolloverStrategy[selector];
            for (int i = 0; i < selector; i++) {
                strategies[i] = org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy.newBuilder()
                        .withConfig(configuration)
                        .withMin(Integer.toString(1 + (i % 2)))
                        .withMax(Integer.toString(7 + i))
                        .build();
            }
            nextIndex = 0;
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.appender.rolling.RolloverStrategy strategy = state.strategies[state.nextIndex];
        blackhole.consume(strategy);
        state.manager.setRolloverStrategy(strategy);
        blackhole.consume(state.manager);
        blackhole.consume(state.manager.getRolloverStrategy());
        state.nextIndex++;
        if (state.nextIndex >= state.strategies.length) {
            state.nextIndex = 0;
        }
        blackhole.consume(state.nextIndex);
    }
}
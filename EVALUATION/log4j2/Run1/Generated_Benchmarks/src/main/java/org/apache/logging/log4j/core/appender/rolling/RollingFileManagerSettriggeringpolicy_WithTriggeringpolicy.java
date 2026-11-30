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

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@org.openjdk.jmh.annotations.Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class RollingFileManagerSettriggeringpolicy_WithTriggeringpolicy {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"8", "64"})
        public int sizeSelector;

        @Param({"true", "false"})
        public boolean append;

        @Param({"true", "false"})
        public boolean bufferedIo;

        @Param({"4096", "8192"})
        public int bufferSize;

        @Param({"16", "64"})
        public int policyBatchSize;

        public java.nio.file.Path tempDir;
        public String fileName;
        public String pattern;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;
        public org.apache.logging.log4j.core.appender.rolling.RolloverStrategy strategy;
        public org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager;
        public org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy[] policies;
        public int nextIndex;

        @Setup(Level.Trial)
        public void setup() throws java.lang.Exception {
            tempDir = java.nio.file.Files.createTempDirectory("jmh-rfm-stp");
            fileName = tempDir.resolve("active-" + sizeSelector + "-" + append + "-" + bufferedIo + "-" + bufferSize + ".log").toString();
            pattern = tempDir.resolve("archived-" + sizeSelector + "-" + append + "-" + bufferedIo + "-" + bufferSize + "-%i.log").toString();

            configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withConfiguration(configuration)
                    .withPattern("%d %p %c{1.} %m%n")
                    .build();

            strategy = org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy.newBuilder()
                    .withConfig(configuration)
                    .build();

            policies = new org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy[policyBatchSize];
            for (int i = 0; i < policyBatchSize; i++) {
                int thresholdKb = sizeSelector + 1 + i;
                policies[i] = org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy.createPolicy(
                        java.lang.Integer.toString(thresholdKb) + "KB");
            }

            manager = org.apache.logging.log4j.core.appender.rolling.RollingFileManager.getFileManager(
                    fileName,
                    pattern,
                    append,
                    bufferedIo,
                    policies[0],
                    strategy,
                    null,
                    layout,
                    bufferSize,
                    true,
                    false,
                    null,
                    null,
                    null,
                    configuration);

            nextIndex = 1 % policyBatchSize;
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager = state.manager;
        org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy[] policies = state.policies;
        int index = state.nextIndex;

        for (int i = 0; i < policies.length; i++) {
            org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy replacementPolicy = policies[index];
            org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy beforePolicy = manager.getTriggeringPolicy();

            blackhole.consume(beforePolicy);
            blackhole.consume(replacementPolicy);

            manager.setTriggeringPolicy(replacementPolicy);

            org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy afterPolicy = manager.getTriggeringPolicy();
            blackhole.consume(afterPolicy);
            blackhole.consume(afterPolicy == replacementPolicy);

            index++;
            if (index == policies.length) {
                index = 0;
            }
        }

        state.nextIndex = index;
        blackhole.consume(manager);
        blackhole.consume(state.nextIndex);
    }
}
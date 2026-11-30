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
public class RollingFileManagerGetfilemanager_WithStringStringBooleanBooleanTriggeringpolicyRolloverstrategyStringLayoutIntBooleanBooleanStringStringStringConfiguration {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"256"})
        public int bufferSize;

        @Param({"true"})
        public boolean append;

        @Param({"true"})
        public boolean bufferedIO;

        @Param({"true"})
        public boolean immediateFlush;

        @Param({"false"})
        public boolean createOnDemand;

        @Param({"8"})
        public int lookupCount;

        public String advertiseURI;
        public String filePermissions;
        public String fileOwner;
        public String fileGroup;
        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy policy;
        public org.apache.logging.log4j.core.appender.rolling.RolloverStrategy strategy;
        public java.nio.file.Path tempDir;
        public java.util.ArrayList<String> fileNames;
        public java.util.ArrayList<String> patterns;
        public java.util.ArrayList<org.apache.logging.log4j.core.appender.rolling.RollingFileManager> createdManagers;
        public int nextIndex;

        @Setup(Level.Trial)
        public void setup() throws java.io.IOException {
            tempDir = java.nio.file.Files.createTempDirectory("jmh-rfm");
            advertiseURI = "benchmark-advertise-uri";
            filePermissions = null;
            fileOwner = null;
            fileGroup = null;
            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withPattern("%d %p %c{1.} [%t] %m%n")
                    .build();
            configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            policy = org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy.createPolicy("10MB");
            strategy = org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy.newBuilder()
                    .withConfig(configuration)
                    .withFileIndex("max")
                    .withMin("1")
                    .withMax("7")
                    .build();
            fileNames = new java.util.ArrayList<String>(lookupCount);
            patterns = new java.util.ArrayList<String>(lookupCount);
            createdManagers = new java.util.ArrayList<org.apache.logging.log4j.core.appender.rolling.RollingFileManager>(lookupCount);
            for (int i = 0; i < lookupCount; i++) {
                String baseName = "rolling-" + bufferSize + "-" + append + "-" + bufferedIO + "-" + immediateFlush + "-" + createOnDemand + "-" + i;
                String fileName = tempDir.resolve(baseName + ".log").toString();
                String pattern = tempDir.resolve(baseName + "-%i.log.gz").toString();
                fileNames.add(fileName);
                patterns.add(pattern);
                org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager =
                        org.apache.logging.log4j.core.appender.rolling.RollingFileManager.getFileManager(
                                fileName,
                                pattern,
                                append,
                                bufferedIO,
                                policy,
                                strategy,
                                advertiseURI,
                                layout,
                                bufferSize,
                                immediateFlush,
                                createOnDemand,
                                filePermissions,
                                fileOwner,
                                fileGroup,
                                configuration);
                createdManagers.add(manager);
            }
            nextIndex = 0;
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        int index = state.nextIndex;
        state.nextIndex = index + 1;
        if (state.nextIndex >= state.lookupCount) {
            state.nextIndex = 0;
        }

        String fileName = state.fileNames.get(index);
        String pattern = state.patterns.get(index);
        org.apache.logging.log4j.core.appender.rolling.RollingFileManager existingManager = state.createdManagers.get(index);

        org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager =
                org.apache.logging.log4j.core.appender.rolling.RollingFileManager.getFileManager(
                        fileName,
                        pattern,
                        state.append,
                        state.bufferedIO,
                        state.policy,
                        state.strategy,
                        state.advertiseURI,
                        state.layout,
                        state.bufferSize,
                        state.immediateFlush,
                        state.createOnDemand,
                        state.filePermissions,
                        state.fileOwner,
                        state.fileGroup,
                        state.configuration);

        blackhole.consume(index);
        blackhole.consume(fileName);
        blackhole.consume(pattern);
        blackhole.consume(existingManager);
        blackhole.consume(state.policy);
        blackhole.consume(state.strategy);
        blackhole.consume(state.layout);
        blackhole.consume(state.configuration);
        blackhole.consume(manager);
    }
}
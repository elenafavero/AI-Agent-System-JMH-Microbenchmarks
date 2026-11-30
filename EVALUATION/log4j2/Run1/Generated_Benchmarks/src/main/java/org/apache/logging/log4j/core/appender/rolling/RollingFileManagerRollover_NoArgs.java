package org.apache.logging.log4j.core.appender.rolling;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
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
public class RollingFileManagerRollover_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"8", "32"})
        public int payloadKiB;

        @Param({"2", "5"})
        public int maxArchives;

        public org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager;
        public byte[] buffer;
        public java.nio.file.Path tempDir;
        public java.nio.file.Path activeFile;
        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy policy;
        public org.apache.logging.log4j.core.appender.rolling.RolloverStrategy strategy;
        public String fileName;
        public String pattern;
        public int invocationCounter;
        public int archiveSlotCount;
        public java.nio.file.Path[] archiveSeeds;
        public java.nio.file.Path[] archiveWork;
        public long[] archiveSizes;

        @Setup(org.openjdk.jmh.annotations.Level.Trial)
        public void setup() throws Exception {
            tempDir = java.nio.file.Files.createTempDirectory("jmh-rfm-rollover");
            activeFile = tempDir.resolve("active.log");
            fileName = activeFile.toString();
            pattern = tempDir.resolve("archive-%i.log").toString();

            buffer = new byte[payloadKiB * 1024];
            java.util.Arrays.fill(buffer, (byte) 'A');

            configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withConfiguration(configuration)
                    .withPattern("%m%n")
                    .build();

            policy = org.apache.logging.log4j.core.appender.rolling.SizeBasedTriggeringPolicy.createPolicy("1");
            strategy = org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy.newBuilder()
                    .withConfig(configuration)
                    .withMax(Integer.toString(maxArchives))
                    .build();

            archiveSlotCount = 8;
            archiveSeeds = new java.nio.file.Path[archiveSlotCount];
            archiveWork = new java.nio.file.Path[archiveSlotCount];
            archiveSizes = new long[archiveSlotCount];

            for (int i = 0; i < archiveSlotCount; i++) {
                java.nio.file.Path slotDir = tempDir.resolve("slot-" + i);
                java.nio.file.Files.createDirectories(slotDir);
                archiveSeeds[i] = slotDir.resolve("seed.bin");
                archiveWork[i] = slotDir.resolve("work.bin");
                byte[] archiveBytes = new byte[buffer.length + (i + 1) * 17];
                java.util.Arrays.fill(archiveBytes, (byte) ('a' + (i % 26)));
                java.nio.file.Files.write(archiveSeeds[i], archiveBytes);
                archiveSizes[i] = archiveBytes.length;
            }

            resetFilesAndManager();
        }

        @Setup(org.openjdk.jmh.annotations.Level.Iteration)
        public void prepareIteration() throws Exception {
            resetFilesAndManager();
        }

        @org.openjdk.jmh.annotations.TearDown(org.openjdk.jmh.annotations.Level.Iteration)
        public void tearDownIteration() {
            if (manager != null) {
                manager.close();
                manager = null;
            }
        }

        @org.openjdk.jmh.annotations.TearDown(org.openjdk.jmh.annotations.Level.Trial)
        public void tearDown() throws Exception {
            if (manager != null) {
                manager.close();
                manager = null;
            }
            if (tempDir != null) {
                deleteRecursively(tempDir);
                tempDir = null;
            }
        }

        private void resetFilesAndManager() throws Exception {
            if (manager != null) {
                manager.close();
                manager = null;
            }

            java.nio.file.Files.deleteIfExists(activeFile);
            for (int i = 1; i <= maxArchives; i++) {
                java.nio.file.Files.deleteIfExists(tempDir.resolve("archive-" + i + ".log"));
            }

            java.nio.file.Files.write(activeFile, buffer);
            for (int i = 1; i < maxArchives; i++) {
                int slot = i - 1;
                java.nio.file.Files.copy(
                        archiveSeeds[slot],
                        tempDir.resolve("archive-" + i + ".log"),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }

            manager = org.apache.logging.log4j.core.appender.rolling.RollingFileManager.getFileManager(
                    fileName,
                    pattern,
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

            manager.write(buffer, 0, buffer.length, false);
            manager.flush();
            invocationCounter = 0;
        }

        public void rearmForNextRollover() throws Exception {
            invocationCounter++;
            int slot = invocationCounter % archiveSlotCount;
            java.nio.file.Path workFile = archiveWork[slot];
            java.nio.file.Files.copy(
                    archiveSeeds[slot],
                    workFile,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            java.nio.file.Files.move(
                    workFile,
                    activeFile,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            manager.size = archiveSizes[slot];
        }

        private static void deleteRecursively(java.nio.file.Path root) throws Exception {
            if (root == null || !java.nio.file.Files.exists(root)) {
                return;
            }
            try (java.util.stream.Stream<java.nio.file.Path> stream = java.nio.file.Files.walk(root)) {
                stream.sorted(java.util.Comparator.reverseOrder())
                        .forEach(path -> {
                            try {
                                java.nio.file.Files.deleteIfExists(path);
                            } catch (java.io.IOException e) {
                                throw new java.io.UncheckedIOException(e);
                            }
                        });
            } catch (java.io.UncheckedIOException e) {
                throw e.getCause();
            }
        }
    }

    @Benchmark
    public void rollover(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws Exception {
        org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager = state.manager;
        blackhole.consume(manager);
        blackhole.consume(state.invocationCounter);
        blackhole.consume(manager.getFileName());
        blackhole.consume(manager.getFileSize());
        blackhole.consume(manager.getPatternProcessor());
        manager.rollover();
        blackhole.consume(java.nio.file.Files.exists(state.activeFile));
        blackhole.consume(java.nio.file.Files.size(state.activeFile));
        blackhole.consume(java.nio.file.Files.exists(state.tempDir.resolve("archive-1.log")));
        blackhole.consume(java.nio.file.Files.size(state.tempDir.resolve("archive-1.log")));
        blackhole.consume(manager.getFileSize());
        blackhole.consume(manager.getPatternProcessor());
        state.rearmForNextRollover();
        blackhole.consume(java.nio.file.Files.exists(state.activeFile));
        blackhole.consume(java.nio.file.Files.size(state.activeFile));
        blackhole.consume(state.invocationCounter);
    }
}
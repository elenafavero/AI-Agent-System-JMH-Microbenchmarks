package org.apache.logging.log4j.core.appender.rolling;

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

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class RollingFileManagerCheckrollover_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int messageSize;

        public java.nio.ByteBuffer buffer;
        public java.io.File file;
        public java.io.File patternFile;
        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public RollingFileManager manager;
        public CountingTriggeringPolicy triggeringPolicy;
        public NoOpRolloverStrategy rolloverStrategy;
        public org.apache.logging.log4j.core.LoggerContext loggerContext;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public String loggerName;
        public java.io.OutputStream outputStream;
        public long initialTime;
        public long fileSize;
        public String messageText;
        public long eventNanoTime;
        public long eventThreadId;
        public int eventThreadPriority;
        public String eventThreadName;

        @Setup(Level.Trial)
        public void setup() throws java.lang.Exception {
            loggerName = new String("benchmarkLogger");
            final java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("jmh-rfm-checkrollover");
            file = dir.resolve("active.log").toFile();
            patternFile = dir.resolve("archived-%d.log").toFile();
            messageText = createContent(messageSize);
            java.nio.file.Files.write(
                    file.toPath(),
                    messageText.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            buffer = java.nio.ByteBuffer.wrap(new byte[Math.max(256, messageSize * 2)]);
            loggerContext = new org.apache.logging.log4j.core.LoggerContext("jmh");
            configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withConfiguration(configuration)
                    .withPattern("%m%n")
                    .build();

            triggeringPolicy = new CountingTriggeringPolicy();
            rolloverStrategy = new NoOpRolloverStrategy();
            outputStream = new java.io.FileOutputStream(file, true);
            fileSize = file.length();
            initialTime = System.currentTimeMillis();
            eventNanoTime = System.nanoTime();
            eventThreadId = java.lang.Thread.currentThread().getId();
            eventThreadPriority = java.lang.Thread.currentThread().getPriority();
            eventThreadName = java.lang.Thread.currentThread().getName();

            manager = new RollingFileManager(
                    loggerContext,
                    file.getAbsolutePath(),
                    patternFile.getAbsolutePath(),
                    outputStream,
                    true,
                    false,
                    fileSize,
                    initialTime,
                    triggeringPolicy,
                    rolloverStrategy,
                    null,
                    layout,
                    true,
                    buffer);

            triggeringPolicy.initialize(manager);

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(RollingFileManagerCheckrollover_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setThreadName(eventThreadName)
                    .setThreadId(eventThreadId)
                    .setThreadPriority(eventThreadPriority)
                    .setTimeMillis(initialTime)
                    .setNanoTime(eventNanoTime)
                    .build();
        }

        private String createContent(final int size) {
            final char[] chars = new char[size];
            java.util.Arrays.fill(chars, 'x');
            return new String(chars);
        }
    }

    public static class CountingTriggeringPolicy implements org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy {
        public RollingFileManager manager;
        public int invocationCount;

        @Override
        public void initialize(final RollingFileManager manager) {
            this.manager = manager;
        }

        @Override
        public boolean isTriggeringEvent(final org.apache.logging.log4j.core.LogEvent logEvent) {
            invocationCount++;
            return false;
        }
    }

    public static class NoOpRolloverStrategy implements org.apache.logging.log4j.core.appender.rolling.RolloverStrategy {
        @Override
        public org.apache.logging.log4j.core.appender.rolling.RolloverDescription rollover(final RollingFileManager manager) {
            return null;
        }
    }

    @Benchmark
    public void checkRollover(final BenchmarkState state, final org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.manager);
        blackhole.consume(state.event);
        blackhole.consume(state.triggeringPolicy);
        blackhole.consume(state.rolloverStrategy);
        blackhole.consume(state.layout);
        blackhole.consume(state.file);
        blackhole.consume(state.patternFile);
        blackhole.consume(state.buffer);
        blackhole.consume(state.loggerContext);
        blackhole.consume(state.configuration);
        blackhole.consume(state.outputStream);
        blackhole.consume(state.initialTime);
        blackhole.consume(state.fileSize);
        blackhole.consume(state.messageText);
        blackhole.consume(state.eventNanoTime);
        blackhole.consume(state.eventThreadId);
        blackhole.consume(state.eventThreadPriority);
        blackhole.consume(state.eventThreadName);
        state.manager.checkRollover(state.event);
        blackhole.consume(state.triggeringPolicy.invocationCount);
        blackhole.consume(state.triggeringPolicy.manager);
        blackhole.consume(state.manager.getFileSize());
        blackhole.consume(state.manager.getFileName());
    }
}
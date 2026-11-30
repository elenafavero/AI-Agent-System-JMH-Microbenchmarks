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
public class SizeBasedTriggeringPolicyIstriggeringevent_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"128", "4096"})
        public long maxFileSize;

        @Param({"256", "8192"})
        public long fileSize;

        public SizeBasedTriggeringPolicy policy;
        public RollingFileManager manager;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.nio.ByteBuffer buffer;
        public java.io.File file;
        public java.io.OutputStream outputStream;
        public org.apache.logging.log4j.core.Layout<? extends java.io.Serializable> layout;
        public org.apache.logging.log4j.core.LoggerContext loggerContext;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public TriggeringPolicy triggeringPolicy;
        public RolloverStrategy rolloverStrategy;
        public String fileName;
        public String pattern;
        public boolean append;
        public boolean createOnDemand;
        public long initialTime;

        @Setup
        public void setup() throws java.lang.Exception {
            buffer = java.nio.ByteBuffer.wrap(new byte[8192]);
            file = java.io.File.createTempFile("jmh-size-policy", ".log");
            file.deleteOnExit();
            outputStream = new java.io.ByteArrayOutputStream();
            loggerContext = new org.apache.logging.log4j.core.LoggerContext("jmh");
            configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withConfiguration(configuration)
                    .withPattern("%m%n")
                    .build();
            fileName = file.getAbsolutePath();
            pattern = fileName + ".%d{yyyy-MM-dd-HH-mm-ss}.bak";
            append = true;
            createOnDemand = false;
            initialTime = System.currentTimeMillis();
            triggeringPolicy = new SizeBasedTriggeringPolicy(Long.MAX_VALUE);
            rolloverStrategy = org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy.newBuilder()
                    .withConfig(configuration)
                    .withMax("2")
                    .build();
            manager = new RollingFileManager(
                    loggerContext,
                    fileName,
                    pattern,
                    outputStream,
                    append,
                    createOnDemand,
                    fileSize,
                    initialTime,
                    triggeringPolicy,
                    rolloverStrategy,
                    null,
                    layout,
                    true,
                    buffer);
            policy = new SizeBasedTriggeringPolicy(maxFileSize);
            policy.initialize(manager);
            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName("jmhLogger")
                    .setLoggerFqcn(SizeBasedTriggeringPolicyIstriggeringevent_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage("benchmark-message"))
                    .build();
        }
    }

    @Benchmark
    public void isTriggeringEvent(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.event);
        blackhole.consume(state.manager);
        blackhole.consume(state.policy);
        blackhole.consume(state.manager.getFileSize());
        blackhole.consume(state.policy.isTriggeringEvent(state.event));
    }
}
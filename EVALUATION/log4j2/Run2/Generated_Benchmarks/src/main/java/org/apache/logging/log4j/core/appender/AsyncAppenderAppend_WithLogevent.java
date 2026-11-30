package org.apache.logging.log4j.core.appender;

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
public class AsyncAppenderAppend_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "256"})
        public int bufferSize;

        @Param({"32", "256"})
        public int messageSize;

        public org.apache.logging.log4j.core.appender.AsyncAppender asyncAppender;
        public org.apache.logging.log4j.core.LogEvent logEvent;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.config.AppenderRef[] appenderRefs;
        public java.lang.String appenderName;
        public java.lang.String asyncAppenderName;
        public java.lang.String loggerName;
        public java.lang.String messageText;
        public java.util.concurrent.atomic.AtomicInteger appendCount;

        @Setup(Level.Trial)
        public void setup() {
            this.appenderName = "benchmarkAppender";
            this.asyncAppenderName = "asyncBenchmarkAppender";
            this.loggerName = "benchmarkLogger";
            this.messageText = createMessage(messageSize);
            this.appendCount = new java.util.concurrent.atomic.AtomicInteger();

            org.apache.logging.log4j.core.Appender targetAppender =
                    new CountingAppender(this.appenderName, this.appendCount);
            targetAppender.start();

            this.configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            this.configuration.addAppender(targetAppender);

            this.appenderRefs = new org.apache.logging.log4j.core.config.AppenderRef[] {
                    org.apache.logging.log4j.core.config.AppenderRef.createAppenderRef(this.appenderName, null, null)
            };

            this.asyncAppender = org.apache.logging.log4j.core.appender.AsyncAppender.newBuilder()
                    .setName(this.asyncAppenderName)
                    .setAppenderRefs(this.appenderRefs)
                    .setConfiguration(this.configuration)
                    .setBufferSize(this.bufferSize)
                    .setBlocking(true)
                    .setIncludeLocation(false)
                    .setIgnoreExceptions(true)
                    .build();
            this.asyncAppender.start();

            this.logEvent = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(this.loggerName)
                    .setLoggerFqcn(this.loggerName)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(this.messageText))
                    .setThreadName(java.lang.Thread.currentThread().getName())
                    .setTimeMillis(java.lang.System.currentTimeMillis())
                    .build();
        }

        private static java.lang.String createMessage(int size) {
            char[] chars = new char[size];
            java.util.Arrays.fill(chars, 'x');
            return new java.lang.String(chars);
        }
    }

    @Benchmark
    public void append(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.asyncAppender);
        blackhole.consume(state.logEvent);
        blackhole.consume(state.configuration);
        blackhole.consume(state.appenderRefs);
        state.asyncAppender.append(state.logEvent);
        blackhole.consume(state.appendCount.get());
    }

    public static final class CountingAppender extends org.apache.logging.log4j.core.appender.AbstractAppender {

        private final java.util.concurrent.atomic.AtomicInteger appendCount;

        protected CountingAppender(
                java.lang.String name,
                java.util.concurrent.atomic.AtomicInteger appendCount) {
            super(name, null, null, true, org.apache.logging.log4j.core.config.Property.EMPTY_ARRAY);
            this.appendCount = appendCount;
        }

        @Override
        public void append(org.apache.logging.log4j.core.LogEvent event) {
            this.appendCount.incrementAndGet();
        }
    }
}
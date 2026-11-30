package org.apache.logging.log4j.core.appender;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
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

@Fork(3)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@org.openjdk.jmh.annotations.BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Threads(1)
public class AsyncAppenderAppend_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int messageSize;

        @Param({"64", "256"})
        public int bufferSize;

        public org.apache.logging.log4j.core.appender.AsyncAppender asyncAppender;
        public org.apache.logging.log4j.core.LogEvent logEvent;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.config.AppenderRef[] appenderRefs;
        public java.lang.String targetAppenderName;
        public java.lang.String asyncAppenderName;
        public java.lang.String loggerName;
        public java.lang.String messageText;
        public java.util.concurrent.atomic.AtomicInteger appendCount;

        @Setup(Level.Trial)
        public void setup() {
            targetAppenderName = "benchmarkTargetAppender";
            asyncAppenderName = "benchmarkAsyncAppender";
            loggerName = "benchmarkLogger";
            messageText = createMessage(messageSize);
            appendCount = new java.util.concurrent.atomic.AtomicInteger();

            CountingAppender targetAppender = new CountingAppender(targetAppenderName, appendCount);
            targetAppender.start();

            configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            configuration.addAppender(targetAppender);

            appenderRefs = new org.apache.logging.log4j.core.config.AppenderRef[] {
                    org.apache.logging.log4j.core.config.AppenderRef.createAppenderRef(targetAppenderName, null, null)
            };

            asyncAppender = org.apache.logging.log4j.core.appender.AsyncAppender.newBuilder()
                    .setName(asyncAppenderName)
                    .setConfiguration(configuration)
                    .setAppenderRefs(appenderRefs)
                    .setBlocking(true)
                    .setBufferSize(bufferSize)
                    .build();
            asyncAppender.start();

            logEvent = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(AsyncAppenderAppend_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setTimeMillis(System.currentTimeMillis())
                    .build();
        }

        private java.lang.String createMessage(int size) {
            char[] chars = new char[size];
            java.util.Arrays.fill(chars, 'A');
            return new java.lang.String(chars);
        }
    }

    @Benchmark
    public void append(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.appender.AsyncAppender appender = state.asyncAppender;
        org.apache.logging.log4j.core.LogEvent event = state.logEvent;
        blackhole.consume(appender);
        blackhole.consume(event);
        appender.append(event);
        blackhole.consume(state.appendCount.get());
    }

    private static final class CountingAppender extends org.apache.logging.log4j.core.appender.AbstractAppender {
        private final java.util.concurrent.atomic.AtomicInteger appendCount;

        protected CountingAppender(
                java.lang.String name,
                java.util.concurrent.atomic.AtomicInteger appendCount) {
            super(name, null, null, true, org.apache.logging.log4j.core.config.Property.EMPTY_ARRAY);
            this.appendCount = appendCount;
        }

        @Override
        public void append(org.apache.logging.log4j.core.LogEvent event) {
            appendCount.incrementAndGet();
        }
    }
}
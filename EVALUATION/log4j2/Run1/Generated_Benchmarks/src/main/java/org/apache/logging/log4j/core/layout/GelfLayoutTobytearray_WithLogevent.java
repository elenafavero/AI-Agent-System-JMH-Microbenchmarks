package org.apache.logging.log4j.core.layout;

import java.util.concurrent.TimeUnit;

import org.apache.logging.log4j.core.config.DefaultConfiguration;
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
public class GelfLayoutTobytearray_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int messageSize;

        @Param({"10", "40"})
        public int contextEntryCount;

        public org.apache.logging.log4j.core.layout.GelfLayout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public String loggerName;
        public String threadName;
        public String messageText;

        @Setup(Level.Trial)
        public void setup() {
            this.loggerName = "benchmark.logger";
            this.threadName = "benchmark-thread";
            this.messageText = createMessage(messageSize);
            this.layout = org.apache.logging.log4j.core.layout.GelfLayout.newBuilder()
                    .setConfiguration(new DefaultConfiguration())
                    .setHost("benchmark-host")
                    .setCompressionType(org.apache.logging.log4j.core.layout.GelfLayout.CompressionType.GZIP)
                    .setCompressionThreshold(256)
                    .setIncludeStacktrace(true)
                    .setIncludeThreadContext(true)
                    .setIncludeMapMessage(true)
                    .setIncludeNullDelimiter(false)
                    .setAdditionalFields(createAdditionalFields())
                    .build();
            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(GelfLayoutTobytearray_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setThreadName(threadName)
                    .setTimeMillis(System.currentTimeMillis())
                    .setContextData(createContextData(contextEntryCount))
                    .build();
        }

        private org.apache.logging.log4j.core.util.KeyValuePair[] createAdditionalFields() {
            org.apache.logging.log4j.core.util.KeyValuePair[] fields =
                    new org.apache.logging.log4j.core.util.KeyValuePair[2];
            fields[0] = new org.apache.logging.log4j.core.util.KeyValuePair("service", "benchmark-service");
            fields[1] = new org.apache.logging.log4j.core.util.KeyValuePair("environment", "perf");
            return fields;
        }

        private org.apache.logging.log4j.util.StringMap createContextData(int count) {
            org.apache.logging.log4j.util.StringMap map =
                    org.apache.logging.log4j.core.impl.ContextDataFactory.createContextData();
            for (int i = 0; i < count; i++) {
                map.putValue("key" + i, "value" + i + '-' + messageText);
            }
            return map;
        }

        private String createMessage(int size) {
            StringBuilder builder = new StringBuilder(size);
            while (builder.length() < size) {
                builder.append("The quick brown fox jumps over the lazy dog ");
            }
            return builder.substring(0, size);
        }
    }

    @Benchmark
    public void toByteArray(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        byte[] bytes = state.layout.toByteArray(state.event);
        blackhole.consume(state.event);
        blackhole.consume(bytes);
    }
}
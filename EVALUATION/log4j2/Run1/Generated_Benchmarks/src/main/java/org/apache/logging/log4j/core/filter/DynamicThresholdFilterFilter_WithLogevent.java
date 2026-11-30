package org.apache.logging.log4j.core.filter;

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
public class DynamicThresholdFilterFilter_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int messageLength;

        @Param({"2", "8"})
        public int pairCount;

        public String key;
        public String selectedContextValue;
        public String loggerName;
        public String messageText;
        public org.apache.logging.log4j.core.filter.DynamicThresholdFilter filter;
        public org.apache.logging.log4j.core.LogEvent logEvent;

        @Setup(Level.Trial)
        public void setup() {
            key = new String("userRole");
            selectedContextValue = new String("role0");
            loggerName = new String("benchmark.logger");
            messageText = buildMessage(messageLength);

            org.apache.logging.log4j.core.util.KeyValuePair[] pairs =
                    new org.apache.logging.log4j.core.util.KeyValuePair[pairCount];
            for (int i = 0; i < pairCount; i++) {
                pairs[i] = new org.apache.logging.log4j.core.util.KeyValuePair(
                        new String("role" + i),
                        (i & 1) == 0 ? "DEBUG" : "ERROR");
            }

            filter = org.apache.logging.log4j.core.filter.DynamicThresholdFilter.createFilter(
                    key,
                    pairs,
                    org.apache.logging.log4j.Level.INFO,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);

            org.apache.logging.log4j.ThreadContext.put(key, selectedContextValue);
            logEvent = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(DynamicThresholdFilterFilter_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .build();
        }

        private String buildMessage(int size) {
            StringBuilder builder = new StringBuilder(size);
            while (builder.length() < size) {
                builder.append("logevent-data-");
            }
            return builder.substring(0, size);
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.filter);
        blackhole.consume(state.logEvent);
        org.apache.logging.log4j.core.Filter.Result result = state.filter.filter(state.logEvent);
        blackhole.consume(result);
    }
}
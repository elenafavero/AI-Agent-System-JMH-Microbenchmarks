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
        public int itemCount;

        public org.apache.logging.log4j.core.filter.DynamicThresholdFilter filter;
        public org.apache.logging.log4j.core.LogEvent logEvent;
        public String key;
        public String matchedValue;
        public String loggerName;
        public String messageText;

        @Setup(Level.Trial)
        public void setup() {
            key = new String("userRole");
            matchedValue = new String("admin");
            loggerName = new String("benchmarkLogger");
            messageText = new String("benchmark message payload");

            org.apache.logging.log4j.core.util.KeyValuePair[] pairs =
                    new org.apache.logging.log4j.core.util.KeyValuePair[itemCount];
            for (int i = 0; i < itemCount - 1; i++) {
                pairs[i] = new org.apache.logging.log4j.core.util.KeyValuePair(
                        new String("role" + i),
                        new String((i & 1) == 0 ? "DEBUG" : "INFO"));
            }
            pairs[itemCount - 1] = new org.apache.logging.log4j.core.util.KeyValuePair(matchedValue, new String("ERROR"));

            filter = org.apache.logging.log4j.core.filter.DynamicThresholdFilter.createFilter(
                    key,
                    pairs,
                    org.apache.logging.log4j.Level.WARN,
                    org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                    org.apache.logging.log4j.core.Filter.Result.DENY);

            org.apache.logging.log4j.ThreadContext.put(key, matchedValue);
            logEvent = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .build();
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.LogEvent event = state.logEvent;
        blackhole.consume(event);
        org.apache.logging.log4j.core.Filter.Result result = state.filter.filter(event);
        blackhole.consume(result);
    }
}
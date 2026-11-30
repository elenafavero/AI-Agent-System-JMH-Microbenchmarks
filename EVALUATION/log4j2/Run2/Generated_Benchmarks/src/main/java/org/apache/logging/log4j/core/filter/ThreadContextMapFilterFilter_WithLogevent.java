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
@State(Scope.Thread)
public class ThreadContextMapFilterFilter_WithLogevent {

    @Param({"4", "16"})
    public int entryCount;

    public org.apache.logging.log4j.core.filter.ThreadContextMapFilter filter;
    public org.apache.logging.log4j.core.LogEvent event;
    public java.lang.String matchKey;
    public java.lang.String matchValue;
    public java.util.List<java.lang.String> expectedValues;

    @Setup(Level.Trial)
    public void setup() {
        org.apache.logging.log4j.ThreadContext.clearMap();

        java.util.Map<java.lang.String, java.util.List<java.lang.String>> pairs =
                new java.util.HashMap<java.lang.String, java.util.List<java.lang.String>>();
        for (int i = 0; i < entryCount; i++) {
            java.lang.String key = "key" + i;
            java.lang.String value = "value" + i;
            org.apache.logging.log4j.ThreadContext.put(key, value);
            java.util.List<java.lang.String> values = new java.util.ArrayList<java.lang.String>();
            values.add(value);
            pairs.put(key, values);
        }

        matchKey = "key" + (entryCount - 1);
        matchValue = "value" + (entryCount - 1);
        expectedValues = pairs.get(matchKey);
        filter = new org.apache.logging.log4j.core.filter.ThreadContextMapFilter(
                pairs,
                true,
                org.apache.logging.log4j.core.Filter.Result.ACCEPT,
                org.apache.logging.log4j.core.Filter.Result.DENY);

        event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                .setLoggerName("benchmarkLogger")
                .setLoggerFqcn(ThreadContextMapFilterFilter_WithLogevent.class.getName())
                .setLevel(org.apache.logging.log4j.Level.INFO)
                .setMessage(new org.apache.logging.log4j.message.SimpleMessage("benchmark-message-" + entryCount))
                .build();
    }

    @Benchmark
    public void filter(org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(matchKey);
        blackhole.consume(matchValue);
        blackhole.consume(expectedValues);
        blackhole.consume(event);
        org.apache.logging.log4j.core.Filter.Result result = filter.filter(event);
        blackhole.consume(result);
    }
}
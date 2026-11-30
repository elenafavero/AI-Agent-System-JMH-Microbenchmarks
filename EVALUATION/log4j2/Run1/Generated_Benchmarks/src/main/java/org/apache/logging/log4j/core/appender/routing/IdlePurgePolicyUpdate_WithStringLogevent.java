package org.apache.logging.log4j.core.appender.routing;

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
public class IdlePurgePolicyUpdate_WithStringLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "128"})
        public int keyCount;

        public org.apache.logging.log4j.core.config.ConfigurationScheduler scheduler;
        public org.apache.logging.log4j.core.appender.routing.IdlePurgePolicy policy;
        public org.apache.logging.log4j.core.LogEvent event;
        public String[] keys;
        public int index;
        public long timeToLiveMillis;
        public long checkIntervalMillis;
        public String loggerName;
        public String messageText;

        @Setup(Level.Trial)
        public void setup() {
            timeToLiveMillis = 60000L;
            checkIntervalMillis = 1000L;
            loggerName = "benchmark.logger";
            messageText = "benchmark-message";
            scheduler = new org.apache.logging.log4j.core.config.ConfigurationScheduler();
            scheduler.incrementScheduledItems();
            scheduler.start();
            policy = new org.apache.logging.log4j.core.appender.routing.IdlePurgePolicy(timeToLiveMillis, checkIntervalMillis, scheduler);
            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(loggerName)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .build();
            keys = new String[keyCount];
            for (int i = 0; i < keyCount; i++) {
                keys[i] = "route-" + i;
            }
            index = 0;
        }
    }

    @Benchmark
    public void update(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        String key = state.keys[state.index];
        state.index++;
        if (state.index >= state.keys.length) {
            state.index = 0;
        }
        blackhole.consume(key);
        blackhole.consume(state.event);
        blackhole.consume(state.policy);
        state.policy.update(key, state.event);
        blackhole.consume(state.index);
    }
}
package org.apache.logging.log4j.core.appender.rolling;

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
public class CompositeTriggeringPolicyIstriggeringevent_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int policyCount;

        @Param({"0", "1"})
        public int triggeringIndex;

        public org.apache.logging.log4j.core.LogEvent event;
        public org.apache.logging.log4j.core.appender.rolling.CompositeTriggeringPolicy compositePolicy;
        public org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy[] policies;
        public String messageText;
        public long timestamp;

        @Setup(Level.Trial)
        public void setup() {
            messageText = "benchmark-message-" + policyCount + "-" + triggeringIndex;
            timestamp = System.currentTimeMillis();

            event = new org.apache.logging.log4j.core.impl.Log4jLogEvent.Builder()
                    .setLoggerName(messageText)
                    .setLoggerFqcn(messageText)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setThreadName(java.lang.Thread.currentThread().getName())
                    .setTimeMillis(timestamp)
                    .build();

            policies = new org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy[policyCount];
            int effectiveTriggeringIndex = triggeringIndex == 0 ? policyCount - 1 : policyCount / 2;
            for (int i = 0; i < policyCount; i++) {
                policies[i] = new FixedTriggeringPolicy(i == effectiveTriggeringIndex);
            }
            compositePolicy = org.apache.logging.log4j.core.appender.rolling.CompositeTriggeringPolicy.createPolicy(policies);
        }
    }

    public static class FixedTriggeringPolicy implements org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy {
        private final boolean trigger;

        public FixedTriggeringPolicy(boolean trigger) {
            this.trigger = trigger;
        }

        @Override
        public void initialize(final org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager) {
        }

        @Override
        public boolean isTriggeringEvent(final org.apache.logging.log4j.core.LogEvent logEvent) {
            return trigger;
        }
    }

    @Benchmark
    public void benchmarkIsTriggeringEvent(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.messageText);
        blackhole.consume(state.timestamp);
        blackhole.consume(state.event);
        blackhole.consume(state.policies);
        blackhole.consume(state.compositePolicy);
        boolean result = state.compositePolicy.isTriggeringEvent(state.event);
        blackhole.consume(result);
    }
}
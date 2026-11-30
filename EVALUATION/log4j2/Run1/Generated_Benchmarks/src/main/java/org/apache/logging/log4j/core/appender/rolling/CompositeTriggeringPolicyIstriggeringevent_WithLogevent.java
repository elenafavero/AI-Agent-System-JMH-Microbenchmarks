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

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"8", "64"})
        public int policyCount;

        @Param({"1", "3"})
        public int triggeringIndex;

        public CompositeTriggeringPolicy compositeTriggeringPolicy;
        public org.apache.logging.log4j.core.LogEvent event;
        public int initializeValue;

        @Setup(Level.Trial)
        public void setup() {
            initializeValue = 7;
            org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy[] policies =
                    new org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy[policyCount];
            int effectiveTriggeringIndex = triggeringIndex;
            if (effectiveTriggeringIndex >= policyCount) {
                effectiveTriggeringIndex = policyCount - 1;
            }
            for (int i = 0; i < policyCount; i++) {
                policies[i] = new FixedTriggeringPolicy(i == effectiveTriggeringIndex, initializeValue + i);
            }
            compositeTriggeringPolicy =
                    org.apache.logging.log4j.core.appender.rolling.CompositeTriggeringPolicy.createPolicy(policies);
            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName("benchmark.logger")
                    .setLoggerFqcn("benchmark.fqcn." + policyCount)
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage("benchmark-message-" + triggeringIndex))
                    .setTimeMillis(System.currentTimeMillis())
                    .build();
        }
    }

    @Benchmark
    public void isTriggeringEvent(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        boolean result = state.compositeTriggeringPolicy.isTriggeringEvent(state.event);
        blackhole.consume(state.compositeTriggeringPolicy);
        blackhole.consume(state.event);
        blackhole.consume(result);
    }

    public static class FixedTriggeringPolicy implements org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy {
        private final boolean trigger;
        private int stateValue;

        public FixedTriggeringPolicy(boolean trigger, int stateValue) {
            this.trigger = trigger;
            this.stateValue = stateValue;
        }

        @Override
        public void initialize(org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager) {
            stateValue = stateValue + 1;
        }

        @Override
        public boolean isTriggeringEvent(org.apache.logging.log4j.core.LogEvent logEvent) {
            return trigger && stateValue > 0 && logEvent != null;
        }
    }
}
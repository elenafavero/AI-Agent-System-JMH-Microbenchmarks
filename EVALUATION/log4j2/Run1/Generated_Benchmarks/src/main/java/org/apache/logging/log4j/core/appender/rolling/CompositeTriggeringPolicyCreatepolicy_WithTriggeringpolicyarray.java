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
public class CompositeTriggeringPolicyCreatepolicy_WithTriggeringpolicyarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"2", "8", "32", "128", "1024"})
        public int policyCount;

        public org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy[] allFalsePolicies;
        public org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy[] lastTruePolicies;

        @Setup
        public void setup() {
            allFalsePolicies = new org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy[policyCount];
            lastTruePolicies = new org.apache.logging.log4j.core.appender.rolling.TriggeringPolicy[policyCount];
            for (int i = 0; i < policyCount; i++) {
                allFalsePolicies[i] = new BenchmarkTriggeringPolicy(false);
                lastTruePolicies[i] = new BenchmarkTriggeringPolicy(i == policyCount - 1);
            }
        }
    }

    @Benchmark
    public void createPolicyAllFalse(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.appender.rolling.CompositeTriggeringPolicy result =
                org.apache.logging.log4j.core.appender.rolling.CompositeTriggeringPolicy.createPolicy(state.allFalsePolicies);
        blackhole.consume(result);
    }

    @Benchmark
    public void createPolicyLastTrue(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.appender.rolling.CompositeTriggeringPolicy result =
                org.apache.logging.log4j.core.appender.rolling.CompositeTriggeringPolicy.createPolicy(state.lastTruePolicies);
        blackhole.consume(result);
    }

    public static class BenchmarkTriggeringPolicy extends org.apache.logging.log4j.core.appender.rolling.AbstractTriggeringPolicy {
        private final boolean triggeringEventValue;

        public BenchmarkTriggeringPolicy(boolean triggeringEventValue) {
            this.triggeringEventValue = triggeringEventValue;
        }

        @Override
        public void initialize(org.apache.logging.log4j.core.appender.rolling.RollingFileManager manager) {
        }

        @Override
        public boolean isTriggeringEvent(org.apache.logging.log4j.core.LogEvent event) {
            return triggeringEventValue;
        }
    }
}
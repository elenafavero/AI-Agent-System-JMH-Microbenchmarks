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
public class TimeBasedTriggeringPolicyCreatepolicy_WithStringString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "60"})
        public String interval;

        @Param({"false", "true"})
        public String modulate;

        @Setup(Level.Trial)
        public void setup() {
        }
    }

    @Benchmark
    public void createPolicy(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.interval);
        blackhole.consume(state.modulate);
        org.apache.logging.log4j.core.appender.rolling.TimeBasedTriggeringPolicy policy =
                org.apache.logging.log4j.core.appender.rolling.TimeBasedTriggeringPolicy.createPolicy(
                        state.interval, state.modulate);
        blackhole.consume(policy);
    }
}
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
public class CronTriggeringPolicyCreatepolicy_WithConfigurationStringString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        public org.apache.logging.log4j.core.config.Configuration configuration;

        @Param({"true", "false"})
        public String evaluateOnStartup;

        @Param({"0 0 0 * * ?", "0 15 10 * * ?", "0 0/5 * * * ?"})
        public String schedule;

        @Setup
        public void setup() {
            this.configuration = new org.apache.logging.log4j.core.config.DefaultConfiguration();
        }
    }

    @Benchmark
    public void benchmarkCreatePolicy(
            BenchmarkState state,
            org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.appender.rolling.CronTriggeringPolicy policy =
                org.apache.logging.log4j.core.appender.rolling.CronTriggeringPolicy.createPolicy(
                        state.configuration,
                        state.evaluateOnStartup,
                        state.schedule);

        blackhole.consume(state.configuration);
        blackhole.consume(state.evaluateOnStartup);
        blackhole.consume(state.schedule);
        blackhole.consume(policy);
    }
}
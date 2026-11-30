package org.apache.logging.log4j.core.config;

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
import org.openjdk.jmh.infra.Blackhole;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class ConfigurationSchedulerIncrementscheduleditems_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int increments;

        public org.apache.logging.log4j.core.config.ConfigurationScheduler scheduler;
        public String schedulerName;

        @Setup(Level.Iteration)
        public void setUp() {
            schedulerName = "benchmark-scheduler-" + increments;
            scheduler = new org.apache.logging.log4j.core.config.ConfigurationScheduler(schedulerName);
        }
    }

    @Benchmark
    public void incrementScheduledItems(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.increments; i++) {
            blackhole.consume(i);
            state.scheduler.incrementScheduledItems();
            blackhole.consume(state.scheduler);
        }
        blackhole.consume(state.schedulerName);
    }
}
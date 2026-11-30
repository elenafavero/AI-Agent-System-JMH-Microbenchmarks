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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class AbstractConfigurationInitialize_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "8", "64", "512"})
        public int packageCount;

        public String packagePrefix;
        public org.apache.logging.log4j.core.config.DefaultConfiguration configuration;

        @Setup(Level.Invocation)
        public void setup() {
            packagePrefix = "org.apache.logging.log4j.core";
            configuration = new org.apache.logging.log4j.core.config.DefaultConfiguration();
            for (int i = 0; i < packageCount; i++) {
                configuration.getPluginPackages().add(packagePrefix + ".pkg" + i);
            }
        }
    }

    @Benchmark
    public void initialize(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.config.DefaultConfiguration configuration = state.configuration;
        blackhole.consume(configuration);
        blackhole.consume(configuration.getPluginPackages());
        configuration.initialize();
        blackhole.consume(configuration.getState());
        blackhole.consume(configuration.getPluginPackages());
        blackhole.consume(configuration.getRootLogger());
    }
}
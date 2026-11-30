package org.apache.logging.log4j.core.layout;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class Rfc5424LayoutNewbuilder_NoArgs {

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        int calls = 128;
    }

    @Benchmark
    public void newBuilder(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.calls; i++) {
            org.apache.logging.log4j.core.layout.Rfc5424Layout.Rfc5424LayoutBuilder builder =
                    org.apache.logging.log4j.core.layout.Rfc5424Layout.newBuilder();
            blackhole.consume(builder);
        }
        blackhole.consume(state.calls);
    }
}
package org.apache.logging.log4j.core.layout;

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
public class Rfc5424LayoutNewbuilder_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int operations;

        public int loopCount;

        @Setup
        public void setup() {
            this.loopCount = operations;
        }
    }

    @Benchmark
    public void newBuilder(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        for (int i = 0; i < state.loopCount; i++) {
            int iteration = i;
            blackhole.consume(iteration);
            org.apache.logging.log4j.core.layout.Rfc5424Layout.Rfc5424LayoutBuilder builder =
                    org.apache.logging.log4j.core.layout.Rfc5424Layout.newBuilder();
            blackhole.consume(builder);
        }
    }
}
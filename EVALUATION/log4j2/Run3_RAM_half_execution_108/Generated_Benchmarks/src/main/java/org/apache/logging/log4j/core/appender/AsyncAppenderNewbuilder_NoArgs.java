package org.apache.logging.log4j.core.appender;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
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
public class AsyncAppenderNewbuilder_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        public int invocationMarker;
        public int batchSize;

        @Setup
        public void setup() {
            this.invocationMarker = 7;
            this.batchSize = 128;
        }
    }

    @Benchmark
    public void newBuilder(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.invocationMarker);
        blackhole.consume(state.batchSize);
        org.apache.logging.log4j.core.appender.AsyncAppender.Builder builder =
                org.apache.logging.log4j.core.appender.AsyncAppender.newBuilder();
        blackhole.consume(builder);
    }
}
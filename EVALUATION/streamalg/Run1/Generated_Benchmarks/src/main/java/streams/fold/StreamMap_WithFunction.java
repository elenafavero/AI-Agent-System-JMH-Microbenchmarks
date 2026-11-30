package streams.fold;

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
public class StreamMap_WithFunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        //@Param({"10", "1000"})
        @Param({"10"})
        public int itemCount;

        public java.lang.Integer[] values;
        public java.util.function.Function<java.lang.Integer, java.lang.Integer> mapper;

        @Setup
        public void setup() {
            values = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i;
            }
            mapper = v -> v + 1;
        }
    }

    @Benchmark
    public void map(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        streams.fold.Stream<java.lang.Integer> stream = streams.fold.Stream.of(state.values).map(state.mapper);
        blackhole.consume(stream.count());
    }
}
package streams.fold;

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
public class StreamFilter_WithPredicate {

    @State(Scope.Thread)
    public static class BenchmarkState {
        //@Param({"10", "1000"})
        @Param({"10"})
        public int itemCount;

        public java.lang.Integer[] input;
        public java.util.function.Predicate<java.lang.Integer> predicate;

        @Setup(Level.Trial)
        public void setup() {
            input = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                input[i] = i;
            }
            predicate = value -> (value & 1) == 0;
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, Blackhole blackhole) {
        streams.fold.Stream<java.lang.Integer> result = streams.fold.Stream.of(state.input).filter(state.predicate);
        blackhole.consume(result.count());
    }
}
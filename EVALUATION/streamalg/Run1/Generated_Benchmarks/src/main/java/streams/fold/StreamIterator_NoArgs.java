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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class StreamIterator_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public java.lang.Integer[] values;
        public java.util.function.Function<java.lang.Integer, java.lang.Integer> mapper;
        public java.util.function.Predicate<java.lang.Integer> predicate;

        @Setup(Level.Trial)
        public void setup() {
            values = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + 1;
            }
            mapper = v -> v + 1;
            predicate = v -> (v & 1) == 0;
        }
    }

    @Benchmark
    public void iterator(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.Iterator<java.lang.Integer> iterator =
                streams.fold.Stream.of(state.values).map(state.mapper).filter(state.predicate).iterator();
        while (iterator.hasNext()) {
            blackhole.consume(iterator.next());
        }
    }
}
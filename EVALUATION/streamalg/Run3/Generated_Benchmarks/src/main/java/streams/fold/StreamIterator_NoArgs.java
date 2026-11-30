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
public class StreamIterator_NoArgs {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public java.lang.Integer[] data;

        @Setup(Level.Trial)
        public void setup() {
            data = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                data[i] = i;
            }
        }
    }

    @Benchmark
    public void iterator(BenchmarkState state, Blackhole blackhole) {
        streams.fold.Stream<java.lang.Integer> stream = streams.fold.Stream.of(state.data)
                .map(x -> x + 1)
                .filter(x -> (x & 1) == 0)
                .flatMap(x -> streams.fold.Stream.of(new java.lang.Integer[]{x, x + 1}));

        java.util.Iterator<java.lang.Integer> iterator = stream.iterator();
        while (iterator.hasNext()) {
            blackhole.consume(iterator.next());
        }
    }
}
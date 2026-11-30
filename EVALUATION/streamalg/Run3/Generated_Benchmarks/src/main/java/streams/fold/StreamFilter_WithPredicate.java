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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class StreamFilter_WithPredicate {

    @Param({"10", "1000"})
    int itemCount;

    java.lang.Integer[] values;
    java.util.function.Predicate<java.lang.Integer> predicate;

    @Setup(Level.Trial)
    public void setup() {
        values = new java.lang.Integer[itemCount];
        for (int i = 0; i < itemCount; i++) {
            values[i] = i;
        }
        predicate = value -> (value & 1) == 0;
    }

    @Benchmark
    public void filter(org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(streams.fold.Stream.of(values).filter(predicate).count());
    }
}
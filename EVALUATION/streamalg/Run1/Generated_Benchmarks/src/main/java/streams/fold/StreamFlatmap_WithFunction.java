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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class StreamFlatmap_WithFunction {

    @Param({"10", "1000"})
    public int itemCount;

    @Param({"2", "8"})
    public int fanOut;

    private java.lang.Integer[] sourceValues;
    private java.util.function.Function<java.lang.Integer, streams.fold.Stream<java.lang.Integer>> mapper;

    @Setup(Level.Trial)
    public void setup() {
        sourceValues = new java.lang.Integer[itemCount];
        for (int i = 0; i < itemCount; i++) {
            sourceValues[i] = i + 1;
        }
        mapper = value -> {
            java.lang.Integer[] expanded = new java.lang.Integer[fanOut];
            for (int i = 0; i < fanOut; i++) {
                expanded[i] = value + i;
            }
            return streams.fold.Stream.of(expanded);
        };
    }

    @Benchmark
    public void flatMap(Blackhole blackhole) {
        long result = streams.fold.Stream.of(sourceValues).flatMap(mapper).count();
        blackhole.consume(result);
    }
}
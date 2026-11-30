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
public class StreamMap_WithFunction {

    @Param({"10", "1000"})
    int itemCount;

    java.lang.Integer[] sourceArray;
    java.util.function.Function<java.lang.Integer, java.lang.Integer> mapper;

    @Setup(Level.Trial)
    public void setup() {
        sourceArray = new java.lang.Integer[itemCount];
        for (int i = 0; i < itemCount; i++) {
            sourceArray[i] = i + 1;
        }
        mapper = value -> value + 1;
    }

    @Benchmark
    public void map(Blackhole blackhole) {
        Stream<java.lang.Integer> result = Stream.of(sourceArray).map(mapper);
        blackhole.consume(result.count());
    }
}
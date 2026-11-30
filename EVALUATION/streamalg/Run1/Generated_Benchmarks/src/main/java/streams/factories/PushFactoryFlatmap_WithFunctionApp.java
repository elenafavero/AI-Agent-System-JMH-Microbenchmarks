package streams.factories;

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
public class PushFactoryFlatmap_WithFunctionApp {

    @Param({"10", "1000"})
    int itemCount;

    streams.factories.PushFactory pushFactory;
    java.lang.Integer[] sourceArray;
    java.util.function.Function<java.lang.Integer, streams.higher.App<streams.higher.Push.t, java.lang.Integer>> mapper;

    @Setup(Level.Trial)
    public void setup() {
        pushFactory = new streams.factories.PushFactory();
    }

    @Setup(Level.Iteration)
    public void setupIteration() {
        sourceArray = new java.lang.Integer[itemCount];
        for (int i = 0; i < itemCount; i++) {
            sourceArray[i] = i + 1;
        }
        mapper = value -> {
            java.lang.Integer[] innerArray = new java.lang.Integer[2];
            innerArray[0] = value;
            innerArray[1] = value + 1;
            return pushFactory.source(innerArray);
        };
    }

    @Benchmark
    public void flatMap(Blackhole blackhole) {
        streams.higher.App<streams.higher.Push.t, java.lang.Integer> source = pushFactory.source(sourceArray);
        streams.higher.App<streams.higher.Push.t, java.lang.Integer> result = pushFactory.flatMap(mapper, source);
        streams.higher.Push.prj(result).invoke(blackhole::consume);
    }
}
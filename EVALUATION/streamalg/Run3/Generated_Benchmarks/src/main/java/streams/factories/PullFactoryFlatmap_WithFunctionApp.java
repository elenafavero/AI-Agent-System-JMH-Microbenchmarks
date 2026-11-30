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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class PullFactoryFlatmap_WithFunctionApp {

    //@Param({"10", "1000"})
    @Param({"10"})
    int itemCount;

    //@Param({"2", "8"})
    @Param({"2"})
    int innerItemCount;

    streams.factories.PullFactory factory;
    java.lang.Integer[] sourceArray;
    java.lang.Integer[][] innerArrays;
    java.util.function.Function<java.lang.Integer, streams.higher.App<streams.higher.Pull.t, java.lang.Integer>> mapper;

    @Setup(Level.Trial)
    public void setup() {
        factory = new streams.factories.PullFactory();
        sourceArray = new java.lang.Integer[itemCount];
        innerArrays = new java.lang.Integer[itemCount][];
        for (int i = 0; i < itemCount; i++) {
            int value = i + 1;
            sourceArray[i] = value;
            java.lang.Integer[] inner = new java.lang.Integer[innerItemCount];
            for (int j = 0; j < innerItemCount; j++) {
                inner[j] = value + j;
            }
            innerArrays[i] = inner;
        }
        mapper = new java.util.function.Function<java.lang.Integer, streams.higher.App<streams.higher.Pull.t, java.lang.Integer>>() {
            @Override
            public streams.higher.App<streams.higher.Pull.t, java.lang.Integer> apply(java.lang.Integer value) {
                return factory.source(innerArrays[value.intValue() - 1]);
            }
        };
    }

    @Benchmark
    public void flatMap(org.openjdk.jmh.infra.Blackhole blackhole) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Integer> source = factory.source(sourceArray);
        streams.higher.App<streams.higher.Pull.t, java.lang.Integer> result = factory.flatMap(mapper, source);
        streams.higher.Pull<java.lang.Integer> pull = streams.higher.Pull.prj(result);
        while (pull.hasNext()) {
            blackhole.consume(pull.next());
        }
    }
}
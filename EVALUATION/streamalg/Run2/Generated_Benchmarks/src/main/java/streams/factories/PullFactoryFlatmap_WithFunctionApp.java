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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class PullFactoryFlatmap_WithFunctionApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public streams.factories.PullFactory factory;
        public java.lang.Integer[] sourceArray;
        public java.util.function.Function<java.lang.Integer, streams.higher.App<streams.higher.Pull.t, java.lang.Integer>> mapper;

        @Setup(Level.Trial)
        public void setup() {
            factory = new streams.factories.PullFactory();
            sourceArray = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                sourceArray[i] = i + 1;
            }
            mapper = value -> factory.source(new java.lang.Integer[] { value, value + 1, value + 2 });
        }
    }

    @Benchmark
    public void flatMap(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Integer> source = state.factory.source(state.sourceArray);
        streams.higher.App<streams.higher.Pull.t, java.lang.Integer> result = state.factory.flatMap(state.mapper, source);
        streams.higher.Pull<java.lang.Integer> pull = streams.higher.Pull.prj(result);
        int count = 0;
        while (pull.hasNext()) {
            java.lang.Integer value = pull.next();
            blackhole.consume(value);
            count++;
        }
        blackhole.consume(count);
    }
}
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
public class PushFactoryMap_WithFunctionApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public streams.factories.PushFactory factory;
        public java.lang.Integer[] inputArray;
        public java.util.function.Function<java.lang.Integer, java.lang.Integer> mapper;
        public streams.higher.App<streams.higher.Push.t, java.lang.Integer> app;

        @Setup(Level.Trial)
        public void setup() {
            factory = new streams.factories.PushFactory();
            inputArray = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                inputArray[i] = i + 1;
            }
            mapper = v -> v + 1;
            app = factory.source(inputArray);
        }
    }

    @Benchmark
    public void map(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        streams.higher.App<streams.higher.Push.t, java.lang.Integer> result =
                state.factory.map(state.mapper, state.app);
        streams.higher.Push.prj(result).invoke(blackhole::consume);
    }
}
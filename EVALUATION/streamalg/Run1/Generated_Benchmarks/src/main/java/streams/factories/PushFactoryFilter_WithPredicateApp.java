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
public class PushFactoryFilter_WithPredicateApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public streams.factories.PushFactory factory;
        public java.lang.Integer[] input;
        public java.util.function.Predicate<java.lang.Integer> predicate;
        public streams.higher.App<streams.higher.Push.t, java.lang.Integer> app;
        public int threshold;

        @Setup(Level.Trial)
        public void setup() {
            factory = new streams.factories.PushFactory();
            input = new java.lang.Integer[itemCount];
            threshold = itemCount / 2;
            for (int i = 0; i < itemCount; i++) {
                input[i] = i;
            }
            predicate = value -> value >= threshold;
            app = factory.source(input);
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        streams.higher.App<streams.higher.Push.t, java.lang.Integer> result =
                state.factory.filter(state.predicate, state.app);
        streams.higher.Push.prj(result).invoke(blackhole::consume);
        blackhole.consume(state.threshold);
    }
}
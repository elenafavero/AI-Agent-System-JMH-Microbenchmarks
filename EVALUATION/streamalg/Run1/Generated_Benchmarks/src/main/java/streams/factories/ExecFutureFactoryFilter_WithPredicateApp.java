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
public class ExecFutureFactoryFilter_WithPredicateApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public streams.factories.ExecFutureFactory<streams.higher.Pull.t> factory;
        public java.lang.Integer[] input;
        public java.util.function.Predicate<java.lang.Integer> predicate;

        @Setup(Level.Trial)
        public void setup() {
            factory = new streams.factories.ExecFutureFactory<>(new streams.factories.ExecPullFactory());
            input = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                input[i] = i + 1;
            }
            predicate = value -> (value & 1) == 0;
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws Exception {
        streams.higher.App<streams.higher.Pull.t, java.lang.Integer> source = state.factory.source(state.input);
        streams.higher.App<streams.higher.Pull.t, java.lang.Integer> filtered = state.factory.filter(state.predicate, source);
        streams.higher.App<streams.higher.Future.t, java.lang.Long> counted = state.factory.count(filtered);
        java.lang.Long result = streams.higher.Future.prj(counted).get();
        blackhole.consume(result);
    }
}
package streams.factories;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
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
public class PullFactoryFilter_WithPredicateApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public streams.factories.PullFactory factory;
        public java.util.function.Predicate<java.lang.Integer> predicate;
        public java.lang.Integer[] values;

        @Setup
        public void setup() {
            factory = new streams.factories.PullFactory();
            predicate = new java.util.function.Predicate<java.lang.Integer>() {
                @Override
                public boolean test(java.lang.Integer value) {
                    return (value.intValue() & 1) == 0;
                }
            };
            values = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + 1;
            }
        }
    }

    @Benchmark
    public void filter(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Integer> app = state.factory.source(state.values);
        streams.higher.App<streams.higher.Pull.t, java.lang.Integer> filtered = state.factory.filter(state.predicate, app);
        streams.higher.Pull<java.lang.Integer> pull = streams.higher.Pull.prj(filtered);
        while (pull.hasNext()) {
            blackhole.consume(pull.next());
        }
    }
}
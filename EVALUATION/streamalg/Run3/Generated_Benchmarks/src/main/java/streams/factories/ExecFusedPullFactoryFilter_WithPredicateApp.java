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
public class ExecFusedPullFactoryFilter_WithPredicateApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "4096"})
        public int itemCount;

        public streams.factories.ExecFusedPullFactory factory;
        public java.lang.Long[] input;
        public java.util.function.Predicate<java.lang.Long> predicate1;
        public java.util.function.Predicate<java.lang.Long> predicate2;
        public java.util.function.Predicate<java.lang.Long> predicate3;
        public java.util.function.Predicate<java.lang.Long> predicate4;
        public java.util.function.Predicate<java.lang.Long> predicate5;
        public java.util.function.Predicate<java.lang.Long> predicate6;
        public java.util.function.Predicate<java.lang.Long> predicate7;
        public java.util.function.Predicate<java.lang.Long> predicate8;

        @Setup(Level.Trial)
        public void setup() {
            factory = new streams.factories.ExecFusedPullFactory();
            input = new java.lang.Long[itemCount];
            for (int i = 0; i < itemCount; i++) {
                input[i] = java.lang.Long.valueOf(i + 1L);
            }
            predicate1 = v -> v.longValue() > 0L;
            predicate2 = v -> v.longValue() > 1L;
            predicate3 = v -> v.longValue() > 2L;
            predicate4 = v -> v.longValue() > 3L;
            predicate5 = v -> v.longValue() > 4L;
            predicate6 = v -> v.longValue() > 5L;
            predicate7 = v -> v.longValue() > 6L;
            predicate8 = v -> v.longValue() > 7L;
        }
    }

    @Benchmark
    public void filter(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Long> app = state.factory.source(state.input);
        app = state.factory.filter(state.predicate1, app);
        app = state.factory.filter(state.predicate2, app);
        app = state.factory.filter(state.predicate3, app);
        app = state.factory.filter(state.predicate4, app);
        app = state.factory.filter(state.predicate5, app);
        app = state.factory.filter(state.predicate6, app);
        app = state.factory.filter(state.predicate7, app);
        app = state.factory.filter(state.predicate8, app);
        java.lang.Long result = streams.higher.Id.prj(state.factory.count(app)).value;
        blackhole.consume(result);
    }
}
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
        public java.lang.Long[] values;
        public int threshold;

        @Setup(Level.Trial)
        public void setup() {
            factory = new streams.factories.ExecFusedPullFactory();
            values = new java.lang.Long[itemCount];
            threshold = Math.max(1, itemCount / 3);
            for (int i = 0; i < itemCount; i++) {
                values[i] = (long) i;
            }
        }
    }

    @Benchmark
    public void filter(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Long> app = state.factory.source(state.values);
        streams.higher.App<streams.higher.Pull.t, java.lang.Long> filtered =
                state.factory.filter(v -> v.longValue() >= state.threshold, app);
        java.lang.Long result = streams.higher.Id.prj(state.factory.count(filtered)).value;
        blackhole.consume(result);
    }
}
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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class ExecFutureFactoryCount_WithApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public streams.factories.ExecFutureFactory<streams.higher.Push.t> factory;
        public java.lang.Long[] values;

        @Setup(Level.Trial)
        public void setup() {
            factory = new streams.factories.ExecFutureFactory<>(new streams.factories.ExecPushFactory());
            values = new java.lang.Long[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = (long) (i + 1);
            }
        }
    }

    @Benchmark
    public void count(BenchmarkState state, Blackhole blackhole) throws Exception {
        streams.higher.App<streams.higher.Push.t, java.lang.Long> app = state.factory.source(state.values);
        streams.higher.Future<java.lang.Long> future =
                streams.higher.Future.prj(state.factory.count(app));
        blackhole.consume(future.get());
    }
}
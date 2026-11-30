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
public class ExecPushWithTakeFactoryCount_WithApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"5", "250"})
        public int takeCount;

        public java.lang.Long[] sourceValues;
        public streams.factories.ExecPushWithTakeFactory<streams.higher.Id.t> factory;
        public streams.higher.App<streams.higher.Push.t, java.lang.Long> app;

        @Setup(Level.Trial)
        public void setUp() {
            sourceValues = new java.lang.Long[itemCount];
            for (int i = 0; i < itemCount; i++) {
                sourceValues[i] = (long) (i + 1);
            }

            factory = new streams.factories.ExecPushWithTakeFactory<>(new streams.factories.ExecPushFactory());
            app = factory.take(takeCount, factory.source(sourceValues));
        }
    }

    @Benchmark
    public void count(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(streams.higher.Id.prj(state.factory.count(state.app)).value);
    }
}
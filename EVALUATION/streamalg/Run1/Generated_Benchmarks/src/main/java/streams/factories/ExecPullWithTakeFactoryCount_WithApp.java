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
public class ExecPullWithTakeFactoryCount_WithApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"5", "100"})
        public int takeCount;

        public streams.factories.ExecPullWithTakeFactory<streams.higher.Id.t> factory;
        public java.lang.Long[] values;
        public streams.higher.App<streams.higher.Pull.t, java.lang.Long> app;

        @Setup(Level.Trial)
        public void setUp() {
            factory = new streams.factories.ExecPullWithTakeFactory<>(new streams.factories.ExecPullFactory());
            values = new java.lang.Long[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = (long) (i + 1);
            }
        }

        @Setup(Level.Invocation)
        public void setUpInvocation() {
            app = factory.take(takeCount, factory.source(values));
        }
    }

    @Benchmark
    public void count(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(streams.higher.Id.prj(state.factory.count(state.app)).value);
    }
}
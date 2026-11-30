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
public class ExecPushWithTakeFactoryTake_WithIntApp {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"5", "100"})
        public int takeCount;

        public streams.factories.ExecPushWithTakeFactory<streams.higher.Id.t> factory;
        public java.lang.Integer[] values;
        public streams.higher.App<streams.higher.Push.t, java.lang.Integer> sourceApp;

        @Setup(Level.Trial)
        public void setUp() {
            factory = new streams.factories.ExecPushWithTakeFactory<>(new streams.factories.ExecPushFactory());
            values = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + 1;
            }
            sourceApp = factory.source(values);
        }
    }

    @Benchmark
    public void take(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        streams.higher.App<streams.higher.Push.t, java.lang.Integer> taken = state.factory.take(state.takeCount, state.sourceApp);
        java.util.concurrent.atomic.AtomicLong count = new java.util.concurrent.atomic.AtomicLong();
        java.util.concurrent.atomic.AtomicLong sum = new java.util.concurrent.atomic.AtomicLong();
        streams.higher.Push.prj(taken).invoke(v -> {
            count.incrementAndGet();
            sum.addAndGet(v.longValue());
        });
        blackhole.consume(count.get());
        blackhole.consume(sum.get());
    }
}
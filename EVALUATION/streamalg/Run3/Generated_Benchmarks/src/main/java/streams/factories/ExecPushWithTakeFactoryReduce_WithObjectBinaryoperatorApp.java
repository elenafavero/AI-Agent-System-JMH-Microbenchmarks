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
public class ExecPushWithTakeFactoryReduce_WithObjectBinaryoperatorApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        //@Param({"10", "1000"})
        @Param({"10"})
        public int itemCount;

        public streams.factories.ExecPushWithTakeFactory<streams.higher.Id.t> factory;
        public java.lang.Long[] values;
        public java.util.function.BinaryOperator<java.lang.Long> accumulator;
        public java.lang.Long identity;

        @Setup(Level.Trial)
        public void setUp() {
            factory = new streams.factories.ExecPushWithTakeFactory<>(new streams.factories.ExecPushFactory());
            values = new java.lang.Long[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = (long) (i + 1);
            }
            accumulator = java.lang.Long::sum;
            identity = 0L;
        }
    }

    @Benchmark
    public void reduce(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        streams.higher.App<streams.higher.Push.t, java.lang.Long> app = state.factory.source(state.values);
        streams.higher.App<streams.higher.Id.t, java.lang.Long> result = state.factory.reduce(state.identity, state.accumulator, app);
        blackhole.consume(streams.higher.Id.prj(result).value);
    }
}
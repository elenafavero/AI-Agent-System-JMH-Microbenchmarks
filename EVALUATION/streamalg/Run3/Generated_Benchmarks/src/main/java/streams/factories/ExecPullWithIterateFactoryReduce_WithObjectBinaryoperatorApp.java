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
public class ExecPullWithIterateFactoryReduce_WithObjectBinaryoperatorApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public ExecPullWithIterateFactory<streams.higher.Id.t> factory;
        public java.lang.Long identity;
        public java.util.function.BinaryOperator<java.lang.Long> accumulator;
        public java.lang.Long[] values;

        @Setup
        public void setup() {
            factory = new ExecPullWithIterateFactory<>(new ExecPullFactory());
            identity = java.lang.Long.valueOf(0L);
            accumulator = java.lang.Long::sum;
            values = new java.lang.Long[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = java.lang.Long.valueOf(i + 1L);
            }
        }
    }

    @Benchmark
    public void reduce(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Long> app = state.factory.source(state.values);
        streams.higher.App<streams.higher.Id.t, java.lang.Long> result =
                state.factory.reduce(state.identity, state.accumulator, app);
        blackhole.consume(streams.higher.Id.prj(result).value);
    }
}
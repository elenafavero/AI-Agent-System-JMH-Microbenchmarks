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
public class ExecPullWithTakeFactoryReduce_WithObjectBinaryoperatorApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public Integer[] values;
        public Integer identity;
        public java.util.function.BinaryOperator<Integer> accumulator;
        public streams.factories.ExecPullWithTakeFactory<streams.higher.Id.t> factory;

        @Setup(Level.Trial)
        public void setup() {
            values = new Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = i + 1;
            }
            identity = itemCount;
            accumulator = new java.util.function.BinaryOperator<Integer>() {
                @Override
                public Integer apply(Integer left, Integer right) {
                    return left + right;
                }
            };
            factory = new streams.factories.ExecPullWithTakeFactory<streams.higher.Id.t>(new streams.factories.ExecPullFactory());
        }
    }

    @Benchmark
    public void reduce(BenchmarkState state, Blackhole blackhole) {
        streams.higher.App<streams.higher.Pull.t, Integer> app = state.factory.source(state.values);
        streams.higher.App<streams.higher.Id.t, Integer> result = state.factory.reduce(state.identity, state.accumulator, app);
        blackhole.consume(streams.higher.Id.prj(result).value);
    }
}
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
public class ExecPullWithIterateFactoryIterate_WithObjectUnaryoperator {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public streams.factories.ExecPullWithIterateFactory<streams.higher.Id.t> factory;
        public java.lang.Integer seed;
        public java.util.function.UnaryOperator<java.lang.Integer> operator;

        @Setup(Level.Trial)
        public void setup() {
            factory = new streams.factories.ExecPullWithIterateFactory<>(new streams.factories.ExecPullFactory());
            seed = java.lang.Integer.valueOf(1);
            operator = new java.util.function.UnaryOperator<java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer value) {
                    return java.lang.Integer.valueOf(value.intValue() + 1);
                }
            };
        }
    }

    @Benchmark
    public void iterate(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Integer> app = state.factory.iterate(state.seed, state.operator);
        streams.higher.Pull<java.lang.Integer> pull = streams.higher.Pull.prj(app);
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(pull.next());
        }
    }
}
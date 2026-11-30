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
public class ExecPullWithIterateFactoryIterate_WithObjectUnaryoperator {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"32", "1024"})
        public int itemCount;

        public streams.factories.ExecPullWithIterateFactory<streams.higher.Id.t> factory;
        public java.lang.Integer seed;
        public java.util.function.UnaryOperator<java.lang.Integer> unaryOperator;

        @Setup
        public void setUp() {
            factory = new streams.factories.ExecPullWithIterateFactory<>(new streams.factories.ExecPullFactory());
            seed = java.lang.Integer.valueOf(1);
            unaryOperator = value -> java.lang.Integer.valueOf(value.intValue() + 1);
        }
    }

    @Benchmark
    public void iterate(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        streams.higher.Pull<java.lang.Integer> pull =
                streams.higher.Pull.prj(factoryIterate(state));
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(pull.next());
        }
    }

    private streams.higher.App<streams.higher.Pull.t, java.lang.Integer> factoryIterate(BenchmarkState state) {
        return state.factory.iterate(state.seed, state.unaryOperator);
    }
}
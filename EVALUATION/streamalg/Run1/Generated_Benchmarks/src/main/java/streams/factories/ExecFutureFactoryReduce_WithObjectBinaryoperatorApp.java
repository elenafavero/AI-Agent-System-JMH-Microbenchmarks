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
public class ExecFutureFactoryReduce_WithObjectBinaryoperatorApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public Long[] values;
        public Long identity;
        public java.util.function.BinaryOperator<Long> accumulator;
        public streams.factories.ExecFutureFactory<streams.higher.Pull.t> factory;
        public streams.higher.App<streams.higher.Pull.t, Long> app;

        @Setup(Level.Trial)
        public void setup() {
            values = new Long[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = (long) (i + 1);
            }
            identity = 0L;
            accumulator = java.lang.Long::sum;
            factory = new streams.factories.ExecFutureFactory<>(new streams.factories.ExecPullFactory());
        }

        @Setup(Level.Invocation)
        public void setupInvocation() {
            app = factory.source(values);
        }
    }

    @Benchmark
    public void reduce(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws Exception {
        streams.higher.App<streams.higher.Future.t, Long> result =
                state.factory.reduce(state.identity, state.accumulator, state.app);
        blackhole.consume(streams.higher.Future.prj(result).get());
    }
}
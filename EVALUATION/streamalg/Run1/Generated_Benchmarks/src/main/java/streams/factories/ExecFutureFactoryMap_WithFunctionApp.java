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
public class ExecFutureFactoryMap_WithFunctionApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        //@Param({"10", "1000"})
        @Param({"10"})
        public int itemCount;

        public java.lang.Long[] input;
        public java.util.function.Function<java.lang.Long, java.lang.Long> mapper;
        public streams.factories.ExecFutureFactory<streams.higher.Pull.t> factory;

        @Setup(Level.Trial)
        public void setup() {
            input = new java.lang.Long[itemCount];
            for (int i = 0; i < itemCount; i++) {
                input[i] = (long) (i + 1);
            }
            mapper = value -> value * value + 1L;
            factory = new streams.factories.ExecFutureFactory<>(new streams.factories.ExecPullFactory());
        }
    }

    @Benchmark
    public void map(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) throws java.lang.Exception {
        streams.higher.App<streams.higher.Pull.t, java.lang.Long> mapped =
                state.factory.map(state.mapper, state.factory.source(state.input));
        streams.higher.Future<java.lang.Long> reduced =
                streams.higher.Future.prj(state.factory.reduce(0L, java.lang.Long::sum, mapped));
        java.lang.Long result = reduced.get();
        blackhole.consume(result);
    }
}
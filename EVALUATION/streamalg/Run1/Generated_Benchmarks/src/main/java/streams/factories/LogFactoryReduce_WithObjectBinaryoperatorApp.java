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
public class LogFactoryReduce_WithObjectBinaryoperatorApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public Long[] values;
        public Long identity;
        public java.util.function.BinaryOperator<Long> accumulator;
        public streams.factories.LogFactory<streams.higher.Id.t, streams.higher.Push.t> logFactory;
        public streams.higher.App<streams.higher.Push.t, Long> app;

        @Setup(Level.Trial)
        public void setUp() {
            values = new Long[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = (long) (i + 1);
            }
            identity = 0L;
            accumulator = java.lang.Long::sum;
            logFactory = new streams.factories.LogFactory<>(new streams.factories.ExecPushFactory());
            app = logFactory.source(values);
        }
    }

    @Benchmark
    public void reduce(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        streams.higher.App<streams.higher.Id.t, Long> result =
                state.logFactory.reduce(state.identity, state.accumulator, state.app);
        blackhole.consume(streams.higher.Id.prj(result).value);
    }
}
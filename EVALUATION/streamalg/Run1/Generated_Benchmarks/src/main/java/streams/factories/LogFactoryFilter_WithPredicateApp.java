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
public class LogFactoryFilter_WithPredicateApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public java.lang.Long[] input;
        public streams.factories.LogFactory<streams.higher.Id.t, streams.higher.Push.t> logFactory;
        public java.util.function.Predicate<java.lang.Long> predicate;

        @Setup(Level.Trial)
        public void setup() {
            input = new java.lang.Long[itemCount];
            for (int i = 0; i < itemCount; i++) {
                input[i] = (long) (i + 1);
            }
            logFactory = new streams.factories.LogFactory<>(new streams.factories.ExecPushFactory());
            predicate = value -> (value & 1L) == 0L;
        }
    }

    @Benchmark
    public void filter(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        streams.higher.App<streams.higher.Push.t, java.lang.Long> source = state.logFactory.source(state.input);
        streams.higher.App<streams.higher.Push.t, java.lang.Long> filtered = state.logFactory.filter(state.predicate, source);
        streams.higher.App<streams.higher.Id.t, java.lang.Long> result = state.logFactory.reduce(0L, java.lang.Long::sum, filtered);
        blackhole.consume(streams.higher.Id.prj(result).value);
    }
}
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
public class LogFactorySource_WithTarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "1024"})
        public int itemCount;

        public java.lang.Long[] array;
        public streams.factories.LogFactory<streams.higher.Id.t, streams.higher.Push.t> factory;
        public java.lang.Long identity;

        @Setup(Level.Trial)
        public void setup() {
            array = new java.lang.Long[itemCount];
            for (int i = 0; i < itemCount; i++) {
                array[i] = (long) (i + 1);
            }
            factory = new streams.factories.LogFactory<>(new streams.factories.ExecPushFactory());
            identity = 0L;
        }
    }

    @Benchmark
    public void source(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        streams.higher.App<streams.higher.Push.t, java.lang.Long> app = state.factory.source(state.array);
        streams.higher.App<streams.higher.Id.t, java.lang.Long> reduced =
                state.factory.reduce(state.identity, java.lang.Long::sum, app);
        blackhole.consume(streams.higher.Id.prj(reduced).value);
    }
}
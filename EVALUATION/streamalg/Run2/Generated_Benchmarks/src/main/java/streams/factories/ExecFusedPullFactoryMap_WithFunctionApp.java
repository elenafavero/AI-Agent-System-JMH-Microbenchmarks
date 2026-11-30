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
public class ExecFusedPullFactoryMap_WithFunctionApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        public streams.factories.ExecFusedPullFactory factory;
        public java.lang.Long[] values;
        public java.util.function.Function<java.lang.Long, java.lang.Long> mapper;
        public java.util.function.Function<java.lang.Long, java.lang.Long> mapper2;
        public streams.higher.App<streams.higher.Pull.t, java.lang.Long> mappedTwice;

        @Setup(Level.Trial)
        public void setUp() {
            factory = new streams.factories.ExecFusedPullFactory();
            values = new java.lang.Long[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = java.lang.Long.valueOf(i + 1L);
            }
            mapper = v -> v + java.lang.Long.valueOf(1L);
            mapper2 = v -> v * java.lang.Long.valueOf(2L);
            streams.higher.App<streams.higher.Pull.t, java.lang.Long> source = factory.source(values);
            streams.higher.App<streams.higher.Pull.t, java.lang.Long> mappedOnce = factory.map(mapper, source);
            mappedTwice = factory.map(mapper2, mappedOnce);
        }
    }

    @Benchmark
    public void map(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        streams.higher.Pull<java.lang.Long> pull = streams.higher.Pull.prj(state.mappedTwice);
        while (pull.hasNext()) {
            blackhole.consume(pull.next());
        }
    }
}
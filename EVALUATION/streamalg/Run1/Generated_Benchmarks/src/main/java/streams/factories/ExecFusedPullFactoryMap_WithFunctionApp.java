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
public class ExecFusedPullFactoryMap_WithFunctionApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "4096"})
        public int itemCount;

        public streams.factories.ExecFusedPullFactory factory;
        public java.lang.Long[] values;
        public java.util.function.Function<java.lang.Long, java.lang.Long> mapper;

        @Setup(Level.Trial)
        public void setUp() {
            factory = new streams.factories.ExecFusedPullFactory();
            values = new java.lang.Long[itemCount];
            long seed = 1L;
            for (int i = 0; i < itemCount; i++) {
                seed = seed * 1664525L + 1013904223L;
                values[i] = java.lang.Long.valueOf((seed & 1023L) + i + 1L);
            }
            mapper = new java.util.function.Function<java.lang.Long, java.lang.Long>() {
                @Override
                public java.lang.Long apply(java.lang.Long value) {
                    return java.lang.Long.valueOf(value.longValue() + 7L);
                }
            };
        }
    }

    @Benchmark
    public void map(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Long> mapped =
                state.factory.map(state.mapper, state.factory.source(state.values));
        streams.higher.Pull<java.lang.Long> pull = streams.higher.Pull.prj(mapped);
        long sum = 0L;
        while (pull.hasNext()) {
            java.lang.Long value = pull.next();
            blackhole.consume(value);
            sum += value.longValue();
        }
        blackhole.consume(sum);
    }
}
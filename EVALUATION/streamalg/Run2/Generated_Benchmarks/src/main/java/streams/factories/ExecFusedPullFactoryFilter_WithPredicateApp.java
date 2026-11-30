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
public class ExecFusedPullFactoryFilter_WithPredicateApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public streams.factories.ExecFusedPullFactory factory;
        public java.lang.Long[] values;
        public java.util.function.Predicate<java.lang.Long> predicate;
        public streams.higher.App<streams.higher.Pull.t, java.lang.Long> app;

        @Setup(Level.Trial)
        public void setUp() {
            factory = new streams.factories.ExecFusedPullFactory();
            values = new java.lang.Long[itemCount];
            for (int i = 0; i < itemCount; i++) {
                values[i] = java.lang.Long.valueOf(i + 1L);
            }
            predicate = new java.util.function.Predicate<java.lang.Long>() {
                @Override
                public boolean test(java.lang.Long value) {
                    return value.longValue() % 2L == 0L || value.longValue() > itemCount / 2L;
                }
            };
        }

        @Setup(Level.Invocation)
        public void setUpInvocation() {
            app = factory.source(values);
        }
    }

    @Benchmark
    public void filter(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Long> result =
                state.factory.filter(state.predicate, state.app);
        streams.higher.Pull<java.lang.Long> pull = streams.higher.Pull.prj(result);
        long count = 0L;
        while (pull.hasNext()) {
            blackhole.consume(pull.next());
            count++;
        }
        blackhole.consume(count);
    }
}
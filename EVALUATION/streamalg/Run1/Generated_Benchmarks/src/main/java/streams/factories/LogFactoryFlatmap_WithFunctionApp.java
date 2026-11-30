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
public class LogFactoryFlatmap_WithFunctionApp {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        public java.lang.Long[] sourceData;
        public java.lang.Long[] mappedData;
        public streams.factories.LogFactory<streams.higher.Id.t, streams.higher.Push.t> pushLogFactory;
        public streams.factories.LogFactory<streams.higher.Id.t, streams.higher.Pull.t> pullLogFactory;

        @Setup(Level.Trial)
        public void setUp() {
            sourceData = new java.lang.Long[itemCount];
            mappedData = new java.lang.Long[itemCount];
            for (int i = 0; i < itemCount; i++) {
                sourceData[i] = (long) (i + 1);
                mappedData[i] = (long) (i + 1);
            }
            pushLogFactory = new streams.factories.LogFactory<>(new streams.factories.ExecPushFactory());
            pullLogFactory = new streams.factories.LogFactory<>(new streams.factories.ExecPullFactory());
        }
    }

    @Benchmark
    public void flatMapPush(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        streams.higher.App<streams.higher.Push.t, java.lang.Long> result =
                state.pushLogFactory.flatMap(
                        value -> state.pushLogFactory.source(state.mappedData),
                        state.pushLogFactory.source(state.sourceData)
                );
        java.lang.Long reduced = streams.higher.Id.prj(
                state.pushLogFactory.reduce(
                        0L,
                        java.lang.Long::sum,
                        result
                )
        ).value;
        blackhole.consume(reduced);
    }

    @Benchmark
    public void flatMapPull(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Long> result =
                state.pullLogFactory.flatMap(
                        value -> state.pullLogFactory.source(state.mappedData),
                        state.pullLogFactory.source(state.sourceData)
                );
        java.lang.Long reduced = streams.higher.Id.prj(
                state.pullLogFactory.reduce(
                        0L,
                        java.lang.Long::sum,
                        result
                )
        ).value;
        blackhole.consume(reduced);
    }
}
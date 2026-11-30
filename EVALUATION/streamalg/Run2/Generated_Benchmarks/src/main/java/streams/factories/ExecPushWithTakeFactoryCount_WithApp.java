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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class ExecPushWithTakeFactoryCount_WithApp {

    @Param({"10", "1000"})
    int itemCount;

    @Param({"5", "250"})
    int takeCount;

    java.lang.Long[] values;
    streams.factories.ExecPushWithTakeFactory<streams.higher.Id.t> factory;
    streams.higher.App<streams.higher.Push.t, java.lang.Long> app;

    @Setup(Level.Trial)
    public void setup() {
        values = new java.lang.Long[itemCount];
        for (int i = 0; i < itemCount; i++) {
            values[i] = (long) (i + 1);
        }
        factory = new streams.factories.ExecPushWithTakeFactory<>(new streams.factories.ExecPushFactory());
        app = factory.take(takeCount, factory.source(values));
    }

    @Benchmark
    public void count(org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(streams.higher.Id.prj(factory.count(app)).value);
    }
}
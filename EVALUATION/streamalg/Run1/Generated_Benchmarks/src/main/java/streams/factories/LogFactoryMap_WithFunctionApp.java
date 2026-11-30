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
public class LogFactoryMap_WithFunctionApp {

    @Param({"10", "1000"})
    public int itemCount;

    public java.lang.Long[] input;
    public java.util.function.Function<java.lang.Long, java.lang.Long> mapper;
    public streams.factories.LogFactory<streams.higher.Id.t, streams.higher.Push.t> logFactory;

    @Setup(Level.Trial)
    public void setup() {
        input = new java.lang.Long[itemCount];
        for (int i = 0; i < itemCount; i++) {
            input[i] = (long) (i + 1);
        }
        mapper = value -> value * value + 3L;
        logFactory = new streams.factories.LogFactory<>(new streams.factories.ExecPushFactory());
    }

    @Benchmark
    public void map(Blackhole blackhole) {
        streams.higher.App<streams.higher.Push.t, java.lang.Long> source = logFactory.source(input);
        streams.higher.App<streams.higher.Push.t, java.lang.Long> mapped = logFactory.map(mapper, source);
        streams.higher.App<streams.higher.Id.t, java.lang.Long> reduced =
                logFactory.reduce(0L, java.lang.Long::sum, mapped);
        blackhole.consume(streams.higher.Id.prj(reduced).value);
    }
}
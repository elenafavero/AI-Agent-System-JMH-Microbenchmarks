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
public class ExecPullWithIterateFactoryReduce_WithObjectBinaryoperatorApp {
    @Param({"32", "1024"})
    public int itemCount;

    public streams.factories.ExecPullWithIterateFactory<streams.higher.Id.t> factory;
    public java.util.function.BinaryOperator<java.lang.Long> accumulator;
    public java.lang.Long identity;
    public java.lang.Long seed;
    public java.lang.Long stepValue;

    @Setup(Level.Trial)
    public void setUp() {
        this.factory = new streams.factories.ExecPullWithIterateFactory<>(new streams.factories.ExecPullFactory());
        this.accumulator = java.lang.Long::sum;
        this.identity = java.lang.Long.valueOf(0L);
        this.seed = java.lang.Long.valueOf(1L);
        this.stepValue = java.lang.Long.valueOf(3L);
    }

    @Benchmark
    public void reduce(Blackhole blackhole) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Long> app =
                this.factory.iterate(
                        this.seed,
                        value -> java.lang.Long.valueOf(value.longValue() + this.stepValue.longValue())
                );
        streams.higher.App<streams.higher.Id.t, java.lang.Long> result =
                this.factory.reduce(this.identity, this.accumulator, this.limit(app));
        blackhole.consume(streams.higher.Id.prj(result).value);
    }

    private streams.higher.App<streams.higher.Pull.t, java.lang.Long> limit(
            streams.higher.App<streams.higher.Pull.t, java.lang.Long> app) {
        final streams.higher.Pull<java.lang.Long> source = streams.higher.Pull.prj(app);
        return new streams.higher.Pull<java.lang.Long>() {
            int remaining = itemCount;

            @Override
            public boolean hasNext() {
                return remaining > 0 && source.hasNext();
            }

            @Override
            public java.lang.Long next() {
                remaining--;
                return source.next();
            }
        };
    }
}
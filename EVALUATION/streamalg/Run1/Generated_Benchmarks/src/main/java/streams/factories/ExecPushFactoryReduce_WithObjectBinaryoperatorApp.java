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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class ExecPushFactoryReduce_WithObjectBinaryoperatorApp {
    @Param({"10", "1000"})
    public int itemCount;

    public streams.factories.ExecPushFactory factory;
    public java.lang.Integer identity;
    public java.util.function.BinaryOperator<java.lang.Integer> accumulator;
    public java.lang.Integer[] data;
    public streams.higher.App<streams.higher.Push.t, java.lang.Integer> app;

    @Setup(Level.Trial)
    public void setup() {
        factory = new streams.factories.ExecPushFactory();
        identity = java.lang.Integer.valueOf(1);
        accumulator = java.lang.Integer::sum;
    }

    @Setup(Level.Iteration)
    public void setupIteration() {
        data = new java.lang.Integer[itemCount];
        for (int i = 0; i < itemCount; i++) {
            data[i] = java.lang.Integer.valueOf((i % 17) + 1);
        }
        app = factory.source(data);
    }

    @Benchmark
    public void reduce(org.openjdk.jmh.infra.Blackhole blackhole) {
        streams.higher.App<streams.higher.Id.t, java.lang.Integer> result = factory.reduce(identity, accumulator, app);
        blackhole.consume(streams.higher.Id.prj(result).value);
    }
}
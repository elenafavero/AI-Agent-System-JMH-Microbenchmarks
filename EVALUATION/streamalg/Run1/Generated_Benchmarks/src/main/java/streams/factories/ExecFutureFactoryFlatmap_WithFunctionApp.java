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
public class ExecFutureFactoryFlatmap_WithFunctionApp {

    @Param({"10", "1000"})
    public int itemCount;

    public java.lang.Long[] sourceValues;
    public java.lang.Long[] mappedValues;
    public streams.factories.ExecFutureFactory<streams.higher.Pull.t> factory;

    @Setup(Level.Trial)
    public void setUp() {
        this.sourceValues = new java.lang.Long[itemCount];
        this.mappedValues = new java.lang.Long[itemCount];
        for (int i = 0; i < itemCount; i++) {
            this.sourceValues[i] = (long) (i + 1);
            this.mappedValues[i] = (long) (i + 2);
        }
        this.factory = new streams.factories.ExecFutureFactory<>(new streams.factories.ExecPullFactory());
    }

    @Benchmark
    public void flatMap(org.openjdk.jmh.infra.Blackhole blackhole) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Long> stream =
                factory.flatMap(
                        value -> factory.source(mappedValues),
                        factory.source(sourceValues)
                );
        streams.higher.Future<java.lang.Long> future =
                streams.higher.Future.prj(factory.count(stream));
        try {
            blackhole.consume(future.get());
        } catch (java.lang.InterruptedException e) {
            throw new java.lang.RuntimeException(e);
        } catch (java.util.concurrent.ExecutionException e) {
            throw new java.lang.RuntimeException(e);
        }
    }
}
package streams.factories;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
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
public class ExecPullWithIterateFactoryReduce_WithObjectBinaryoperatorApp {

    @Param({"10", "1000"})
    public int itemCount;

    public ExecPullWithIterateFactory<streams.higher.Id.t> factory;
    public java.lang.Long identity;
    public java.util.function.BinaryOperator<java.lang.Long> accumulator;
    public java.lang.Long seed;

    @Setup
    public void setUp() {
        factory = new ExecPullWithIterateFactory<>(new ExecPullFactory());
        identity = java.lang.Long.valueOf(1L);
        accumulator = java.lang.Long::sum;
        seed = java.lang.Long.valueOf(1L);
    }

    @Benchmark
    public void reduce(org.openjdk.jmh.infra.Blackhole blackhole) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Long> app = new BoundedPull(seed, itemCount);
        blackhole.consume(streams.higher.Id.prj(factory.reduce(identity, accumulator, app)).value);
    }

    static final class BoundedPull implements streams.higher.Pull<java.lang.Long> {
        private final java.lang.Long start;
        private final int limit;
        private int index;
        private java.lang.Long current;

        BoundedPull(java.lang.Long start, int limit) {
            this.start = start;
            this.limit = limit;
        }

        @Override
        public boolean hasNext() {
            return index < limit;
        }

        @Override
        public java.lang.Long next() {
            if (index == 0) {
                current = start;
            } else {
                current = java.lang.Long.valueOf(current.longValue() + 1L);
            }
            index++;
            return current;
        }
    }
}
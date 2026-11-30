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
public class PullFactorySource_WithTarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public streams.factories.PullFactory pullFactory;
        public java.lang.Integer[] array;

        @Setup(Level.Trial)
        public void setup() {
            pullFactory = new streams.factories.PullFactory();
            array = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                array[i] = java.lang.Integer.valueOf(i + 1);
            }
        }
    }

    @Benchmark
    public void source(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Integer> app = state.pullFactory.source(state.array);
        streams.higher.Pull<java.lang.Integer> pull = streams.higher.Pull.prj(app);
        while (pull.hasNext()) {
            blackhole.consume(pull.next());
        }
    }
}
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
public class ExecPullWithTakeFactoryTake_WithIntApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int takeCount;
        public java.lang.Integer[] values;
        public streams.factories.ExecPullWithTakeFactory<streams.higher.Id.t> factory;

        @Setup(Level.Trial)
        public void setup() {
            this.factory = new streams.factories.ExecPullWithTakeFactory<>(new streams.factories.ExecPullFactory());
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            this.values = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                this.values[i] = i + 1;
            }
            this.takeCount = itemCount / 2;
            if (this.takeCount == 0) {
                this.takeCount = 1;
            }
        }
    }

    @Benchmark
    public void take(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Integer> source = state.factory.source(state.values);
        streams.higher.App<streams.higher.Pull.t, java.lang.Integer> taken = state.factory.take(state.takeCount, source);
        streams.higher.Pull<java.lang.Integer> pull = streams.higher.Pull.prj(taken);

        int consumed = 0;
        while (pull.hasNext()) {
            java.lang.Integer value = pull.next();
            blackhole.consume(value);
            consumed++;
        }

        blackhole.consume(consumed);
    }
}
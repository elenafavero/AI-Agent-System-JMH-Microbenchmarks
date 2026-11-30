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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class PushFactorySource_WithTarray {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public streams.factories.PushFactory factory;
        public java.lang.Integer[] array;

        @Setup
        public void setup() {
            factory = new streams.factories.PushFactory();
            array = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                array[i] = java.lang.Integer.valueOf(i);
            }
        }
    }

    @Benchmark
    public void source(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        streams.higher.App<streams.higher.Push.t, java.lang.Integer> app = state.factory.source(state.array);
        streams.higher.Push<java.lang.Integer> push = streams.higher.Push.prj(app);
        push.invoke(blackhole::consume);
        blackhole.consume(push);
        blackhole.consume(app);
    }
}
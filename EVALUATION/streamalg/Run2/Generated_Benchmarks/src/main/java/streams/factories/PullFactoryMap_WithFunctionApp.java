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
public class PullFactoryMap_WithFunctionApp {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        int itemCount;

        streams.factories.PullFactory factory;
        java.lang.Integer[] sourceArray;
        java.util.function.Function<java.lang.Integer, java.lang.Integer> mapper;
        int addend;

        @Setup(Level.Trial)
        public void setup() {
            factory = new streams.factories.PullFactory();
            sourceArray = new java.lang.Integer[itemCount];
            for (int i = 0; i < itemCount; i++) {
                sourceArray[i] = i + 1;
            }
            addend = 7;
            mapper = value -> value + addend;
        }
    }

    @Benchmark
    public void map(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        streams.higher.App<streams.higher.Pull.t, java.lang.Integer> source = state.factory.source(state.sourceArray);
        streams.higher.App<streams.higher.Pull.t, java.lang.Integer> mapped = state.factory.map(state.mapper, source);
        streams.higher.Pull<java.lang.Integer> pull = streams.higher.Pull.prj(mapped);
        while (pull.hasNext()) {
            blackhole.consume(pull.next());
        }
        blackhole.consume(pull);
        blackhole.consume(mapped);
    }
}
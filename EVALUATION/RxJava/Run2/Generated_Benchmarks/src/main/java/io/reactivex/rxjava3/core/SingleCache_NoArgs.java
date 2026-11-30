package io.reactivex.rxjava3.core;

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
public class SingleCache_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"100", "10000"})
        public int itemCount;

        public int value;
        public Single<Integer> source;
        public Single<Integer> cachedCold;
        public Single<Integer> cachedHot;

        @Setup(Level.Trial)
        public void setup() {
            value = itemCount;
            source = Single.fromCallable(new java.util.concurrent.Callable<Integer>() {
                @Override
                public Integer call() {
                    int sum = value;
                    for (int i = 0; i < itemCount; i++) {
                        sum += (i * 31) ^ (sum >>> 1);
                    }
                    return sum;
                }
            });
            cachedCold = source.cache();
            cachedHot = source.cache();
            cachedHot.blockingGet();
        }
    }

    @Benchmark
    public void uncachedSource(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        Integer value = state.source.blockingGet();
        blackhole.consume(value);
    }

    @Benchmark
    public void firstSubscriptionToCached(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        Integer value = state.cachedCold.blockingGet();
        blackhole.consume(value);
    }

    @Benchmark
    public void cachedReplay(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        Integer first = state.cachedHot.blockingGet();
        blackhole.consume(first);
        Integer second = state.cachedHot.blockingGet();
        blackhole.consume(second);
    }
}
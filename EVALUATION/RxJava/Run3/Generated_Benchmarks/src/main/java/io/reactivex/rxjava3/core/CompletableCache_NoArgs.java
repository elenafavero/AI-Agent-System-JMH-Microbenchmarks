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
public class CompletableCache_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int repeatCount;

        public int sourceValue;
        public io.reactivex.rxjava3.core.Completable source;

        @Setup(Level.Trial)
        public void setup() {
            sourceValue = 1;
            source = io.reactivex.rxjava3.core.Completable.fromAction(new io.reactivex.rxjava3.functions.Action() {
                @Override
                public void run() {
                    int v = sourceValue;
                    for (int i = 0; i < repeatCount; i++) {
                        v = v * 31 + i;
                    }
                    sourceValue = v;
                }
            });
        }
    }

    @Benchmark
    public void cache(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.InterruptedException {
        io.reactivex.rxjava3.core.Completable cached = state.source.cache();
        blackhole.consume(cached);

        io.reactivex.rxjava3.observers.TestObserver<Void> observer1 = cached.test();
        blackhole.consume(observer1);
        observer1.await();

        io.reactivex.rxjava3.observers.TestObserver<Void> observer2 = cached.test();
        blackhole.consume(observer2);
        observer2.await();

        blackhole.consume(state.sourceValue);
    }
}
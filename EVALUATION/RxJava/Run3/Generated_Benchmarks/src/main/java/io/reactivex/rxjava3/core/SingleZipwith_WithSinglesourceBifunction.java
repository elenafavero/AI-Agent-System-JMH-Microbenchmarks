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
public class SingleZipwith_WithSinglesourceBifunction {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public io.reactivex.rxjava3.core.Single<java.lang.Integer>[] leftSingles;
        public io.reactivex.rxjava3.core.SingleSource<java.lang.Integer>[] rightSources;
        public io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer> zipper;
        public int index;

        @Setup(Level.Trial)
        @SuppressWarnings("unchecked")
        public void setup() {
            leftSingles = (io.reactivex.rxjava3.core.Single<java.lang.Integer>[]) new io.reactivex.rxjava3.core.Single<?>[itemCount];
            rightSources = (io.reactivex.rxjava3.core.SingleSource<java.lang.Integer>[]) new io.reactivex.rxjava3.core.SingleSource<?>[itemCount];
            for (int i = 0; i < itemCount; i++) {
                java.lang.Integer leftValue = java.lang.Integer.valueOf(i + 1);
                java.lang.Integer rightValue = java.lang.Integer.valueOf(itemCount - i);
                leftSingles[i] = io.reactivex.rxjava3.core.Single.just(leftValue);
                rightSources[i] = io.reactivex.rxjava3.core.Single.just(rightValue);
            }
            zipper = new io.reactivex.rxjava3.functions.BiFunction<java.lang.Integer, java.lang.Integer, java.lang.Integer>() {
                @Override
                public java.lang.Integer apply(java.lang.Integer t1, java.lang.Integer t2) {
                    return java.lang.Integer.valueOf(t1.intValue() + t2.intValue());
                }
            };
            index = 0;
        }
    }

    @Benchmark
    public void zipWith(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        int idx = state.index;
        io.reactivex.rxjava3.core.Single<java.lang.Integer> left = state.leftSingles[idx];
        io.reactivex.rxjava3.core.SingleSource<java.lang.Integer> right = state.rightSources[idx];

        blackhole.consume(left);
        blackhole.consume(right);

        io.reactivex.rxjava3.core.Single<java.lang.Integer> result = left.zipWith(right, state.zipper);
        blackhole.consume(result);

        java.lang.Integer value = result.blockingGet();
        blackhole.consume(value);

        idx++;
        if (idx == state.itemCount) {
            idx = 0;
        }
        state.index = idx;
    }
}
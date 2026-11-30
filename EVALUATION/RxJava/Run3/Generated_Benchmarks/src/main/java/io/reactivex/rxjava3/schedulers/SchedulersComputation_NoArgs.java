package io.reactivex.rxjava3.schedulers;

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
public class SchedulersComputation_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100", "1000"})
        public int taskCount;

        @Param({"17", "31"})
        public int workTokens;

        public io.reactivex.rxjava3.core.Scheduler scheduler;
        public io.reactivex.rxjava3.core.Flowable<Integer> flowable;
        public int[] values;

        @Setup(Level.Iteration)
        public void setup() {
            scheduler = io.reactivex.rxjava3.schedulers.Schedulers.computation();

            values = new int[taskCount];
            int seed = workTokens;
            for (int i = 0; i < taskCount; i++) {
                seed = seed * 1664525 + 1013904223;
                values[i] = seed ^ (seed >>> 16);
            }

            flowable = io.reactivex.rxjava3.core.Flowable.fromArray(box(values))
                    .observeOn(scheduler)
                    .map(new io.reactivex.rxjava3.functions.Function<Integer, Integer>() {
                        @Override
                        public Integer apply(Integer value) {
                            int r = value.intValue();
                            for (int i = 0; i < workTokens; i++) {
                                r = r * 1664525 + 1013904223 + i;
                                r ^= (r >>> 16);
                            }
                            return Integer.valueOf(r);
                        }
                    });
        }

        private static Integer[] box(int[] source) {
            Integer[] boxed = new Integer[source.length];
            for (int i = 0; i < source.length; i++) {
                boxed[i] = Integer.valueOf(source[i]);
            }
            return boxed;
        }
    }

    @Benchmark
    public void computation(org.openjdk.jmh.infra.Blackhole blackhole, BenchmarkState state) {
        blackhole.consume(state.scheduler);
        blackhole.consume(state.values);
        blackhole.consume(state.flowable);

        state.flowable.blockingSubscribe(new io.reactivex.rxjava3.functions.Consumer<Integer>() {
            @Override
            public void accept(Integer value) {
                blackhole.consume(value);
            }
        });
    }
}
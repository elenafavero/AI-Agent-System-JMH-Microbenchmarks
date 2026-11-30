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
public class CompletableConcatarray_WithCompletablesourcearray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100", "1000"})
        public int sourceCount;

        public int baseWork;
        public int[] workPerSource;
        public int[] sink;
        public io.reactivex.rxjava3.core.CompletableSource[] sources;
        public java.util.concurrent.CountDownLatch done;
        public java.util.concurrent.atomic.AtomicReference<java.lang.Throwable> error;
        public io.reactivex.rxjava3.disposables.Disposable disposable;

        @Setup(Level.Trial)
        public void setup() {
            baseWork = 16;
            workPerSource = new int[sourceCount];
            sink = new int[sourceCount];
            sources = new io.reactivex.rxjava3.core.CompletableSource[sourceCount];

            for (int i = 0; i < sourceCount; i++) {
                workPerSource[i] = baseWork + (i & 7);
            }

            for (int i = 0; i < sourceCount; i++) {
                final int index = i;
                sources[i] = io.reactivex.rxjava3.core.Completable.fromRunnable(new java.lang.Runnable() {
                    @Override
                    public void run() {
                        int x = sink[index];
                        int localWork = workPerSource[index];
                        for (int j = 0; j < localWork; j++) {
                            x = x * 31 + j + index;
                        }
                        sink[index] = x;
                    }
                });
            }
        }

        @Setup(Level.Invocation)
        public void beforeInvocation() {
            done = new java.util.concurrent.CountDownLatch(1);
            error = new java.util.concurrent.atomic.AtomicReference<java.lang.Throwable>();
            disposable = null;
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.InterruptedException {
        io.reactivex.rxjava3.core.Completable completable = io.reactivex.rxjava3.core.Completable.concatArray(state.sources);
        blackhole.consume(completable);

        completable.subscribe(new io.reactivex.rxjava3.core.CompletableObserver() {
            @Override
            public void onSubscribe(io.reactivex.rxjava3.disposables.Disposable d) {
                state.disposable = d;
            }

            @Override
            public void onComplete() {
                state.done.countDown();
            }

            @Override
            public void onError(java.lang.Throwable e) {
                state.error.set(e);
                state.done.countDown();
            }
        });

        state.done.await();

        blackhole.consume(state.disposable);
        blackhole.consume(state.error.get());

        for (int i = 0; i < state.sink.length; i++) {
            blackhole.consume(state.sink[i]);
        }

        if (state.error.get() != null) {
            throw new java.lang.RuntimeException(state.error.get());
        }
    }
}
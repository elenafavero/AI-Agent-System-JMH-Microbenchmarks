package org.apache.logging.log4j.core.layout;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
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
public class HtmlLayoutAppendthrowableashtml_WithThrowableStringbuilder {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int stackDepth;

        public java.lang.Throwable throwable;
        public java.lang.StringBuilder stringBuilder;
        public org.apache.logging.log4j.core.layout.HtmlLayout layout;
        public java.lang.invoke.MethodHandle appendThrowableAsHtmlHandle;

        @Setup(Level.Trial)
        public void setUp() throws java.lang.IllegalAccessException, java.lang.NoSuchMethodException {
            this.layout = org.apache.logging.log4j.core.layout.HtmlLayout.newBuilder().build();
            this.throwable = createThrowableWithStackTrace(stackDepth);
            this.stringBuilder = new java.lang.StringBuilder(stackDepth * 128);
            this.appendThrowableAsHtmlHandle = java.lang.invoke.MethodHandles.privateLookupIn(
                    org.apache.logging.log4j.core.layout.HtmlLayout.class,
                    java.lang.invoke.MethodHandles.lookup())
                    .findVirtual(
                            org.apache.logging.log4j.core.layout.HtmlLayout.class,
                            "appendThrowableAsHtml",
                            java.lang.invoke.MethodType.methodType(
                                    void.class,
                                    java.lang.Throwable.class,
                                    java.lang.StringBuilder.class));
        }

        private java.lang.Throwable createThrowableWithStackTrace(int depth) {
            try {
                recurse(depth);
                return new java.lang.IllegalStateException("unreachable");
            } catch (java.lang.RuntimeException ex) {
                return ex;
            }
        }

        private void recurse(int depth) {
            if (depth <= 0) {
                throw new java.lang.RuntimeException("benchmark-exception-depth-" + stackDepth);
            }
            recurse(depth - 1);
        }
    }

    @Benchmark
    public void appendThrowableAsHtml(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.Throwable {
        state.stringBuilder.setLength(0);
        state.appendThrowableAsHtmlHandle.invokeExact(state.layout, state.throwable, state.stringBuilder);
        blackhole.consume(state.layout);
        blackhole.consume(state.throwable);
        blackhole.consume(state.stringBuilder);
        blackhole.consume(state.stringBuilder.length());
        blackhole.consume(state.stringBuilder.toString());
    }
}
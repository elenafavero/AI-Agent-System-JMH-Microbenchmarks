package gadt.evaluator;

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
public class IfAccept_WithVisitor {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        public java.lang.Boolean testValue;
        public java.lang.Integer thenValue;
        public java.lang.Integer elseValue;
        public gadt.evaluator.If<java.lang.Integer> expr;
        public gadt.evaluator.Visitor<gadt.evaluator.Id.t> visitor;

        @Setup
        public void setup() {
            testValue = java.lang.Boolean.TRUE;
            thenValue = java.lang.Integer.valueOf(42);
            elseValue = java.lang.Integer.valueOf(7);
            expr = new gadt.evaluator.If<>(
                new gadt.evaluator.BoolLit(testValue),
                new gadt.evaluator.IntLit(thenValue),
                new gadt.evaluator.IntLit(elseValue)
            );
            visitor = new gadt.evaluator.EvalVisitor();
        }
    }

    @Benchmark
    public void accept(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            gadt.App<gadt.evaluator.Id.t, java.lang.Integer> result = state.expr.accept(state.visitor);
            blackhole.consume(result);
        }
    }
}
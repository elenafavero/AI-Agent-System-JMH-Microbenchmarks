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
public class ExprAccept_WithVisitor {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        public gadt.evaluator.Expr<java.lang.Integer>[] expressions;
        public gadt.evaluator.Visitor<gadt.evaluator.Id.t> visitor;

        @Setup
        public void setup() {
            visitor = new gadt.evaluator.EvalVisitor();
            expressions = new gadt.evaluator.Expr[itemCount];
            for (int i = 0; i < itemCount; i++) {
                java.lang.Integer leftValue = java.lang.Integer.valueOf(i + 1);
                java.lang.Integer rightValue = java.lang.Integer.valueOf(i + 2);
                java.lang.Boolean condition = java.lang.Boolean.valueOf((i & 1) == 0);
                expressions[i] = new gadt.evaluator.If<>(
                        new gadt.evaluator.BoolLit(condition),
                        new gadt.evaluator.Plus(
                                new gadt.evaluator.IntLit(leftValue),
                                new gadt.evaluator.IntLit(rightValue)),
                        new gadt.evaluator.Plus(
                                new gadt.evaluator.IntLit(rightValue),
                                new gadt.evaluator.IntLit(leftValue)));
            }
        }
    }

    @Benchmark
    public void accept(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(state.expressions[i].accept(state.visitor));
        }
    }
}
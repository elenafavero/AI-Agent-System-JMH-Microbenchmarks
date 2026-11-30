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
import org.openjdk.jmh.infra.Blackhole;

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

        public gadt.evaluator.Expr<java.lang.Integer> expr;
        public gadt.evaluator.Visitor<gadt.evaluator.Id.t> visitor;
        public int seed;

        @Setup
        public void setup() {
            seed = 17;
            visitor = new gadt.evaluator.EvalVisitor();
            expr = createExpr(itemCount);
        }

        private gadt.evaluator.Expr<java.lang.Integer> createExpr(int depth) {
            gadt.evaluator.Expr<java.lang.Integer> current = new gadt.evaluator.IntLit(java.lang.Integer.valueOf(seed));
            for (int i = 1; i < depth; i++) {
                gadt.evaluator.Expr<java.lang.Integer> nextValue = new gadt.evaluator.IntLit(java.lang.Integer.valueOf(seed + i));
                gadt.evaluator.Expr<java.lang.Boolean> condition = new gadt.evaluator.BoolLit(java.lang.Boolean.valueOf((i & 1) == 0));
                gadt.evaluator.Expr<java.lang.Integer> plus = new gadt.evaluator.Plus(current, nextValue);
                current = new gadt.evaluator.If<>(condition, plus, current);
            }
            return current;
        }
    }

    @Benchmark
    public void accept(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            gadt.App<gadt.evaluator.Id.t, java.lang.Integer> result = state.expr.accept(state.visitor);
            blackhole.consume(result);
        }
    }
}
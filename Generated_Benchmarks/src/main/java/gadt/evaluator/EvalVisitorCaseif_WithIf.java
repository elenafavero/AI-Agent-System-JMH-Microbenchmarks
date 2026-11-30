package gadt.evaluator;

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
public class EvalVisitorCaseif_WithIf {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        public gadt.evaluator.EvalVisitor visitor;
        public gadt.evaluator.If<java.lang.Integer> exprTrue;
        public gadt.evaluator.If<java.lang.Integer> exprFalse;

        @Setup(Level.Trial)
        public void setup() {
            visitor = new gadt.evaluator.EvalVisitor();
            exprTrue = new gadt.evaluator.If<>(
                    new gadt.evaluator.BoolLit(java.lang.Boolean.TRUE),
                    createIntExpr(itemCount),
                    createIntExpr(itemCount + 1));
            exprFalse = new gadt.evaluator.If<>(
                    new gadt.evaluator.BoolLit(java.lang.Boolean.FALSE),
                    createIntExpr(itemCount),
                    createIntExpr(itemCount + 1));
        }

        private gadt.evaluator.Expr<java.lang.Integer> createIntExpr(int depth) {
            gadt.evaluator.Expr<java.lang.Integer> expr = new gadt.evaluator.IntLit(depth);
            for (int i = 1; i < depth; i++) {
                expr = new gadt.evaluator.Plus(expr, new gadt.evaluator.IntLit(i));
            }
            return expr;
        }
    }

    @Benchmark
    public void caseIf(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            gadt.App<gadt.evaluator.Id.t, java.lang.Integer> app =
                    ((i & 1) == 0) ? state.visitor.caseIf(state.exprTrue) : state.visitor.caseIf(state.exprFalse);
            blackhole.consume(gadt.evaluator.Id.prj(app).value);
        }
    }
}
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
        @Param({"32", "256"})
        public int itemCount;

        public If<java.lang.Integer>[] expressions;
        public Visitor<Id.t> visitor;

        @Setup
        public void setup() {
            expressions = new If[itemCount];
            visitor = new EvalVisitor();
            for (int i = 0; i < itemCount; i++) {
                Expr<java.lang.Boolean> test = new BoolLit((i & 1) == 0);
                Expr<java.lang.Integer> thenExpr = new Plus(new IntLit(i + 1), new IntLit(i + 2));
                Expr<java.lang.Integer> elseExpr = new Plus(new IntLit(i + 3), new IntLit(i + 4));
                expressions[i] = new If<>(test, thenExpr, elseExpr);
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
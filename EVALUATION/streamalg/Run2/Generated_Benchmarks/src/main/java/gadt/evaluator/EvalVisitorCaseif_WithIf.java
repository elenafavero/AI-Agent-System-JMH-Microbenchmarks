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
        //@Param({"10", "100"})
        @Param({"10"})
        public int itemCount;

        public int baseThenValue;
        public int baseElseValue;
        public gadt.evaluator.EvalVisitor visitor;
        public gadt.evaluator.If<java.lang.Integer>[] expressions;

        @Setup(Level.Trial)
        public void setup() {
            this.baseThenValue = 11;
            this.baseElseValue = 37;
            this.visitor = new gadt.evaluator.EvalVisitor();
            this.expressions = new gadt.evaluator.If[itemCount];
            for (int i = 0; i < itemCount; i++) {
                boolean testValue = (i & 1) == 0;
                this.expressions[i] = new gadt.evaluator.If<>(
                        new gadt.evaluator.BoolLit(java.lang.Boolean.valueOf(testValue)),
                        new gadt.evaluator.IntLit(java.lang.Integer.valueOf(baseThenValue + i)),
                        new gadt.evaluator.IntLit(java.lang.Integer.valueOf(baseElseValue + i))
                );
            }
        }
    }

    @Benchmark
    public void caseIf(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(state.visitor.caseIf(state.expressions[i]));
        }
    }
}
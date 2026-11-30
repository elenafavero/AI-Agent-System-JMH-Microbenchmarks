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
public class EvalVisitorCaseintlit_WithIntlit {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int baseValue;

        public gadt.evaluator.EvalVisitor visitor;
        public gadt.evaluator.IntLit[] expressions;

        @Setup(Level.Trial)
        public void setup() {
            baseValue = 42;
            visitor = new gadt.evaluator.EvalVisitor();
            expressions = new gadt.evaluator.IntLit[itemCount];
            for (int i = 0; i < itemCount; i++) {
                expressions[i] = new gadt.evaluator.IntLit(baseValue + i);
            }
        }
    }

    @Benchmark
    public void caseIntLit(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(state.visitor.caseIntLit(state.expressions[i]));
        }
    }
}
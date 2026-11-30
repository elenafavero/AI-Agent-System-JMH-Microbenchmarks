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
public class EvalVisitorCaseintlit_WithIntlit {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "256"})
        public int itemCount;

        public EvalVisitor visitor;
        public IntLit[] expressions;
        public int baseValue;

        @Setup
        public void setup() {
            visitor = new EvalVisitor();
            baseValue = 17;
            expressions = new IntLit[itemCount];
            for (int i = 0; i < itemCount; i++) {
                expressions[i] = new IntLit(baseValue + i);
            }
        }
    }

    @Benchmark
    public void benchmark(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(state.visitor.caseIntLit(state.expressions[i]));
        }
    }
}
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
import org.openjdk.jmh.infra.Blackhole;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class EvalVisitorCaseboollit_WithBoollit {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int itemCount;

        public gadt.evaluator.EvalVisitor visitor;
        public gadt.evaluator.BoolLit[] expressions;
        public boolean seed;

        @Setup(Level.Trial)
        public void setup() {
            visitor = new gadt.evaluator.EvalVisitor();
            expressions = new gadt.evaluator.BoolLit[itemCount];
            seed = true;
            for (int i = 0; i < itemCount; i++) {
                seed = !seed;
                expressions[i] = new gadt.evaluator.BoolLit(java.lang.Boolean.valueOf(seed));
            }
        }
    }

    @Benchmark
    public void caseBoolLit(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(gadt.evaluator.Id.prj(state.visitor.caseBoolLit(state.expressions[i])).value);
        }
    }
}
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
public class IntLitAccept_WithVisitor {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        public int baseValue;

        public gadt.evaluator.IntLit[] expressions;

        public gadt.evaluator.Visitor<gadt.evaluator.Id.t> visitor;

        @Setup(Level.Trial)
        public void setup() {
            baseValue = 42;
            expressions = new gadt.evaluator.IntLit[itemCount];
            for (int i = 0; i < itemCount; i++) {
                expressions[i] = new gadt.evaluator.IntLit(baseValue + i);
            }
            visitor = new gadt.evaluator.EvalVisitor();
        }
    }

    @Benchmark
    public void accept(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            gadt.App<gadt.evaluator.Id.t, java.lang.Integer> result = state.expressions[i].accept(state.visitor);
            blackhole.consume(result);
        }
    }
}
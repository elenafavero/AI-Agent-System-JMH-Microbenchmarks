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
        @Param({"128", "1024"})
        public int itemCount;

        public int inputValue;

        public gadt.evaluator.IntLit expr;

        public gadt.evaluator.Visitor<gadt.evaluator.Id.t> visitor;

        @Setup(Level.Trial)
        public void setup() {
            inputValue = 42;
            expr = new gadt.evaluator.IntLit(inputValue);
            visitor = new gadt.evaluator.EvalVisitor();
        }
    }

    @Benchmark
    public void accept(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(state.expr.accept(state.visitor));
        }
    }
}
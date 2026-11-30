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
public class BoolLitAccept_WithVisitor {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"64", "1024"})
        public int itemCount;

        public BoolLit[] expressions;
        public gadt.evaluator.Visitor<gadt.evaluator.Id.t> visitor;

        @Setup
        public void setup() {
            expressions = new BoolLit[itemCount];
            for (int i = 0; i < itemCount; i++) {
                expressions[i] = new BoolLit((i & 1) == 0);
            }
            visitor = new gadt.evaluator.EvalVisitor();
        }
    }

    @Benchmark
    public void accept(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            gadt.App<gadt.evaluator.Id.t, java.lang.Boolean> result = state.expressions[i].accept(state.visitor);
            blackhole.consume(result);
        }
    }
}
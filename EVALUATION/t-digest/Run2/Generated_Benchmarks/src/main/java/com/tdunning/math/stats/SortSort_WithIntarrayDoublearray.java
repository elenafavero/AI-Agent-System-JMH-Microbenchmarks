package com.tdunning.math.stats;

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
public class SortSort_WithIntarrayDoublearray {
    @State(Scope.Thread)
    public static class BenchmarkState {
        //@Param({"128", "4096"})
        @Param({"128"})

        public int itemCount;

        public int[] sourceOrder;
        public int[] workOrder;
        public double[] values;
        public long seed;

        @Setup(Level.Iteration)
        public void setup() {
            sourceOrder = new int[itemCount];
            workOrder = new int[itemCount];
            values = new double[itemCount];
            seed = 123456789L + itemCount;
            for (int i = 0; i < itemCount; i++) {
                sourceOrder[i] = i;
                seed = seed * 6364136223846793005L + 1442695040888963407L;
                values[i] = ((double) (seed >>> 11) / (double) (1L << 53)) * itemCount;
            }
        }
    }

    @Benchmark
    public void sort(BenchmarkState state, Blackhole blackhole) {
        System.arraycopy(state.sourceOrder, 0, state.workOrder, 0, state.itemCount);
        com.tdunning.math.stats.Sort.sort(state.workOrder, state.values);

        long checksum = 1L;
        double previous = state.values[state.workOrder[0]];
        checksum = 31L * checksum + state.workOrder[0];
        checksum = 31L * checksum + java.lang.Double.doubleToLongBits(previous);

        for (int i = 1; i < state.itemCount; i++) {
            int index = state.workOrder[i];
            double current = state.values[index];
            if (current < previous) {
                throw new java.lang.IllegalStateException("Sort produced non-monotonic order");
            }
            checksum = 31L * checksum + index;
            checksum = 31L * checksum + java.lang.Double.doubleToLongBits(current);
            previous = current;
        }

        blackhole.consume(checksum);
        blackhole.consume(state.workOrder);
    }
}
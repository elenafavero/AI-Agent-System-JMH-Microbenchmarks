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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class SortSort_WithIntarrayDoublearray {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024", "8192", "65536"})
        public int itemCount;

        public double[][] sourceValuesSets;
        public double[] workingValues;
        public int[] workingOrder;
        public int datasetCount;
        public int nextDataset;
        public long seed;

        @Setup(Level.Trial)
        public void setup() {
            datasetCount = 32;
            sourceValuesSets = new double[datasetCount][];
            workingValues = new double[itemCount];
            workingOrder = new int[itemCount];
            seed = 123456789L + itemCount;
            long x = seed;

            for (int d = 0; d < datasetCount; d++) {
                double[] values = new double[itemCount];
                for (int i = 0; i < itemCount; i++) {
                    x = x * 6364136223846793005L + 1442695040888963407L;
                    values[i] = ((double) (x >>> 11) / (double) (1L << 53)) * 2000.0 - 1000.0 + ((i + d) % 7) * 0.001;
                }
                sourceValuesSets[d] = values;
            }

            seed = x;
            nextDataset = 0;
        }
    }

    @Benchmark
    public void benchmark(SortSort_WithIntarrayDoublearray.BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        int index = state.nextDataset;
        state.nextDataset = index + 1;
        if (state.nextDataset == state.datasetCount) {
            state.nextDataset = 0;
        }

        double[] sourceValues = state.sourceValuesSets[index];
        double[] values = state.workingValues;
        int[] order = state.workingOrder;

        java.lang.System.arraycopy(sourceValues, 0, values, 0, state.itemCount);

        com.tdunning.math.stats.Sort.sort(order, values);

        blackhole.consume(order);
        blackhole.consume(values);
        blackhole.consume(order[0]);
        blackhole.consume(values[order[0]]);
        blackhole.consume(order[state.itemCount - 1]);
        blackhole.consume(values[order[state.itemCount - 1]]);
    }
}
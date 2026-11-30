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
@State(Scope.Thread)
public class MergingDigestAdd_WithList {
    @Param({"10", "100", "1000"})
    public int itemCount;

    public double compression;
    public java.util.List<com.tdunning.math.stats.TDigest> othersTemplate;
    public double[] seedValues;

    @Setup(Level.Trial)
    public void setup() {
        compression = 100.0;
        seedValues = new double[itemCount];
        for (int i = 0; i < itemCount; i++) {
            seedValues[i] = i * 0.5 + (i % 11) * 0.03125;
        }

        othersTemplate = new java.util.ArrayList<com.tdunning.math.stats.TDigest>(itemCount);
        for (int i = 0; i < itemCount; i++) {
            com.tdunning.math.stats.TDigest digest = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
            int samplesPerDigest = (i % 7) + 16;
            double base = seedValues[i];
            for (int j = 0; j < samplesPerDigest; j++) {
                double value = base + j * 0.125 + (j % 3) * 0.01;
                digest.add(value);
            }
            digest.compress();
            othersTemplate.add(digest);
        }
    }

    @Benchmark
    public void add(org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.List<com.tdunning.math.stats.TDigest> others =
                new java.util.ArrayList<com.tdunning.math.stats.TDigest>(othersTemplate);

        com.tdunning.math.stats.MergingDigest target =
                new com.tdunning.math.stats.MergingDigest(compression);

        blackhole.consume(others);
        blackhole.consume(target);

        target.add(others);

        blackhole.consume(target.centroidCount());
        blackhole.consume(target.size());
        blackhole.consume(target.quantile(0.5));
        blackhole.consume(target.quantile(0.9));
        blackhole.consume(target);
    }
}
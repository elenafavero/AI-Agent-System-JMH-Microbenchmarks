package org.apache.kafka.clients.producer;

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
public class RoundRobinPartitionerPartition_WithStringObjectBytearrayObjectBytearrayCluster {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"8", "64"})
        public int partitionCount;

        public java.lang.String topic;
        public java.lang.Object key;
        public byte[] keyBytes;
        public java.lang.Object value;
        public byte[] valueBytes;
        public org.apache.kafka.common.Cluster cluster;
        public RoundRobinPartitioner partitioner;

        @Setup(Level.Trial)
        public void setup() {
            topic = new java.lang.String("benchmark-topic");
            key = new java.lang.String("benchmark-key");
            value = new java.lang.String("benchmark-value");
            keyBytes = new byte[32];
            valueBytes = new byte[128];

            for (int i = 0; i < keyBytes.length; i++) {
                keyBytes[i] = (byte) (i + 1);
            }
            for (int i = 0; i < valueBytes.length; i++) {
                valueBytes[i] = (byte) (i + 7);
            }

            java.util.List<org.apache.kafka.common.Node> nodes = new java.util.ArrayList<>(partitionCount);
            for (int i = 0; i < partitionCount; i++) {
                nodes.add(new org.apache.kafka.common.Node(i, "localhost", 9092 + i));
            }

            java.util.List<org.apache.kafka.common.PartitionInfo> partitions = new java.util.ArrayList<>(partitionCount);
            for (int i = 0; i < partitionCount; i++) {
                org.apache.kafka.common.Node leader = nodes.get(i);
                org.apache.kafka.common.Node[] replicas = new org.apache.kafka.common.Node[] { leader };
                org.apache.kafka.common.Node[] inSyncReplicas = new org.apache.kafka.common.Node[] { leader };
                partitions.add(new org.apache.kafka.common.PartitionInfo(topic, i, leader, replicas, inSyncReplicas));
            }

            cluster = new org.apache.kafka.common.Cluster(
                "benchmark-cluster",
                nodes,
                partitions,
                java.util.Collections.<java.lang.String>emptySet(),
                java.util.Collections.<java.lang.String>emptySet()
            );

            partitioner = new RoundRobinPartitioner();
            partitioner.configure(java.util.Collections.<java.lang.String, java.lang.Object>emptyMap());
        }
    }

    @Benchmark
    public void benchmarkPartition(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.topic);
        blackhole.consume(state.key);
        blackhole.consume(state.keyBytes);
        blackhole.consume(state.value);
        blackhole.consume(state.valueBytes);
        blackhole.consume(state.cluster);
        blackhole.consume(state.partitioner);
        int result = state.partitioner.partition(
            state.topic,
            state.key,
            state.keyBytes,
            state.value,
            state.valueBytes,
            state.cluster
        );
        blackhole.consume(result);
    }
}
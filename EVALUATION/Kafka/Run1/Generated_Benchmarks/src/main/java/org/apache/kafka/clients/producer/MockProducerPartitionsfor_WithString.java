package org.apache.kafka.clients.producer;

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

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class MockProducerPartitionsfor_WithString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"8", "64"})
        public int partitionCount;

        public java.lang.String topic;
        public org.apache.kafka.common.Cluster cluster;
        public org.apache.kafka.clients.producer.MockProducer<java.lang.String, java.lang.String> producer;

        @Setup(Level.Trial)
        public void setup() {
            topic = new java.lang.String("benchmark-topic-" + partitionCount);

            java.util.List<org.apache.kafka.common.Node> nodes = new java.util.ArrayList<>();
            nodes.add(new org.apache.kafka.common.Node(0, "localhost", 9092));
            nodes.add(new org.apache.kafka.common.Node(1, "localhost", 9093));
            nodes.add(new org.apache.kafka.common.Node(2, "localhost", 9094));

            java.util.List<org.apache.kafka.common.PartitionInfo> partitions = new java.util.ArrayList<>(partitionCount);
            for (int i = 0; i < partitionCount; i++) {
                org.apache.kafka.common.Node leader = nodes.get(i % nodes.size());
                org.apache.kafka.common.Node[] replicas = new org.apache.kafka.common.Node[] {
                    nodes.get(0),
                    nodes.get(1),
                    nodes.get(2)
                };
                org.apache.kafka.common.Node[] inSyncReplicas = new org.apache.kafka.common.Node[] {
                    nodes.get(0),
                    nodes.get(1)
                };
                org.apache.kafka.common.Node[] offlineReplicas = new org.apache.kafka.common.Node[0];
                partitions.add(new org.apache.kafka.common.PartitionInfo(
                    topic,
                    i,
                    leader,
                    replicas,
                    inSyncReplicas,
                    offlineReplicas
                ));
            }

            java.util.Set<org.apache.kafka.common.PartitionInfo> partitionSet = new java.util.HashSet<>(partitions);
            java.util.Set<java.lang.String> unauthorizedTopics = new java.util.HashSet<>();
            java.util.Set<java.lang.String> invalidTopics = new java.util.HashSet<>();
            java.util.Set<java.lang.String> internalTopics = new java.util.HashSet<>();
            org.apache.kafka.common.Node controller = nodes.get(0);

            cluster = new org.apache.kafka.common.Cluster(
                "benchmark-cluster-" + partitionCount,
                nodes,
                partitionSet,
                unauthorizedTopics,
                invalidTopics,
                internalTopics,
                controller
            );
            producer = new org.apache.kafka.clients.producer.MockProducer<>(
                cluster,
                true,
                null,
                null,
                null
            );
        }
    }

    @Benchmark
    public void partitionsFor(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.List<org.apache.kafka.common.PartitionInfo> result = state.producer.partitionsFor(state.topic);
        blackhole.consume(state.producer);
        blackhole.consume(state.topic);
        blackhole.consume(result);
        for (org.apache.kafka.common.PartitionInfo partitionInfo : result) {
            blackhole.consume(partitionInfo);
        }
    }
}
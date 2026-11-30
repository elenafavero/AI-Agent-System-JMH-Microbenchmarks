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
public class KafkaProducerPartitionsfor_WithString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "256"})
        public int partitionCount;

        public String topic;
        public org.apache.kafka.common.Cluster cluster;
        public org.apache.kafka.clients.producer.MockProducer<java.lang.String, java.lang.String> producer;

        @Setup(Level.Trial)
        public void setup() {
            topic = "benchmark-topic-" + partitionCount;

            java.util.List<org.apache.kafka.common.PartitionInfo> partitionInfos = new java.util.ArrayList<>(partitionCount);
            java.util.List<org.apache.kafka.common.Node> nodes = new java.util.ArrayList<>(partitionCount);

            for (int i = 0; i < partitionCount; i++) {
                org.apache.kafka.common.Node node = new org.apache.kafka.common.Node(i, "localhost", 9092 + i);
                nodes.add(node);
            }

            for (int i = 0; i < partitionCount; i++) {
                org.apache.kafka.common.Node leader = nodes.get(i);
                org.apache.kafka.common.Node[] replicas = new org.apache.kafka.common.Node[] { leader };
                org.apache.kafka.common.Node[] inSyncReplicas = new org.apache.kafka.common.Node[] { leader };
                org.apache.kafka.common.Node[] offlineReplicas = new org.apache.kafka.common.Node[0];
                partitionInfos.add(new org.apache.kafka.common.PartitionInfo(
                        topic,
                        i,
                        leader,
                        replicas,
                        inSyncReplicas,
                        offlineReplicas
                ));
            }

            cluster = new org.apache.kafka.common.Cluster(
                    "benchmark-cluster-" + partitionCount,
                    nodes,
                    partitionInfos,
                    java.util.Collections.emptySet(),
                    java.util.Collections.emptySet()
            );

            producer = new org.apache.kafka.clients.producer.MockProducer<>(
                    cluster,
                    true,
                    null,
                    new org.apache.kafka.common.serialization.StringSerializer(),
                    new org.apache.kafka.common.serialization.StringSerializer()
            );
        }
    }

    @Benchmark
    public void partitionsFor(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.List<org.apache.kafka.common.PartitionInfo> partitions = state.producer.partitionsFor(state.topic);
        blackhole.consume(state.producer);
        blackhole.consume(state.topic);
        blackhole.consume(partitions);
        for (org.apache.kafka.common.PartitionInfo partition : partitions) {
            blackhole.consume(partition);
        }
    }
}
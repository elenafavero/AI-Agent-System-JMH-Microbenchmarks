package org.apache.kafka.clients.consumer;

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

import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class MockConsumerCommitasync_NoArgs {

    @Param({"10", "100"})
    public int partitionCount;

    public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
    public java.lang.String topic;

    @Setup
    public void setup() {
        consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST);
        topic = "benchmark-topic-" + partitionCount;

        java.util.List<org.apache.kafka.common.PartitionInfo> partitionInfos = new java.util.ArrayList<>(partitionCount);
        java.util.Collection<org.apache.kafka.common.TopicPartition> assignment = new java.util.ArrayList<>(partitionCount);
        java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> beginningOffsets = new java.util.HashMap<>(partitionCount);
        java.util.Map<org.apache.kafka.common.TopicPartition, org.apache.kafka.clients.consumer.OffsetAndMetadata> syncCommitOffsets = new java.util.HashMap<>(partitionCount);

        for (int i = 0; i < partitionCount; i++) {
            org.apache.kafka.common.PartitionInfo partitionInfo =
                new org.apache.kafka.common.PartitionInfo(topic, i, null, new org.apache.kafka.common.Node[0], new org.apache.kafka.common.Node[0]);
            org.apache.kafka.common.TopicPartition topicPartition = new org.apache.kafka.common.TopicPartition(topic, i);
            partitionInfos.add(partitionInfo);
            assignment.add(topicPartition);
            beginningOffsets.put(topicPartition, (long) (i + 1));
            syncCommitOffsets.put(topicPartition, new org.apache.kafka.clients.consumer.OffsetAndMetadata((long) (i + 1)));
        }

        consumer.updatePartitions(topic, partitionInfos);
        consumer.assign(assignment);
        consumer.updateBeginningOffsets(beginningOffsets);
        consumer.commitSync(syncCommitOffsets);
    }

    @Benchmark
    public void benchmark(org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(consumer);
        consumer.commitAsync();
        blackhole.consume(consumer.committed(new java.util.HashSet<>(consumer.assignment())));
    }
}
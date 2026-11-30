package org.apache.kafka.clients.consumer;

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
@State(Scope.Thread)
public class MockConsumerSeektobeginning_WithCollection {

    @Param({"10", "100"})
    public int partitionCount;

    private org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
    private java.util.List<org.apache.kafka.common.TopicPartition> partitions;
    private java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> beginningOffsets;
    private java.lang.String topicName;

    @Setup(Level.Iteration)
    public void setup() {
        consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST);
        topicName = "benchmark-topic-" + partitionCount;
        partitions = new java.util.ArrayList<>(partitionCount);
        beginningOffsets = new java.util.HashMap<>(partitionCount);

        for (int i = 0; i < partitionCount; i++) {
            org.apache.kafka.common.TopicPartition topicPartition =
                new org.apache.kafka.common.TopicPartition(topicName, i);
            partitions.add(topicPartition);
            beginningOffsets.put(topicPartition, (long) (i + 1));
        }

        consumer.assign(partitions);
        consumer.updateBeginningOffsets(beginningOffsets);
    }

    @Benchmark
    public void seekToBeginning(org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(consumer);
        blackhole.consume(partitions);
        consumer.seekToBeginning(partitions);
        for (org.apache.kafka.common.TopicPartition partition : partitions) {
            blackhole.consume(partition);
            blackhole.consume(consumer.position(partition));
        }
    }
}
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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class KafkaConsumerSeek_WithTopicpartitionLong {

    @Param({"10", "100"})
    public int partitionCount;

    @Param({"1000", "100000"})
    public long offset;

    @Param({"32", "256"})
    public int seekOperationsPerInvocation;

    public org.apache.kafka.clients.consumer.MockConsumer<byte[], byte[]> consumer;
    public java.util.List<org.apache.kafka.common.TopicPartition> assignment;
    public java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> beginningOffsets;
    public java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> endOffsets;
    public long[] offsets;
    public int partitionCursor;
    public String topic;

    @Setup(Level.Trial)
    public void setup() {
        topic = "benchmark-topic-" + partitionCount;
        consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST);
        assignment = new java.util.ArrayList<>(partitionCount);
        beginningOffsets = new java.util.HashMap<>(partitionCount);
        endOffsets = new java.util.HashMap<>(partitionCount);

        long baseOffset = offset;
        long rangeWidth = Math.max((long) seekOperationsPerInvocation, 1024L);

        for (int i = 0; i < partitionCount; i++) {
            org.apache.kafka.common.TopicPartition topicPartition = new org.apache.kafka.common.TopicPartition(topic, i);
            assignment.add(topicPartition);
            beginningOffsets.put(topicPartition, 0L);
            endOffsets.put(topicPartition, baseOffset + rangeWidth + i + 1L);
        }

        consumer.assign(assignment);
        consumer.updateBeginningOffsets(beginningOffsets);
        consumer.updateEndOffsets(endOffsets);

        offsets = new long[seekOperationsPerInvocation];
        for (int i = 0; i < seekOperationsPerInvocation; i++) {
            offsets[i] = baseOffset + (i % rangeWidth);
        }

        partitionCursor = partitionCount / 2;
    }

    @Benchmark
    public void benchmarkSeek(org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.kafka.clients.consumer.MockConsumer<byte[], byte[]> localConsumer = consumer;
        java.util.List<org.apache.kafka.common.TopicPartition> localAssignment = assignment;
        long[] localOffsets = offsets;
        int localPartitionCursor = partitionCursor;

        blackhole.consume(localConsumer);
        blackhole.consume(localAssignment);
        blackhole.consume(localOffsets);

        for (int i = 0; i < seekOperationsPerInvocation; i++) {
            org.apache.kafka.common.TopicPartition partition = localAssignment.get(localPartitionCursor);
            long targetOffset = localOffsets[i];

            blackhole.consume(partition);
            blackhole.consume(targetOffset);

            localConsumer.seek(partition, targetOffset);

            if (++localPartitionCursor == partitionCount) {
                localPartitionCursor = 0;
            }
        }

        partitionCursor = localPartitionCursor;
        blackhole.consume(partitionCursor);
    }
}
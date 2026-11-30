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
public class ConsumerRecordsPartitions_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int partitionCount;

        public ConsumerRecords<java.lang.String, java.lang.String> consumerRecords;
        public java.lang.String topicPrefix;
        public java.lang.String keyPrefix;
        public java.lang.String valuePrefix;
        public long baseOffset;

        @Setup(Level.Trial)
        public void setup() {
            topicPrefix = "topic-";
            keyPrefix = "key-";
            valuePrefix = "value-";
            baseOffset = 100L;

            java.util.Map<org.apache.kafka.common.TopicPartition, java.util.List<ConsumerRecord<java.lang.String, java.lang.String>>> recordsMap =
                new java.util.HashMap<>();
            java.util.Map<org.apache.kafka.common.TopicPartition, OffsetAndMetadata> nextOffsets =
                new java.util.HashMap<>();

            for (int i = 0; i < partitionCount; i++) {
                org.apache.kafka.common.TopicPartition topicPartition =
                    new org.apache.kafka.common.TopicPartition(topicPrefix + (i % 7), i);

                java.util.List<ConsumerRecord<java.lang.String, java.lang.String>> partitionRecords =
                    new java.util.ArrayList<>();
                ConsumerRecord<java.lang.String, java.lang.String> record =
                    new ConsumerRecord<>(topicPrefix + (i % 7), i, baseOffset + i, keyPrefix + i, valuePrefix + i);
                partitionRecords.add(record);

                recordsMap.put(topicPartition, partitionRecords);
                nextOffsets.put(topicPartition, new OffsetAndMetadata(baseOffset + i + 1));
            }

            consumerRecords = new ConsumerRecords<>(recordsMap, nextOffsets);
        }
    }

    @Benchmark
    public void partitions(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.Set<org.apache.kafka.common.TopicPartition> partitions = state.consumerRecords.partitions();
        blackhole.consume(partitions);
        for (org.apache.kafka.common.TopicPartition partition : partitions) {
            blackhole.consume(partition);
        }
    }
}
package org.apache.kafka.clients.consumer;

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
public class ConsumerRecordsRecords_WithTopicpartition {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int recordCount;

        public java.lang.String topic;
        public int partition;
        public org.apache.kafka.common.TopicPartition topicPartition;
        public ConsumerRecords<java.lang.String, java.lang.String> consumerRecords;

        @Setup(Level.Trial)
        public void setup() {
            topic = "benchmark-topic";
            partition = 1;
            topicPartition = new org.apache.kafka.common.TopicPartition(topic, partition);

            java.util.List<ConsumerRecord<java.lang.String, java.lang.String>> partitionRecords =
                new java.util.ArrayList<>(recordCount);

            for (int i = 0; i < recordCount; i++) {
                java.lang.String key = "key-" + i;
                java.lang.String value = "value-" + i;
                ConsumerRecord<java.lang.String, java.lang.String> record =
                    new ConsumerRecord<>(topic, partition, i, key, value);
                partitionRecords.add(record);
            }

            java.util.Map<org.apache.kafka.common.TopicPartition, java.util.List<ConsumerRecord<java.lang.String, java.lang.String>>> recordsMap =
                new java.util.HashMap<>();
            recordsMap.put(topicPartition, partitionRecords);

            java.util.Map<org.apache.kafka.common.TopicPartition, OffsetAndMetadata> nextOffsets =
                new java.util.HashMap<>();
            nextOffsets.put(topicPartition, new OffsetAndMetadata(recordCount));

            consumerRecords = new ConsumerRecords<>(recordsMap, nextOffsets);
        }
    }

    @Benchmark
    public void records(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.List<ConsumerRecord<java.lang.String, java.lang.String>> records =
            state.consumerRecords.records(state.topicPartition);
        blackhole.consume(records);
        for (ConsumerRecord<java.lang.String, java.lang.String> record : records) {
            blackhole.consume(record);
        }
    }
}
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
public class ConsumerRecordsCount_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int itemCount;

        @Param({"2", "8"})
        public int partitionCount;

        public org.apache.kafka.clients.consumer.ConsumerRecords<java.lang.String, java.lang.String> consumerRecords;
        public java.lang.String topic;
        public java.lang.String valuePrefix;
        public java.lang.String keyPrefix;

        @Setup(Level.Trial)
        public void setup() {
            topic = "benchmark-topic";
            valuePrefix = "value-";
            keyPrefix = "key-";

            java.util.Map<org.apache.kafka.common.TopicPartition, java.util.List<org.apache.kafka.clients.consumer.ConsumerRecord<java.lang.String, java.lang.String>>> recordsMap =
                    new java.util.HashMap<>();
            java.util.Map<org.apache.kafka.common.TopicPartition, org.apache.kafka.clients.consumer.OffsetAndMetadata> nextOffsets =
                    new java.util.HashMap<>();

            int basePerPartition = itemCount / partitionCount;
            int remainder = itemCount % partitionCount;
            long globalOffset = 0L;

            for (int partition = 0; partition < partitionCount; partition++) {
                int recordsInPartition = basePerPartition + (partition < remainder ? 1 : 0);
                org.apache.kafka.common.TopicPartition topicPartition =
                        new org.apache.kafka.common.TopicPartition(topic, partition);
                java.util.List<org.apache.kafka.clients.consumer.ConsumerRecord<java.lang.String, java.lang.String>> partitionRecords =
                        new java.util.ArrayList<>(recordsInPartition);

                for (int i = 0; i < recordsInPartition; i++) {
                    org.apache.kafka.clients.consumer.ConsumerRecord<java.lang.String, java.lang.String> record =
                            new org.apache.kafka.clients.consumer.ConsumerRecord<>(
                                    topic,
                                    partition,
                                    globalOffset,
                                    keyPrefix + globalOffset,
                                    valuePrefix + globalOffset
                            );
                    partitionRecords.add(record);
                    globalOffset++;
                }

                recordsMap.put(topicPartition, partitionRecords);
                nextOffsets.put(topicPartition, new org.apache.kafka.clients.consumer.OffsetAndMetadata(globalOffset));
            }

            consumerRecords = new org.apache.kafka.clients.consumer.ConsumerRecords<>(recordsMap, nextOffsets);
        }
    }

    @Benchmark
    public void count(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.kafka.clients.consumer.ConsumerRecords<java.lang.String, java.lang.String> records = state.consumerRecords;
        blackhole.consume(records);
        int result = records.count();
        blackhole.consume(result);
    }
}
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
public class ConsumerRecordsIterator_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "1000"})
        public int recordCount;

        @Param({"2", "8"})
        public int partitionCount;

        public org.apache.kafka.clients.consumer.ConsumerRecords<java.lang.String, java.lang.String> consumerRecords;

        @Setup(Level.Trial)
        public void setup() {
            java.util.Map<org.apache.kafka.common.TopicPartition, java.util.List<org.apache.kafka.clients.consumer.ConsumerRecord<java.lang.String, java.lang.String>>> recordsMap =
                    new java.util.HashMap<>();
            java.util.Map<org.apache.kafka.common.TopicPartition, org.apache.kafka.clients.consumer.OffsetAndMetadata> nextOffsets =
                    new java.util.HashMap<>();

            int recordsPerPartition = java.lang.Math.max(1, recordCount / partitionCount);
            int created = 0;

            for (int partition = 0; partition < partitionCount; partition++) {
                org.apache.kafka.common.TopicPartition topicPartition =
                        new org.apache.kafka.common.TopicPartition("benchmark-topic", partition);
                java.util.List<org.apache.kafka.clients.consumer.ConsumerRecord<java.lang.String, java.lang.String>> partitionRecords =
                        new java.util.ArrayList<>();

                for (int i = 0; i < recordsPerPartition && created < recordCount; i++) {
                    long offset = created;
                    java.lang.String key = "key-" + partition + "-" + created;
                    java.lang.String value = "value-" + partition + "-" + created;
                    partitionRecords.add(new org.apache.kafka.clients.consumer.ConsumerRecord<>("benchmark-topic", partition, offset, key, value));
                    created++;
                }

                recordsMap.put(topicPartition, partitionRecords);
                nextOffsets.put(topicPartition, new org.apache.kafka.clients.consumer.OffsetAndMetadata(created));
            }

            while (created < recordCount) {
                int partition = created % partitionCount;
                org.apache.kafka.common.TopicPartition topicPartition =
                        new org.apache.kafka.common.TopicPartition("benchmark-topic", partition);
                java.util.List<org.apache.kafka.clients.consumer.ConsumerRecord<java.lang.String, java.lang.String>> partitionRecords =
                        recordsMap.get(topicPartition);
                long offset = created;
                java.lang.String key = "key-" + partition + "-" + created;
                java.lang.String value = "value-" + partition + "-" + created;
                partitionRecords.add(new org.apache.kafka.clients.consumer.ConsumerRecord<>("benchmark-topic", partition, offset, key, value));
                created++;
                nextOffsets.put(topicPartition, new org.apache.kafka.clients.consumer.OffsetAndMetadata(created));
            }

            consumerRecords = new org.apache.kafka.clients.consumer.ConsumerRecords<>(recordsMap, nextOffsets);
        }
    }

    @Benchmark
    public void iterator(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.Iterator<org.apache.kafka.clients.consumer.ConsumerRecord<java.lang.String, java.lang.String>> iterator =
                state.consumerRecords.iterator();
        blackhole.consume(iterator);
        while (iterator.hasNext()) {
            org.apache.kafka.clients.consumer.ConsumerRecord<java.lang.String, java.lang.String> record = iterator.next();
            blackhole.consume(record);
        }
    }
}
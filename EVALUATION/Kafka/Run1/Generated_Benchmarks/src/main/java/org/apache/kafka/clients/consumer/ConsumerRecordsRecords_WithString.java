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
public class ConsumerRecordsRecords_WithString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int recordCount;

        public java.lang.String topic;
        public java.lang.String otherTopic;
        public ConsumerRecords<java.lang.String, java.lang.String> consumerRecords;

        @Setup(Level.Trial)
        public void setup() {
            topic = new java.lang.String("benchmark-topic");
            otherTopic = new java.lang.String("other-topic");

            java.util.List<ConsumerRecord<java.lang.String, java.lang.String>> matchingRecords =
                new java.util.ArrayList<>(recordCount);
            java.util.List<ConsumerRecord<java.lang.String, java.lang.String>> nonMatchingRecords =
                new java.util.ArrayList<>(recordCount);

            for (int i = 0; i < recordCount; i++) {
                java.lang.String matchingKey = "key-" + i;
                java.lang.String matchingValue = "value-" + i;
                matchingRecords.add(new ConsumerRecord<>(topic, 0, i, matchingKey, matchingValue));

                java.lang.String nonMatchingKey = "other-key-" + i;
                java.lang.String nonMatchingValue = "other-value-" + i;
                nonMatchingRecords.add(new ConsumerRecord<>(otherTopic, 1, i, nonMatchingKey, nonMatchingValue));
            }

            java.util.Map<org.apache.kafka.common.TopicPartition, java.util.List<ConsumerRecord<java.lang.String, java.lang.String>>> recordsMap =
                new java.util.HashMap<>();
            recordsMap.put(new org.apache.kafka.common.TopicPartition(topic, 0), matchingRecords);
            recordsMap.put(new org.apache.kafka.common.TopicPartition(otherTopic, 1), nonMatchingRecords);

            java.util.Map<org.apache.kafka.common.TopicPartition, OffsetAndMetadata> nextOffsets =
                new java.util.HashMap<>();
            nextOffsets.put(new org.apache.kafka.common.TopicPartition(topic, 0), new OffsetAndMetadata(recordCount));
            nextOffsets.put(new org.apache.kafka.common.TopicPartition(otherTopic, 1), new OffsetAndMetadata(recordCount));

            consumerRecords = new ConsumerRecords<>(recordsMap, nextOffsets);
        }
    }

    @Benchmark
    public void records(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Iterable<ConsumerRecord<java.lang.String, java.lang.String>> iterable =
            state.consumerRecords.records(state.topic);
        blackhole.consume(iterable);
        for (ConsumerRecord<java.lang.String, java.lang.String> record : iterable) {
            blackhole.consume(record);
            blackhole.consume(record.topic());
            blackhole.consume(record.partition());
            blackhole.consume(record.offset());
            blackhole.consume(record.key());
            blackhole.consume(record.value());
        }
    }
}
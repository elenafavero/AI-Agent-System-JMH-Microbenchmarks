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
public class KafkaConsumerSubscribe_WithCollection {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100", "1000"})
        public int topicCount;

        public java.util.Properties properties;
        public java.util.Collection<java.lang.String> topics;
        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public org.apache.kafka.clients.consumer.OffsetResetStrategy offsetResetStrategy;
        public java.util.Map<java.lang.String, java.util.List<org.apache.kafka.common.PartitionInfo>> partitionsByTopic;
        public java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> beginningOffsets;
        public java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> endOffsets;

        @Setup(Level.Trial)
        public void setup() {
            properties = new java.util.Properties();
            properties.put("key.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
            properties.put("value.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");

            offsetResetStrategy = org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST;
            topics = new java.util.ArrayList<>(topicCount);
            partitionsByTopic = new java.util.HashMap<>(topicCount);
            beginningOffsets = new java.util.HashMap<>(topicCount);
            endOffsets = new java.util.HashMap<>(topicCount);

            for (int i = 0; i < topicCount; i++) {
                java.lang.String topic = "benchmark-topic-" + topicCount + "-" + i;
                topics.add(topic);

                org.apache.kafka.common.PartitionInfo partitionInfo =
                    new org.apache.kafka.common.PartitionInfo(topic, 0, null, null, null);
                java.util.List<org.apache.kafka.common.PartitionInfo> partitionInfos =
                    java.util.Collections.singletonList(partitionInfo);
                partitionsByTopic.put(topic, partitionInfos);

                org.apache.kafka.common.TopicPartition topicPartition =
                    new org.apache.kafka.common.TopicPartition(topic, 0);
                beginningOffsets.put(topicPartition, java.lang.Long.valueOf(0L));
                endOffsets.put(topicPartition, java.lang.Long.valueOf(1L));
            }
        }

        @Setup(Level.Iteration)
        public void setupConsumer() {
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(offsetResetStrategy);
            for (java.util.Map.Entry<java.lang.String, java.util.List<org.apache.kafka.common.PartitionInfo>> entry : partitionsByTopic.entrySet()) {
                consumer.updatePartitions(entry.getKey(), entry.getValue());
            }
            consumer.updateBeginningOffsets(beginningOffsets);
            consumer.updateEndOffsets(endOffsets);
        }

        @org.openjdk.jmh.annotations.TearDown(Level.Iteration)
        public void tearDownConsumer() {
            consumer.close();
        }
    }

    @Benchmark
    public void subscribe(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.topics);
        blackhole.consume(state.consumer);
        state.consumer.subscribe(state.topics);
        blackhole.consume(state.consumer.subscription());
    }
}
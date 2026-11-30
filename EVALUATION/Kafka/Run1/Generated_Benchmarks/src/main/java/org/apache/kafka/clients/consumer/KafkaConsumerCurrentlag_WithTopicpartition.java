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
public class KafkaConsumerCurrentlag_WithTopicpartition {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"topicA", "topicB"})
        public String topic;

        @Param({"1", "8"})
        public int partitionValue;

        @Param({"100", "1000"})
        public long lagValue;

        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public org.apache.kafka.common.TopicPartition topicPartition;
        public long beginningOffset;
        public long currentOffset;
        public long endOffset;
        public java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> beginningOffsets;
        public java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> endOffsets;
        public java.util.List<org.apache.kafka.common.TopicPartition> assignment;

        @Setup(Level.Iteration)
        public void setup() {
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST);
            topicPartition = new org.apache.kafka.common.TopicPartition(topic, partitionValue);
            beginningOffset = partitionValue;
            currentOffset = partitionValue * 10L;
            endOffset = currentOffset + lagValue;
            beginningOffsets = java.util.Collections.singletonMap(topicPartition, beginningOffset);
            endOffsets = java.util.Collections.singletonMap(topicPartition, endOffset);
            assignment = java.util.Collections.singletonList(topicPartition);
            consumer.updateBeginningOffsets(beginningOffsets);
            consumer.updateEndOffsets(endOffsets);
            consumer.assign(assignment);
            consumer.seek(topicPartition, currentOffset);
        }
    }

    @Benchmark
    public void currentLag(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.consumer);
        blackhole.consume(state.topicPartition);
        blackhole.consume(state.beginningOffsets);
        blackhole.consume(state.endOffsets);
        blackhole.consume(state.assignment);
        blackhole.consume(state.beginningOffset);
        blackhole.consume(state.currentOffset);
        blackhole.consume(state.endOffset);
        java.util.OptionalLong result = state.consumer.currentLag(state.topicPartition);
        blackhole.consume(result);
    }
}
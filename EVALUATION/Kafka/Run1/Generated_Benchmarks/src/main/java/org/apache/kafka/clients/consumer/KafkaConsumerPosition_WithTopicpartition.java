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

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class KafkaConsumerPosition_WithTopicpartition {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"topicA", "topicB"})
        public String topic;

        @Param({"1", "8"})
        public int partitionValue;

        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public org.apache.kafka.common.TopicPartition topicPartition;
        public long offsetValue;

        @Setup(Level.Trial)
        public void setup() {
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST);
        }

        @Setup(Level.Iteration)
        public void prepare() {
            topicPartition = new org.apache.kafka.common.TopicPartition(topic, partitionValue);
            offsetValue = partitionValue * 100L + topic.length();
            consumer.updateBeginningOffsets(java.util.Collections.singletonMap(topicPartition, 0L));
            consumer.assign(java.util.Collections.singletonList(topicPartition));
            consumer.seek(topicPartition, offsetValue);
        }
    }

    @Benchmark
    public void position(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.consumer);
        blackhole.consume(state.topicPartition);
        blackhole.consume(state.offsetValue);
        long result = state.consumer.position(state.topicPartition);
        blackhole.consume(result);
    }
}
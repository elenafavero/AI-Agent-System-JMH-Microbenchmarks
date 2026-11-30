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
public class KafkaConsumerGroupmetadata_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"group-alpha", "group-beta"})
        public String groupId;

        @Param({"client-alpha", "client-beta"})
        public String clientId;

        @Param({"1", "8"})
        public int partitionCount;

        @Param({"subscribe", "assign"})
        public String membershipMode;

        public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
        public java.lang.String topic;
        public java.util.List<org.apache.kafka.common.PartitionInfo> partitionInfos;
        public java.util.List<org.apache.kafka.common.TopicPartition> topicPartitions;
        public java.time.Duration pollTimeout;

        @Setup(Level.Iteration)
        public void setup() {
            consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST);
            topic = "topic-" + groupId + "-" + clientId + "-" + membershipMode + "-" + partitionCount;
            pollTimeout = java.time.Duration.ofMillis(1L);
            partitionInfos = new java.util.ArrayList<>(partitionCount);
            topicPartitions = new java.util.ArrayList<>(partitionCount);

            for (int partition = 0; partition < partitionCount; partition++) {
                org.apache.kafka.common.PartitionInfo partitionInfo =
                    new org.apache.kafka.common.PartitionInfo(topic, partition, null, null, null);
                org.apache.kafka.common.TopicPartition topicPartition =
                    new org.apache.kafka.common.TopicPartition(topic, partition);
                partitionInfos.add(partitionInfo);
                topicPartitions.add(topicPartition);
            }

            consumer.updatePartitions(topic, partitionInfos);

            java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> beginningOffsets =
                new java.util.HashMap<>(partitionCount);
            java.util.Map<org.apache.kafka.common.TopicPartition, java.lang.Long> endOffsets =
                new java.util.HashMap<>(partitionCount);

            for (int partition = 0; partition < partitionCount; partition++) {
                org.apache.kafka.common.TopicPartition topicPartition = topicPartitions.get(partition);
                beginningOffsets.put(topicPartition, java.lang.Long.valueOf(0L));
                endOffsets.put(topicPartition, java.lang.Long.valueOf(1000L + partition));
            }

            consumer.updateBeginningOffsets(beginningOffsets);
            consumer.updateEndOffsets(endOffsets);

            if ("subscribe".equals(membershipMode)) {
                consumer.schedulePollTask(new java.lang.Runnable() {
                    @Override
                    public void run() {
                        consumer.rebalance(topicPartitions);
                    }
                });
                consumer.subscribe(java.util.Collections.singletonList(topic));
                org.apache.kafka.clients.consumer.ConsumerRecords<java.lang.String, java.lang.String> records =
                    consumer.poll(pollTimeout);
                if (records != null) {
                    records.count();
                }
            } else {
                consumer.assign(topicPartitions);
                for (int partition = 0; partition < partitionCount; partition++) {
                    consumer.seek(topicPartitions.get(partition), 10L + partition);
                }
                org.apache.kafka.clients.consumer.ConsumerRecords<java.lang.String, java.lang.String> records =
                    consumer.poll(pollTimeout);
                if (records != null) {
                    records.count();
                }
            }

            java.util.Set<org.apache.kafka.common.TopicPartition> currentAssignment = consumer.assignment();
            if (!currentAssignment.isEmpty()) {
                consumer.pause(currentAssignment);
                consumer.resume(currentAssignment);
            }

            java.util.Set<java.lang.String> currentSubscription = consumer.subscription();
            if (!currentSubscription.isEmpty()) {
                currentSubscription.size();
            }
        }
    }

    @Benchmark
    public void groupMetadata(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.Set<org.apache.kafka.common.TopicPartition> assignment = state.consumer.assignment();
        blackhole.consume(assignment);

        java.util.Set<java.lang.String> subscription = state.consumer.subscription();
        blackhole.consume(subscription);

        org.apache.kafka.clients.consumer.ConsumerGroupMetadata result = state.consumer.groupMetadata();
        blackhole.consume(result);
        blackhole.consume(result.groupId());
        blackhole.consume(result.generationId());
        blackhole.consume(result.memberId());
        blackhole.consume(result.groupInstanceId());
    }
}
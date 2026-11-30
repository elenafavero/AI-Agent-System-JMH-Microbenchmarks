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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(java.util.concurrent.TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = java.util.concurrent.TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = java.util.concurrent.TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class KafkaConsumerSubscribe_WithCollectionConsumerrebalancelistener {

    @Param({"10", "100", "1000"})
    int topicCount;

    private java.util.List<java.lang.String> topics;
    private java.util.Map<java.lang.String, java.util.List<org.apache.kafka.common.PartitionInfo>> partitionsByTopic;
    private org.apache.kafka.clients.consumer.ConsumerRebalanceListener listener;
    private org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
    private java.time.Duration pollTimeout;

    @Setup(Level.Trial)
    public void setup() {
        java.util.ArrayList<java.lang.String> topicList = new java.util.ArrayList<>(topicCount);
        java.util.HashMap<java.lang.String, java.util.List<org.apache.kafka.common.PartitionInfo>> metadata =
            new java.util.HashMap<>(topicCount);

        for (int i = 0; i < topicCount; i++) {
            java.lang.String topic = "benchmark-topic-" + topicCount + "-" + i;
            topicList.add(topic);
            metadata.put(
                topic,
                java.util.Collections.singletonList(
                    new org.apache.kafka.common.PartitionInfo(topic, 0, null, null, null)
                )
            );
        }

        topics = java.util.Collections.unmodifiableList(topicList);
        partitionsByTopic = java.util.Collections.unmodifiableMap(metadata);
        pollTimeout = java.time.Duration.ofMillis(1L);

        listener = new org.apache.kafka.clients.consumer.ConsumerRebalanceListener() {
            @Override
            public void onPartitionsRevoked(java.util.Collection<org.apache.kafka.common.TopicPartition> partitions) {
            }

            @Override
            public void onPartitionsAssigned(java.util.Collection<org.apache.kafka.common.TopicPartition> partitions) {
            }
        };

        consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(
            org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST
        );

        for (java.util.Map.Entry<java.lang.String, java.util.List<org.apache.kafka.common.PartitionInfo>> entry : partitionsByTopic.entrySet()) {
            consumer.updatePartitions(entry.getKey(), entry.getValue());
        }
    }

    @Setup(Level.Invocation)
    public void prepareInvocation() {
        consumer.unsubscribe();
    }

    @Benchmark
    public void benchmark(org.openjdk.jmh.infra.Blackhole blackhole) {
        consumer.schedulePollTask(new java.lang.Runnable() {
            @Override
            public void run() {
                java.util.ArrayList<org.apache.kafka.common.TopicPartition> assignedPartitions =
                    new java.util.ArrayList<>(topicCount);
                java.util.HashMap<org.apache.kafka.common.TopicPartition, java.lang.Long> beginningOffsets =
                    new java.util.HashMap<>(topicCount);

                for (java.lang.String topic : topics) {
                    org.apache.kafka.common.TopicPartition topicPartition =
                        new org.apache.kafka.common.TopicPartition(topic, 0);
                    assignedPartitions.add(topicPartition);
                    beginningOffsets.put(topicPartition, 0L);
                }

                consumer.rebalance(assignedPartitions);
                consumer.updateBeginningOffsets(beginningOffsets);

                blackhole.consume(assignedPartitions);
                blackhole.consume(beginningOffsets);
            }
        });

        consumer.subscribe(topics, listener);
        org.apache.kafka.clients.consumer.ConsumerRecords<java.lang.String, java.lang.String> records =
            consumer.poll(pollTimeout);
        java.util.Set<java.lang.String> subscription = consumer.subscription();
        java.util.Set<org.apache.kafka.common.TopicPartition> assignment = consumer.assignment();

        blackhole.consume(records);
        blackhole.consume(subscription);
        blackhole.consume(assignment);
    }
}
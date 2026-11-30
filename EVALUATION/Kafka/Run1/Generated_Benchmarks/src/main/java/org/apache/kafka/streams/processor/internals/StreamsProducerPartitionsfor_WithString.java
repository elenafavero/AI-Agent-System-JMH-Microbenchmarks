package org.apache.kafka.streams.processor.internals;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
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
public class StreamsProducerPartitionsfor_WithString {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "128"})
        public int partitionCount;

        public java.lang.String topic;
        public StreamsProducer streamsProducer;
        public org.apache.kafka.clients.producer.MockProducer<byte[], byte[]> mockProducer;

        @Setup
        public void setup() {
            topic = "topic-" + partitionCount;

            final java.util.List<org.apache.kafka.common.PartitionInfo> partitionInfos =
                new java.util.ArrayList<org.apache.kafka.common.PartitionInfo>(partitionCount);
            for (int partition = 0; partition < partitionCount; partition++) {
                partitionInfos.add(
                    new org.apache.kafka.common.PartitionInfo(
                        topic,
                        partition,
                        null,
                        new org.apache.kafka.common.Node[0],
                        new org.apache.kafka.common.Node[0],
                        new org.apache.kafka.common.Node[0]
                    )
                );
            }

            final java.util.Map<java.lang.String, java.util.List<org.apache.kafka.common.PartitionInfo>> partitionsByTopic =
                new java.util.HashMap<java.lang.String, java.util.List<org.apache.kafka.common.PartitionInfo>>();
            partitionsByTopic.put(topic, partitionInfos);

            final org.apache.kafka.common.Cluster cluster =
                new org.apache.kafka.common.Cluster(
                    "benchmark-cluster",
                    java.util.Collections.<org.apache.kafka.common.Node>emptyList(),
                    partitionInfos,
                    java.util.Collections.<java.lang.String>emptySet(),
                    java.util.Collections.<java.lang.String>emptySet()
                );

            mockProducer = new org.apache.kafka.clients.producer.MockProducer<byte[], byte[]>(
                cluster,
                true,
                null,
                new org.apache.kafka.common.serialization.ByteArraySerializer(),
                new org.apache.kafka.common.serialization.ByteArraySerializer()
            );

            streamsProducer = new StreamsProducer(
                mockProducer,
                org.apache.kafka.streams.internals.StreamsConfigUtils.ProcessingMode.AT_LEAST_ONCE,
                new org.apache.kafka.common.utils.Time() {
                    @Override
                    public long milliseconds() {
                        return java.lang.System.currentTimeMillis();
                    }

                    @Override
                    public long nanoseconds() {
                        return java.lang.System.nanoTime();
                    }

                    @Override
                    public void sleep(final long ms) {
                        throw new UnsupportedOperationException("sleep should not be called in this benchmark");
                    }

                    @Override
                    public void waitObject(
                        final java.lang.Object obj,
                        final java.util.function.Supplier<java.lang.Boolean> condition,
                        final long deadlineMs
                    ) throws java.lang.InterruptedException {
                        synchronized (obj) {
                            while (!condition.get() && milliseconds() < deadlineMs) {
                                obj.wait(java.lang.Math.max(1L, deadlineMs - milliseconds()));
                            }
                        }
                    }
                },
                new org.apache.kafka.common.utils.LogContext()
            );
        }
    }

    @Benchmark
    public void partitionsFor(final BenchmarkState state, final org.openjdk.jmh.infra.Blackhole blackhole) {
        final java.util.List<org.apache.kafka.common.PartitionInfo> partitions = state.streamsProducer.partitionsFor(state.topic);
        blackhole.consume(state.topic);
        blackhole.consume(state.streamsProducer);
        blackhole.consume(state.mockProducer);
        blackhole.consume(partitions);
        blackhole.consume(partitions.size());
        for (final org.apache.kafka.common.PartitionInfo partitionInfo : partitions) {
            blackhole.consume(partitionInfo);
            blackhole.consume(partitionInfo.topic());
            blackhole.consume(partitionInfo.partition());
            blackhole.consume(partitionInfo.leader());
            blackhole.consume(partitionInfo.replicas());
            blackhole.consume(partitionInfo.inSyncReplicas());
            blackhole.consume(partitionInfo.offlineReplicas());
        }
    }
}
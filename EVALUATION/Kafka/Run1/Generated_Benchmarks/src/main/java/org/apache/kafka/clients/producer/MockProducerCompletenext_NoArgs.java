package org.apache.kafka.clients.producer;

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
public class MockProducerCompletenext_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100", "1000"})
        public int messageCount;

        public org.apache.kafka.clients.producer.MockProducer<java.lang.String, java.lang.String> producer;
        public java.lang.String topic;
        public java.lang.String keyPrefix;
        public java.lang.String valuePrefix;
        public org.apache.kafka.common.Node leader;
        public org.apache.kafka.common.Cluster cluster;
        public int nextKeyIndex;
        public int remainingInBatch;

        @Setup(Level.Trial)
        public void setup() {
            topic = "benchmark-topic";
            keyPrefix = "key";
            valuePrefix = "value";
            leader = new org.apache.kafka.common.Node(1, "localhost", 9092);
            cluster = new org.apache.kafka.common.Cluster(
                    "mock-cluster",
                    java.util.Collections.singletonList(leader),
                    java.util.Collections.singletonList(
                            new org.apache.kafka.common.PartitionInfo(
                                    topic,
                                    0,
                                    leader,
                                    new org.apache.kafka.common.Node[]{leader},
                                    new org.apache.kafka.common.Node[]{leader}
                            )
                    ),
                    java.util.Collections.emptySet(),
                    java.util.Collections.emptySet()
            );
            producer = new org.apache.kafka.clients.producer.MockProducer<java.lang.String, java.lang.String>(
                    cluster,
                    false,
                    null,
                    new org.apache.kafka.common.serialization.StringSerializer(),
                    new org.apache.kafka.common.serialization.StringSerializer()
            );
            nextKeyIndex = 0;
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            producer.clear();
            nextKeyIndex = 0;
            fillBatch();
        }

        public void fillBatch() {
            for (int i = 0; i < messageCount; i++) {
                int currentIndex = nextKeyIndex++;
                org.apache.kafka.clients.producer.ProducerRecord<java.lang.String, java.lang.String> record =
                        new org.apache.kafka.clients.producer.ProducerRecord<java.lang.String, java.lang.String>(
                                topic,
                                keyPrefix + currentIndex,
                                valuePrefix + currentIndex
                        );
                java.util.concurrent.Future<org.apache.kafka.clients.producer.RecordMetadata> future = producer.send(record);
                if (future == null) {
                    throw new java.lang.IllegalStateException("send returned null future");
                }
            }
            remainingInBatch = messageCount;
        }
    }

    @Benchmark
    public boolean completeNext(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        if (state.remainingInBatch == 0) {
            state.fillBatch();
        }

        boolean result = state.producer.completeNext();
        blackhole.consume(result);

        if (!result) {
            throw new java.lang.IllegalStateException("completeNext returned false for a prepared non-empty producer");
        }

        state.remainingInBatch--;
        blackhole.consume(state.remainingInBatch);
        return result;
    }
}
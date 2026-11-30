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

public class MockProducerSend_WithProducerrecord {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int payloadSize;

        public org.apache.kafka.clients.producer.MockProducer<java.lang.String, java.lang.String> producer;
        public org.apache.kafka.clients.producer.ProducerRecord<java.lang.String, java.lang.String> record;
        public java.lang.String topic;
        public java.lang.String key;
        public java.lang.String value;

        @Setup(Level.Trial)
        public void setup() {
            this.topic = new java.lang.String("benchmark-topic");
            this.key = new java.lang.String("benchmark-key");
            char[] chars = new char[payloadSize];
            java.util.Arrays.fill(chars, 'a');
            this.value = new java.lang.String(chars);
            this.producer = new org.apache.kafka.clients.producer.MockProducer<>(
                org.apache.kafka.common.Cluster.empty(),
                true,
                null,
                new org.apache.kafka.common.serialization.StringSerializer(),
                new org.apache.kafka.common.serialization.StringSerializer()
            );
            this.record = new org.apache.kafka.clients.producer.ProducerRecord<>(this.topic, this.key, this.value);
        }
    }

    @Benchmark
    @BenchmarkMode(Mode.Throughput)
    @OutputTimeUnit(java.util.concurrent.TimeUnit.SECONDS)
    @Warmup(iterations = 5, time = 2, timeUnit = java.util.concurrent.TimeUnit.SECONDS)
    @Measurement(iterations = 5, time = 2, timeUnit = java.util.concurrent.TimeUnit.SECONDS)
    @Fork(3)
    @Threads(1)
    public void send(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.Exception {
        java.util.concurrent.Future<org.apache.kafka.clients.producer.RecordMetadata> future = state.producer.send(state.record);
        blackhole.consume(state.record);
        blackhole.consume(future);
        org.apache.kafka.clients.producer.RecordMetadata metadata = future.get();
        blackhole.consume(metadata);
    }
}
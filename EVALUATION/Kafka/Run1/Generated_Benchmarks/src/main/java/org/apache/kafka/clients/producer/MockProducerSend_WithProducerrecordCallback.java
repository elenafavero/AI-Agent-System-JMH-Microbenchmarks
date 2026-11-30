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
public class MockProducerSend_WithProducerrecordCallback {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int topicSuffix;

        @Param({"128", "1024"})
        public int payloadSize;

        public org.apache.kafka.clients.producer.MockProducer<java.lang.String, java.lang.String> producer;
        public org.apache.kafka.clients.producer.ProducerRecord<java.lang.String, java.lang.String> record;
        public org.apache.kafka.clients.producer.Callback callback;
        public java.lang.String topicName;
        public java.lang.String key;
        public java.lang.String value;

        @Setup(Level.Trial)
        public void setup() {
            this.topicName = "topic-" + topicSuffix;
            this.key = "key-" + topicSuffix;
            char[] chars = new char[payloadSize];
            java.util.Arrays.fill(chars, 'a');
            this.value = new java.lang.String(chars);

            this.producer = new org.apache.kafka.clients.producer.MockProducer<java.lang.String, java.lang.String>(
                    true,
                    null,
                    new org.apache.kafka.common.serialization.StringSerializer(),
                    new org.apache.kafka.common.serialization.StringSerializer()
            );

            this.record = new org.apache.kafka.clients.producer.ProducerRecord<java.lang.String, java.lang.String>(topicName, key, value);
            this.callback = new org.apache.kafka.clients.producer.Callback() {
                @Override
                public void onCompletion(org.apache.kafka.clients.producer.RecordMetadata metadata, java.lang.Exception exception) {
                }
            };
        }
    }

    @Benchmark
    public void send(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.Exception {
        blackhole.consume(state.producer);
        blackhole.consume(state.record);
        blackhole.consume(state.callback);
        java.util.concurrent.Future<org.apache.kafka.clients.producer.RecordMetadata> future =
                state.producer.send(state.record, state.callback);
        blackhole.consume(future);
        org.apache.kafka.clients.producer.RecordMetadata metadata = future.get();
        blackhole.consume(metadata);
    }
}
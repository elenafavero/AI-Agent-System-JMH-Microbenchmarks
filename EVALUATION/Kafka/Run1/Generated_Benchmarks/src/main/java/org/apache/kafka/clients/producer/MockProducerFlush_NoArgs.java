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
public class MockProducerFlush_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "1000"})
        public int recordCount;

        public java.lang.String topic;
        public java.lang.String keyPrefix;
        public java.lang.String valuePrefix;
        public org.apache.kafka.common.Cluster cluster;
        public org.apache.kafka.common.serialization.StringSerializer keySerializer;
        public org.apache.kafka.common.serialization.StringSerializer valueSerializer;
        public java.util.List<org.apache.kafka.clients.producer.ProducerRecord<java.lang.String, java.lang.String>> records;
        public org.apache.kafka.clients.producer.MockProducer<java.lang.String, java.lang.String> producer;
        public int sentCount;

        @Setup(Level.Trial)
        public void setup() {
            this.topic = "benchmark-topic";
            this.keyPrefix = "key-";
            this.valuePrefix = "value-";
            this.cluster = org.apache.kafka.common.Cluster.empty();
            this.keySerializer = new org.apache.kafka.common.serialization.StringSerializer();
            this.valueSerializer = new org.apache.kafka.common.serialization.StringSerializer();
            this.records = new java.util.ArrayList<>(recordCount);
            for (int i = 0; i < recordCount; i++) {
                this.records.add(new org.apache.kafka.clients.producer.ProducerRecord<>(
                        this.topic,
                        this.keyPrefix + i,
                        this.valuePrefix + i
                ));
            }
            this.sentCount = this.records.size();
        }

        @Setup(Level.Iteration)
        public void setupIteration() {
            this.producer = new org.apache.kafka.clients.producer.MockProducer<>(
                    this.cluster,
                    false,
                    null,
                    this.keySerializer,
                    this.valueSerializer
            );
            for (int i = 0; i < this.records.size(); i++) {
                this.producer.send(this.records.get(i));
            }
        }
    }

    @Benchmark
    public void benchmarkFlush(MockProducerFlush_NoArgs.BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.producer);
        blackhole.consume(state.sentCount);
        state.producer.flush();
        blackhole.consume(state.producer);
    }
}
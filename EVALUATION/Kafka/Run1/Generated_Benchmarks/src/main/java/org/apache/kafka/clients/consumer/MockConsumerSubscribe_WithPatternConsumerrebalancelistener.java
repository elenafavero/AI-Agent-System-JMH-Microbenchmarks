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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class MockConsumerSubscribe_WithPatternConsumerrebalancelistener {

    @Param({"topic-10", "topic-100"})
    public String topicPrefix;

    @Param({"10", "100"})
    public int topicCount;

    public org.apache.kafka.clients.consumer.MockConsumer<java.lang.String, java.lang.String> consumer;
    public java.util.regex.Pattern pattern;
    public org.apache.kafka.clients.consumer.ConsumerRebalanceListener listener;

    @Setup(Level.Trial)
    public void setup() {
        java.lang.StringBuilder builder = new java.lang.StringBuilder();
        for (int i = 0; i < topicCount; i++) {
            if (i > 0) {
                builder.append('|');
            }
            builder.append(java.util.regex.Pattern.quote(topicPrefix + i));
        }
        pattern = java.util.regex.Pattern.compile(builder.toString());
        listener = new org.apache.kafka.clients.consumer.ConsumerRebalanceListener() {
            @Override
            public void onPartitionsRevoked(java.util.Collection<org.apache.kafka.common.TopicPartition> partitions) {
            }

            @Override
            public void onPartitionsAssigned(java.util.Collection<org.apache.kafka.common.TopicPartition> partitions) {
            }
        };
    }

    @Setup(Level.Invocation)
    public void setupInvocation() {
        consumer = new org.apache.kafka.clients.consumer.MockConsumer<>(org.apache.kafka.clients.consumer.OffsetResetStrategy.EARLIEST);
    }

    @Benchmark
    public void benchmarkSubscribe(org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(consumer);
        blackhole.consume(pattern);
        blackhole.consume(listener);
        consumer.subscribe(pattern, listener);
        blackhole.consume(consumer.subscription());
    }
}
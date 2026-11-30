package org.apache.kafka.streams.processor.internals;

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
public class StreamsProducerSend_WithProducerrecordCallback {
    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "128"})
        public int payloadSize;

        public java.lang.String topic;
        public byte[] key;
        public byte[] value;
        public org.apache.kafka.clients.producer.ProducerRecord<byte[], byte[]> record;
        public org.apache.kafka.clients.producer.Callback callback;
        public StreamsProducer streamsProducer;

        @Setup(Level.Trial)
        public void setup() {
            topic = "benchmark-topic";
            key = new byte[payloadSize];
            value = new byte[payloadSize];
            for (int i = 0; i < payloadSize; i++) {
                key[i] = (byte) (i + 1);
                value[i] = (byte) (i + 7);
            }

            record = new org.apache.kafka.clients.producer.ProducerRecord<byte[], byte[]>(topic, key, value);
            callback = new org.apache.kafka.clients.producer.Callback() {
                @Override
                public void onCompletion(final org.apache.kafka.clients.producer.RecordMetadata metadata,
                                         final java.lang.Exception exception) {
                }
            };

            streamsProducer = new StreamsProducer(
                new org.apache.kafka.clients.producer.MockProducer<byte[], byte[]>(
                    true,
                    null,
                    new org.apache.kafka.common.serialization.ByteArraySerializer(),
                    new org.apache.kafka.common.serialization.ByteArraySerializer()
                ),
                org.apache.kafka.streams.internals.StreamsConfigUtils.ProcessingMode.AT_LEAST_ONCE,
                new org.apache.kafka.common.utils.Time() {
                    @Override
                    public long milliseconds() {
                        return System.currentTimeMillis();
                    }

                    @Override
                    public long nanoseconds() {
                        return System.nanoTime();
                    }

                    @Override
                    public void sleep(final long ms) {
                    }

                    @Override
                    public void waitObject(final java.lang.Object obj, final java.util.function.Supplier<java.lang.Boolean> condition, final long deadlineMs) throws java.lang.InterruptedException {
                        synchronized (obj) {
                            while (!condition.get() && milliseconds() < deadlineMs) {
                                obj.wait(1L);
                            }
                        }
                    }
                },
                new org.apache.kafka.common.utils.LogContext()
            );
        }
    }

    @Benchmark
    public void send(final BenchmarkState state, final org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.Exception {
        blackhole.consume(state.topic);
        blackhole.consume(state.key);
        blackhole.consume(state.value);
        blackhole.consume(state.record);
        blackhole.consume(state.callback);
        blackhole.consume(state.streamsProducer);
        java.util.concurrent.Future<org.apache.kafka.clients.producer.RecordMetadata> future =
            state.streamsProducer.send(state.record, state.callback);
        blackhole.consume(future);
        org.apache.kafka.clients.producer.RecordMetadata metadata = future.get();
        blackhole.consume(metadata);
    }
}
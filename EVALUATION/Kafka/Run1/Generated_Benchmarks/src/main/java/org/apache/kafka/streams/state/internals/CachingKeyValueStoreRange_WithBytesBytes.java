package org.apache.kafka.streams.state.internals;

import java.util.concurrent.TimeUnit;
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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class CachingKeyValueStoreRange_WithBytesBytes {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        public org.apache.kafka.streams.state.KeyValueStore<org.apache.kafka.common.utils.Bytes, byte[]> store;
        public org.apache.kafka.common.utils.Bytes fromKey;
        public org.apache.kafka.common.utils.Bytes toKey;
        public int valueSize;
        public java.lang.String storeName;

        @Setup
        public void setup() {
            storeName = "benchmark-store-" + itemCount;
            valueSize = 128;

            store = org.apache.kafka.streams.state.Stores
                .keyValueStoreBuilder(
                    org.apache.kafka.streams.state.Stores.inMemoryKeyValueStore(storeName),
                    org.apache.kafka.common.serialization.Serdes.Bytes(),
                    org.apache.kafka.common.serialization.Serdes.ByteArray()
                )
                .withLoggingDisabled()
                .build();

            store.init(new NoOpStateStoreContext(), store);

            for (int i = 0; i < itemCount; i++) {
                byte[] keyBytes = new byte[8];
                java.nio.ByteBuffer.wrap(keyBytes).putInt(0, i).putInt(4, itemCount - i);
                org.apache.kafka.common.utils.Bytes key = org.apache.kafka.common.utils.Bytes.wrap(keyBytes);

                byte[] value = new byte[valueSize];
                java.util.Arrays.fill(value, (byte) (i + 1));

                store.put(key, value);
            }

            int fromIndex = itemCount / 4;
            int toIndex = itemCount - 1 - (itemCount / 4);

            byte[] fromBytes = new byte[8];
            java.nio.ByteBuffer.wrap(fromBytes).putInt(0, fromIndex).putInt(4, itemCount - fromIndex);
            fromKey = org.apache.kafka.common.utils.Bytes.wrap(fromBytes);

            byte[] toBytes = new byte[8];
            java.nio.ByteBuffer.wrap(toBytes).putInt(0, toIndex).putInt(4, itemCount - toIndex);
            toKey = org.apache.kafka.common.utils.Bytes.wrap(toBytes);
        }
    }

    @Benchmark
    public void benchmarkRange(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.kafka.common.utils.Bytes from = state.fromKey;
        org.apache.kafka.common.utils.Bytes to = state.toKey;
        org.apache.kafka.streams.state.KeyValueIterator<org.apache.kafka.common.utils.Bytes, byte[]> iterator =
            state.store.range(from, to);

        blackhole.consume(from);
        blackhole.consume(to);
        blackhole.consume(iterator);

        while (iterator.hasNext()) {
            org.apache.kafka.streams.KeyValue<org.apache.kafka.common.utils.Bytes, byte[]> entry = iterator.next();
            blackhole.consume(entry);
            blackhole.consume(entry.key);
            blackhole.consume(entry.value);
        }

        iterator.close();
    }

    public static class NoOpStateStoreContext implements org.apache.kafka.streams.processor.StateStoreContext {
        private final java.io.File stateDir = new java.io.File(System.getProperty("java.io.tmpdir"), "jmh-kafka-streams-state");
        private final org.apache.kafka.streams.processor.TaskId taskId = new org.apache.kafka.streams.processor.TaskId(0, 0);

        @Override
        public java.lang.String applicationId() {
            return "jmh-app";
        }

        @Override
        public org.apache.kafka.streams.processor.TaskId taskId() {
            return taskId;
        }

        @Override
        public java.util.Optional<org.apache.kafka.streams.processor.api.RecordMetadata> recordMetadata() {
            return java.util.Optional.empty();
        }

        @Override
        public org.apache.kafka.common.serialization.Serde<?> keySerde() {
            return org.apache.kafka.common.serialization.Serdes.Bytes();
        }

        @Override
        public org.apache.kafka.common.serialization.Serde<?> valueSerde() {
            return org.apache.kafka.common.serialization.Serdes.ByteArray();
        }

        @Override
        public java.io.File stateDir() {
            stateDir.mkdirs();
            return stateDir;
        }

        @Override
        public org.apache.kafka.streams.StreamsMetrics metrics() {
            return new org.apache.kafka.streams.processor.internals.metrics.StreamsMetricsImpl(
                new org.apache.kafka.common.metrics.Metrics(),
                "jmh-client",
                org.apache.kafka.common.utils.Time.SYSTEM
            );
        }

        @Override
        public void register(
            org.apache.kafka.streams.processor.StateStore store,
            org.apache.kafka.streams.processor.StateRestoreCallback stateRestoreCallback
        ) {
        }

        @Override
        public void register(
            org.apache.kafka.streams.processor.StateStore store,
            org.apache.kafka.streams.processor.StateRestoreCallback stateRestoreCallback,
            org.apache.kafka.streams.processor.CommitCallback commitCallback
        ) {
        }

        @Override
        public java.util.Map<java.lang.String, java.lang.Object> appConfigs() {
            return java.util.Collections.emptyMap();
        }

        @Override
        public java.util.Map<java.lang.String, java.lang.Object> appConfigsWithPrefix(java.lang.String prefix) {
            return java.util.Collections.emptyMap();
        }
    }
}
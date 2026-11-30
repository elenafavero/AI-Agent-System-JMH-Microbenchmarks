package org.apache.kafka.streams.state.internals;

import java.util.concurrent.TimeUnit;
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
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class CachingKeyValueStoreSetflushlistener_WithCacheflushlistenerBoolean {

    @Param({"10", "100"})
    public int listenerCount;

    public org.apache.kafka.streams.state.internals.CachingKeyValueStore store;
    public org.apache.kafka.streams.state.internals.CacheFlushListener<byte[], byte[]>[] listeners;
    public boolean sendOldValues;
    public int index;
    public String storeName;

    @Setup(Level.Trial)
    public void setup() {
        storeName = "benchmark-store";
        org.apache.kafka.streams.state.KeyValueBytesStoreSupplier supplier =
            org.apache.kafka.streams.state.Stores.inMemoryKeyValueStore(storeName);
        org.apache.kafka.streams.state.KeyValueStore<org.apache.kafka.common.utils.Bytes, byte[]> underlying =
            supplier.get();
        store = new org.apache.kafka.streams.state.internals.CachingKeyValueStore(underlying, false);
        listeners = new org.apache.kafka.streams.state.internals.CacheFlushListener[listenerCount];
        for (int i = 0; i < listenerCount; i++) {
            listeners[i] = new org.apache.kafka.streams.state.internals.CacheFlushListener<byte[], byte[]>() {
                @Override
                public void apply(final org.apache.kafka.streams.processor.api.Record<byte[], org.apache.kafka.streams.kstream.internals.Change<byte[]>> record) {
                }
            };
        }
        sendOldValues = true;
        index = 0;
    }

    @Benchmark
    public void benchmarkSetFlushListener(org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.kafka.streams.state.internals.CacheFlushListener<byte[], byte[]> listener = listeners[index];
        boolean flag = sendOldValues;
        boolean result = store.setFlushListener(listener, flag);
        blackhole.consume(listener);
        blackhole.consume(flag);
        blackhole.consume(result);
        index++;
        if (index >= listenerCount) {
            index = 0;
            sendOldValues = !sendOldValues;
        }
    }
}
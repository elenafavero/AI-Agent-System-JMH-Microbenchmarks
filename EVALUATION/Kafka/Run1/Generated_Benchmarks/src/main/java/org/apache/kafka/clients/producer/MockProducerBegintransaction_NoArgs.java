package org.apache.kafka.clients.producer;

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
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class MockProducerBegintransaction_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int operationsPerInvocation;

        public org.apache.kafka.clients.producer.MockProducer<java.lang.String, java.lang.String>[] producers;

        @Setup(Level.Iteration)
        public void setup() {
            producers = new org.apache.kafka.clients.producer.MockProducer[operationsPerInvocation];
            for (int i = 0; i < operationsPerInvocation; i++) {
                org.apache.kafka.clients.producer.MockProducer<java.lang.String, java.lang.String> producer =
                    new org.apache.kafka.clients.producer.MockProducer<>(true, null, null, null);
                producer.initTransactions();
                producers[i] = producer;
            }
        }
    }

    @Benchmark
    public void beginTransaction(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.kafka.clients.producer.MockProducer<java.lang.String, java.lang.String>[] producers = state.producers;
        for (int i = 0; i < producers.length; i++) {
            org.apache.kafka.clients.producer.MockProducer<java.lang.String, java.lang.String> producer = producers[i];
            producer.beginTransaction();
            blackhole.consume(producer.transactionInFlight());
            blackhole.consume(producer.transactionCommitted());
            blackhole.consume(producer.transactionAborted());
            blackhole.consume(producer.sentOffsets());
            producer.commitTransaction();
            blackhole.consume(producer.transactionInFlight());
            blackhole.consume(producer.transactionCommitted());
            blackhole.consume(producer.transactionAborted());
            blackhole.consume(producer.sentOffsets());
        }
        blackhole.consume(producers);
    }
}
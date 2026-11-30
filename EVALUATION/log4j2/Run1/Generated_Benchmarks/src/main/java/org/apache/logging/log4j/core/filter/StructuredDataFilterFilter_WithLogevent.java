package org.apache.logging.log4j.core.filter;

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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class StructuredDataFilterFilter_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"4", "16"})
        public int entryCount;

        public org.apache.logging.log4j.core.filter.StructuredDataFilter filter;
        public org.apache.logging.log4j.core.LogEvent event;
        public org.apache.logging.log4j.core.util.KeyValuePair[] pairs;
        public String id;
        public String messageText;
        public String type;
        public String matchingValue;

        @Setup(Level.Trial)
        public void setup() {
            id = "AccountTransfer@18060";
            messageText = "Transfer Successful";
            type = "Audit";
            matchingValue = "123456";

            pairs = new org.apache.logging.log4j.core.util.KeyValuePair[] {
                    new org.apache.logging.log4j.core.util.KeyValuePair("id.name", "AccountTransfer"),
                    new org.apache.logging.log4j.core.util.KeyValuePair("ToAccount", matchingValue)
            };

            filter = org.apache.logging.log4j.core.filter.StructuredDataFilter.createFilter(
                    pairs,
                    "and",
                    org.apache.logging.log4j.core.Filter.Result.NEUTRAL,
                    org.apache.logging.log4j.core.Filter.Result.DENY);

            org.apache.logging.log4j.message.StructuredDataMessage structuredMessage =
                    new org.apache.logging.log4j.message.StructuredDataMessage(id, messageText, type);
            structuredMessage.put("ToAccount", matchingValue);
            structuredMessage.put("FromAccount", "211000");
            structuredMessage.put("Amount", "1000.00");

            for (int i = 0; i < entryCount; i++) {
                structuredMessage.put("ExtraKey" + i, "ExtraValue" + i);
            }

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName("benchmarkLogger")
                    .setLoggerFqcn(StructuredDataFilterFilter_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(structuredMessage)
                    .build();
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.pairs);
        blackhole.consume(state.filter);
        blackhole.consume(state.event);
        blackhole.consume(state.id);
        blackhole.consume(state.messageText);
        blackhole.consume(state.type);
        blackhole.consume(state.matchingValue);
        blackhole.consume(state.filter.filter(state.event));
    }
}
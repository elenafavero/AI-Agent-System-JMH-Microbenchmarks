package org.apache.logging.log4j.message;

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
public class FormattedMessageGetformattedmessage_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"messageFormat", "stringFormat", "parameterized"})
        public String patternType;

        @Param({"10", "100"})
        public int size;

        public java.util.Locale locale;
        public java.lang.String messagePattern;
        public java.lang.Object[] arguments;
        public org.apache.logging.log4j.message.FormattedMessage formattedMessage;

        @Setup(Level.Trial)
        public void setup() {
            locale = java.util.Locale.US;
            if ("messageFormat".equals(patternType)) {
                messagePattern = buildMessageFormatPattern(size);
            } else if ("stringFormat".equals(patternType)) {
                messagePattern = buildStringFormatPattern(size);
            } else {
                messagePattern = buildParameterizedPattern(size);
            }
            arguments = buildArguments(size);
            formattedMessage = new org.apache.logging.log4j.message.FormattedMessage(locale, messagePattern, arguments);
        }

        private java.lang.String buildMessageFormatPattern(int count) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < count; i++) {
                if (i > 0) {
                    builder.append(' ');
                }
                builder.append("arg").append(i).append("={").append(i).append('}');
            }
            return builder.toString();
        }

        private java.lang.String buildStringFormatPattern(int count) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < count; i++) {
                if (i > 0) {
                    builder.append(' ');
                }
                builder.append("arg").append(i).append("=%s");
            }
            return builder.toString();
        }

        private java.lang.String buildParameterizedPattern(int count) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            for (int i = 0; i < count; i++) {
                if (i > 0) {
                    builder.append(' ');
                }
                builder.append("arg").append(i).append("={}");
            }
            return builder.toString();
        }

        private java.lang.Object[] buildArguments(int count) {
            java.lang.Object[] values = new java.lang.Object[count];
            for (int i = 0; i < count; i++) {
                values[i] = "value" + i;
            }
            return values;
        }
    }

    @Benchmark
    public void getFormattedMessage(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.String result = state.formattedMessage.getFormattedMessage();
        blackhole.consume(state.formattedMessage);
        blackhole.consume(result);
    }
}
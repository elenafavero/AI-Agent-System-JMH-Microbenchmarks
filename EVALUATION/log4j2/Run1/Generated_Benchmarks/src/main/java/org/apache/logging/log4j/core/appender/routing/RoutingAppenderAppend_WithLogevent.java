package org.apache.logging.log4j.core.appender.routing;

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
public class RoutingAppenderAppend_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "100"})
        public int routeCount;

        public java.lang.String appenderNamePrefix;
        public java.lang.String routingAppenderNamePrefix;
        public java.lang.String routesPattern;
        public org.apache.logging.log4j.core.config.NullConfiguration configuration;
        public org.apache.logging.log4j.core.Appender[] appenders;
        public org.apache.logging.log4j.core.appender.routing.Route[] routesArray;
        public org.apache.logging.log4j.core.appender.routing.Routes routes;
        public org.apache.logging.log4j.core.appender.routing.RoutingAppender routingAppender;
        public org.apache.logging.log4j.core.LogEvent[] events;
        public java.lang.String loggerName;
        public java.lang.String loggerFqcn;
        public java.lang.String messagePrefix;
        public java.lang.String contextKey;
        public int invocationSequence;
        public int eventCount;

        @Setup
        public void setup() {
            this.appenderNamePrefix = "benchmark-null-appender-";
            this.routingAppenderNamePrefix = "benchmark-routing-appender-";
            this.routesPattern = "$${ctx:routeKey}";
            this.loggerName = "benchmark.logger";
            this.loggerFqcn = RoutingAppenderAppend_WithLogevent.class.getName();
            this.messagePrefix = "benchmark-message-";
            this.contextKey = "routeKey";
            this.configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            this.appenders = new org.apache.logging.log4j.core.Appender[this.routeCount];
            this.routesArray = new org.apache.logging.log4j.core.appender.routing.Route[this.routeCount];
            this.invocationSequence = 0;
            this.eventCount = this.routeCount;

            for (int i = 0; i < this.routeCount; i++) {
                java.lang.String appenderName = this.appenderNamePrefix + this.routeCount + "-" + i;
                org.apache.logging.log4j.core.appender.NullAppender appender =
                        org.apache.logging.log4j.core.appender.NullAppender.createAppender(appenderName);
                appender.start();
                this.appenders[i] = appender;
                this.configuration.addAppender(appender);
                this.routesArray[i] = org.apache.logging.log4j.core.appender.routing.Route.createRoute(
                        appenderName,
                        "route-" + i,
                        null);
            }

            this.routes = org.apache.logging.log4j.core.appender.routing.Routes.newBuilder()
                    .withConfiguration(this.configuration)
                    .withPattern(this.routesPattern)
                    .withRoutes(this.routesArray)
                    .build();

            this.routingAppender = org.apache.logging.log4j.core.appender.routing.RoutingAppender.newBuilder()
                    .setName(this.routingAppenderNamePrefix + this.routeCount)
                    .setConfiguration(this.configuration)
                    .withRoutes(this.routes)
                    .build();
            this.routingAppender.start();

            this.events = new org.apache.logging.log4j.core.LogEvent[this.eventCount];
            for (int i = 0; i < this.eventCount; i++) {
                org.apache.logging.log4j.ThreadContext.put(this.contextKey, "route-" + i);
                org.apache.logging.log4j.message.Message message =
                        new org.apache.logging.log4j.message.SimpleMessage(this.messagePrefix + i);
                this.events[i] = org.apache.logging.log4j.core.impl.DefaultLogEventFactory.getInstance().createEvent(
                        this.loggerName,
                        null,
                        this.loggerFqcn,
                        org.apache.logging.log4j.Level.INFO,
                        message,
                        null,
                        null);
            }
            org.apache.logging.log4j.ThreadContext.remove(this.contextKey);
        }
    }

    @Benchmark
    public void append(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.LogEvent event = state.events[state.invocationSequence % state.eventCount];
        blackhole.consume(event);
        state.routingAppender.append(event);
        blackhole.consume(state.routingAppender);
        state.invocationSequence++;
        blackhole.consume(state.invocationSequence);
    }
}
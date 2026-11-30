package org.apache.logging.log4j.core.appender;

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
public class SocketAppenderDirectencodeevent_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"64", "1024"})
        public int messageSize;

        public org.apache.logging.log4j.core.appender.SocketAppender appender;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.net.ServerSocket serverSocket;
        public java.net.Socket acceptedSocket;
        public java.net.Socket clientSocket;
        public java.io.InputStream inputStream;
        public java.lang.String appenderName;
        public java.lang.String host;
        public java.lang.String loggerName;
        public java.lang.String threadName;
        public java.lang.String messageText;
        public org.apache.logging.log4j.core.layout.PatternLayout layout;
        public org.apache.logging.log4j.core.config.Configuration configuration;

        @Setup
        public void setup() throws java.lang.Exception {
            this.appenderName = "socketAppenderBenchmark";
            this.host = "127.0.0.1";
            this.loggerName = "benchmarkLogger";
            this.threadName = java.lang.Thread.currentThread().getName();
            this.messageText = createMessage(this.messageSize);
            this.configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            this.layout = org.apache.logging.log4j.core.layout.PatternLayout.newBuilder()
                    .withPattern("%d %p %c %m%n")
                    .withConfiguration(this.configuration)
                    .build();

            this.serverSocket = new java.net.ServerSocket(0);
            int port = this.serverSocket.getLocalPort();

            java.util.concurrent.FutureTask<java.net.Socket> acceptTask =
                    new java.util.concurrent.FutureTask<java.net.Socket>(new java.util.concurrent.Callable<java.net.Socket>() {
                        @Override
                        public java.net.Socket call() throws java.lang.Exception {
                            return serverSocket.accept();
                        }
                    });
            java.lang.Thread acceptThread = new java.lang.Thread(acceptTask);
            acceptThread.start();

            this.appender = org.apache.logging.log4j.core.appender.SocketAppender.newBuilder()
                    .setName(this.appenderName)
                    .setHost(this.host)
                    .setPort(port)
                    .setProtocol(org.apache.logging.log4j.core.net.Protocol.TCP)
                    .setReconnectDelayMillis(0)
                    .setImmediateFlush(true)
                    .setBufferedIo(false)
                    .setLayout(this.layout)
                    .setConfiguration(this.configuration)
                    .build();
            this.appender.start();

            this.acceptedSocket = acceptTask.get();
            this.clientSocket = this.acceptedSocket;
            this.inputStream = this.clientSocket.getInputStream();

            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(this.loggerName)
                    .setLoggerFqcn(SocketAppenderDirectencodeevent_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setThreadName(this.threadName)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(this.messageText))
                    .setTimeMillis(System.currentTimeMillis())
                    .build();
        }

        private static java.lang.String createMessage(int size) {
            char[] chars = new char[size];
            java.util.Arrays.fill(chars, 'A');
            return new java.lang.String(chars);
        }
    }

    @Benchmark
    public void directEncodeEvent(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.lang.Exception {
        state.appender.directEncodeEvent(state.event);
        blackhole.consume(state.event);
        int available = state.inputStream.available();
        blackhole.consume(available);
        if (available > 0) {
            byte[] bytes = new byte[available];
            int read = state.inputStream.read(bytes);
            blackhole.consume(bytes);
            blackhole.consume(read);
        }
    }
}
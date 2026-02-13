package com.example.pizzaria;

import org.openjdk.jmh.annotations.*;

import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.CountDownLatch;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 3, time = 2)
@Measurement(iterations = 5, time = 3)
@Fork(1)
public class PizzariaBenchmark {

    private static final int OPERATIONS = 10000;
    private static final int PRODUCER_THREADS = 25;
    private static final int CONSUMER_THREADS = 25;

    @Benchmark
    public void benchmarkReentrantLock() throws Exception {
        BoundedBuffer buffer = new BoundedBuffer(2);
        runTest(buffer, true);
    }

    @Benchmark
    public void benchmarkSynchronized() throws Exception {
        BoundedBufferSynchronized buffer = new BoundedBufferSynchronized(2);
        runTest(buffer, false);
    }

    private void runTest(Object buffer, boolean isReentrant) throws Exception {
        CountDownLatch latch = new CountDownLatch(PRODUCER_THREADS + CONSUMER_THREADS);
        Random rnd = new Random();

        // Producers
        for (int i = 0; i < PRODUCER_THREADS; i++) {
            new Thread(() -> {
                try {
                    for (int j = 0; j < OPERATIONS; j++) {
                        if (Math.random() < 0.1) Thread.sleep(1);
                        if (isReentrant) {
                            ((BoundedBuffer) buffer).put("Pizza-" + j);
                        } else {
                            ((BoundedBufferSynchronized) buffer).put("Pizza-" + j);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        // Consumers
        for (int i = 0; i < CONSUMER_THREADS; i++) {
            new Thread(() -> {
                try {
                    for (int j = 0; j < OPERATIONS; j++) {
                        if (Math.random() < 0.1) Thread.sleep(1);
                        if (isReentrant) {
                            ((BoundedBuffer) buffer).take();
                        } else {
                            ((BoundedBufferSynchronized) buffer).take();
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        latch.await();
    }
}
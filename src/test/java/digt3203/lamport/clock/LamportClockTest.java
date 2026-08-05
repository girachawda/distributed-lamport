package digt3203.lamport.clock;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.Assert.*;

/**
 * Unit tests for LamportClock.
 * Verifies all three clock advancement rules and thread safety under concurrent access.
 */
public class LamportClockTest {

    private LamportClock clock;

    @Before
    public void setUp() {
        clock = new LamportClock();
    }

    @Test
    public void initialClockIsZero() {
        assertEquals(0L, clock.getCurrentTime());
    }

    @Test
    public void internalEventIncrementsBy1() {
        long after = clock.incrementForInternalEvent();
        assertEquals(1L, after);
        assertEquals(1L, clock.getCurrentTime());
    }

    @Test
    public void sendEventIncrementsBy1() {
        long after = clock.incrementForSend();
        assertEquals(1L, after);
    }

    @Test
    public void multipleIncrementsAreMonotonic() {
        for (int i = 1; i <= 10; i++) {
            long val = clock.incrementForInternalEvent();
            assertEquals((long) i, val);
        }
    }

    @Test
    public void receiveWithHigherTimestampAdvancesClockCorrectly() {
        // Local clock = 3, received = 8 → new = max(3,8)+1 = 9
        clock.incrementForInternalEvent();
        clock.incrementForInternalEvent();
        clock.incrementForInternalEvent();
        long after = clock.updateOnReceive(8L);
        assertEquals(9L, after);
    }

    @Test
    public void receiveWithLowerTimestampStillIncrements() {
        // Local clock = 5, received = 2 → new = max(5,2)+1 = 6
        for (int i = 0; i < 5; i++) clock.incrementForInternalEvent();
        long after = clock.updateOnReceive(2L);
        assertEquals(6L, after);
    }

    @Test
    public void receiveWithEqualTimestampIncrements() {
        // Local clock = 4, received = 4 → new = max(4,4)+1 = 5
        for (int i = 0; i < 4; i++) clock.incrementForInternalEvent();
        long after = clock.updateOnReceive(4L);
        assertEquals(5L, after);
    }

    @Test
    public void lamportExampleFromRubric() {
        // Rubric §18: P2 clock=7 sends → timestamp=8; P4 clock=3 receives → new=9
        LamportClock p2 = new LamportClock();
        for (int i = 0; i < 7; i++) p2.incrementForInternalEvent();
        long ts = p2.incrementForSend();
        assertEquals(8L, ts);

        LamportClock p4 = new LamportClock();
        for (int i = 0; i < 3; i++) p4.incrementForInternalEvent();
        long after = p4.updateOnReceive(ts);
        assertEquals(9L, after);
    }

    @Test
    public void threadSafetyUnderConcurrentIncrements() throws InterruptedException {
        int threadCount        = 10;
        int incrementsPerThread = 100;
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done  = new CountDownLatch(threadCount);
        List<Thread> threads = new ArrayList<>();

        for (int t = 0; t < threadCount; t++) {
            Thread thread = new Thread(() -> {
                try {
                    start.await();
                    for (int i = 0; i < incrementsPerThread; i++) {
                        clock.incrementForInternalEvent();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
            threads.add(thread);
            thread.start();
        }

        start.countDown();
        done.await();

        assertEquals((long)(threadCount * incrementsPerThread), clock.getCurrentTime());
    }

    @Test
    public void concurrentSendAndReceiveDoNotCorruptClock() throws InterruptedException {
        int iterations = 200;
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done  = new CountDownLatch(3);

        new Thread(() -> {
            try { start.await(); for (int i = 0; i < iterations; i++) clock.incrementForSend(); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            finally { done.countDown(); }
        }).start();

        new Thread(() -> {
            try { start.await(); for (int i = 0; i < iterations; i++) clock.incrementForInternalEvent(); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            finally { done.countDown(); }
        }).start();

        new Thread(() -> {
            try { start.await(); for (int i = 0; i < iterations; i++) clock.updateOnReceive(i); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            finally { done.countDown(); }
        }).start();

        start.countDown();
        done.await();

        assertTrue("Clock must be positive after concurrent access", clock.getCurrentTime() > 0);
    }
}

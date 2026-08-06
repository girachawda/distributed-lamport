package digt3203.lamport.clock;

import java.util.concurrent.locks.ReentrantLock;

public class LamportClock {

    private long clock = 0;
    private final ReentrantLock lock = new ReentrantLock();

    public long incrementForInternalEvent() {
        lock.lock();
        try {
            return ++clock;
        } finally {
            lock.unlock();
        }
    }

    public long incrementForSend() {
        lock.lock();
        try {
            return ++clock;
        } finally {
            lock.unlock();
        }
    }

    public long updateOnReceive(long receivedTimestamp) {
        lock.lock();
        try {
            clock = Math.max(clock, receivedTimestamp) + 1;
            return clock;
        } finally {
            lock.unlock();
        }
    }

    public long getCurrentTime() {
        lock.lock();
        try {
            return clock;
        } finally {
            lock.unlock();
        }
    }
}

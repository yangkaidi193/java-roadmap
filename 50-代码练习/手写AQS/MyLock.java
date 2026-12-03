import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.LockSupport;

public class MyLock {
    private final AtomicInteger state = new AtomicInteger(0);  // 0=无锁 1=有锁
    private final LinkedBlockingQueue<Thread> waiters = new LinkedBlockingQueue<>(); // 等锁队列
    private Thread owner;  // 当前持锁线程
    static int count = 0;

    public void lock() {
        // 关键1：先排队，再抢锁——保证"可能被叫醒的线程一定已经在队里"
        if (!waiters.contains(Thread.currentThread())) {
            waiters.add(Thread.currentThread());
        }
        while (true) {
            if (state.compareAndSet(0, 1)) {
                owner = Thread.currentThread();
                return;
            }
            LockSupport.park();   // 抢不到就睡，等 unlock 来叫
        }
    }

    public void unlock() {
        if (Thread.currentThread() != owner) {
            throw new IllegalMonitorStateException("不是持锁线程");
        }
        // 关键2：持锁者先出队，再唤醒队首——保证叫醒的是真正在等的线程
        waiters.remove(Thread.currentThread());
        state.set(0);
        owner = null;
        Thread t = waiters.peek();
        if (t != null) LockSupport.unpark(t);
    }

    public static void main(String[] args) throws InterruptedException {
        MyLock lock = new MyLock();
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 10000; i++) {
                lock.lock();
                count++;
                lock.unlock();
            }
        });
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 10000; i++) {
                lock.lock();
                count++;
                lock.unlock();
            }
        });
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        System.out.println(count);
    }
}

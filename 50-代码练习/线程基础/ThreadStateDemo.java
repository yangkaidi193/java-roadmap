public class ThreadStateDemo {
    public static void main(String[] args) throws Exception {
        // 线程A：忙算3秒（用来观察 RUNNABLE）
        Thread busy = new Thread(() -> {
            long end = System.currentTimeMillis() + 3000;
            while (System.currentTimeMillis() < end) {
                // 空转，不释放CPU
            }
        });

        // 线程B：睡3秒（用来观察 TIMED_WAITING）
        Thread sleeper = new Thread(() -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException ignored) { }
        });

        // 1. 创建后未启动 → NEW
        System.out.println("busy 状态: " + busy.getState());      // NEW
        System.out.println("sleeper 状态: " + sleeper.getState()); // NEW

        busy.start();
        sleeper.start();

        // 2. 主线程睡200ms后观察：busy在忙算 → RUNNABLE；sleeper在睡 → TIMED_WAITING
        Thread.sleep(200);
        System.out.println("busy 运行中: " + busy.getState());      // RUNNABLE
        System.out.println("sleeper 睡眠中: " + sleeper.getState()); // TIMED_WAITING

        // 3. join等两个线程都结束 → TERMINATED
        busy.join();
        sleeper.join();
        System.out.println("结束后 busy: " + busy.getState());      // TERMINATED
        System.out.println("结束后 sleeper: " + sleeper.getState()); // TERMINATED
        Object lock = new Object();

        Thread t1 = new Thread(() -> {
            synchronized (lock) {
                System.out.println("t1 拿到锁，睡2秒");
                try { Thread.sleep(2000); } catch (InterruptedException e) { }
            }
        });

        Thread t2 = new Thread(() -> {
            synchronized (lock) {
                System.out.println("t2 拿到锁了");
            }
        });

        t1.start();
        Thread.sleep(200);          // 让t1先拿锁
        t2.start();
        Thread.sleep(200);          // t2此时在等锁
        System.out.println("t2 状态: " + t2.getState());   // 应该打印 BLOCKED
    }
}
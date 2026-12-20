public class DeadLockDemo {

    // 两把锁对象
    private static final Object LOCK_A = new Object();
    private static final Object LOCK_B = new Object();

    public static void main(String[] args) throws InterruptedException {
        Thread t1 = new Thread(() -> {
            synchronized (LOCK_A) {                       // 先拿 A
                System.out.println("T1: 拿到 LOCK_A");
                sleep(100);                               // 故意睡一下，制造"都拿到第一把锁"的窗口
                synchronized (LOCK_B) {                   // 再抢 B
                    System.out.println("T1: 拿到 LOCK_B");
                }
            }
        }, "Thread-A-first");

        Thread t2 = new Thread(() -> {
            synchronized (LOCK_B) {                       // 先拿 B
                System.out.println("T2: 拿到 LOCK_B");
                sleep(100);
                synchronized (LOCK_A) {                   // 再抢 A
                    System.out.println("T2: 拿到 LOCK_A");
                }
            }
        }, "Thread-B-first");

        t1.start();
        t2.start();
        t1.join();
        t2.join();
        System.out.println("正常结束（如果看到这句说明没死锁）");
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}
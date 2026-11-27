import java.util.ArrayList;
import java.util.List;

public class ProducerConsumerWaitNotify {
    private static final int CAPACITY = 3;              // 队列最大容量
    private static final List<Integer> queue = new ArrayList<>();
    private static final Object lock = new Object();    // 全局锁对象

    // 生产者
    static class Producer implements Runnable {
        @Override
        public void run() {
            int i = 0;
            while (true) {
                synchronized (lock) {
                    // TODO-1：队列满了就等待，必须用 while 不能用 if
                    while (queue.size() == CAPACITY) {
                        try {
                            lock.wait(); // 释放锁，进入等待队列
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }

                    // TODO-2：生产元素，加入队列
                    i++;
                    queue.add(i);
                    System.out.println(Thread.currentThread().getName()
                            + " 生产了：" + i + "，当前队列：" + queue);

                    // TODO-3：唤醒所有等待锁的线程（包含消费者）
                    lock.notifyAll();
                }

                // 模拟生产耗时，不加也能运行，只是输出太快
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // 消费者
    static class Consumer implements Runnable {
        @Override
        public void run() {
            while (true) {
                synchronized (lock) {
                    // TODO-4：队列空了就等待，同样用 while
                    while (queue.isEmpty()) {
                        try {
                            lock.wait();
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }

                    // TODO-5：取出队首元素消费
                    Integer num = queue.remove(0);
                    System.out.println(Thread.currentThread().getName()
                            + " 消费了：" + num + "，当前队列：" + queue);

                    // TODO-6：唤醒所有等待线程（包含生产者）
                    lock.notifyAll();
                }

                // 模拟消费耗时
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static void main(String[] args) {
        new Thread(new Producer(), "生产者").start();
        new Thread(new Consumer(), "消费者").start();
    }
}

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class ProducerConsumerBlockingQueue {
    // 有界阻塞队列，容量为3，直接替代了 ArrayList + lock + wait/notify
    private static final BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(3);

    static class Producer implements Runnable {
        @Override
        public void run() {
            int i = 0;
            while (true) {
                try {
                    // 队列满了会自动阻塞，无需手动写 wait
                    queue.put(i);
                    System.out.println(Thread.currentThread().getName()
                            + " 生产了：" + i + "，当前队列元素数：" + queue.size());
                    i++;
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    static class Consumer implements Runnable {
        @Override
        public void run() {
            while (true) {
                try {
                    // 队列空了会自动阻塞，无需手动写 wait
                    Integer num = queue.take();
                    System.out.println(Thread.currentThread().getName()
                            + " 消费了：" + num + "，当前队列元素数：" + queue.size());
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
